package com.intership.project.booking_service.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.intership.project.booking_service.Configuration.RabbitMQConf;
import com.intership.project.booking_service.DTO.Response.*;
import com.intership.project.booking_service.DTO.Resquest.*;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Error.ErrorCode;
import com.intership.project.booking_service.IRepository.IBookingRepo;
import com.intership.project.booking_service.Model.*;
import com.intership.project.booking_service.Repository.BookingRepo;
import com.intership.project.booking_service.Repository.CinemaRepository;
import com.intership.project.booking_service.Repository.ScreeningRoomRepository;
import com.intership.project.booking_service.Repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService implements IBookingRepo {
    @Autowired
    BookingRepo bookingRepo;
    @Autowired
    ScreeningRoomRepository screeningRoomRepository;
    @Autowired
    RestTemplate restTemplate;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    SeatRepository seatRepository;
    @Autowired
    BookingRabbitMQ bookingRabbitMQ;

    @Autowired
    CinemaService cinemaService;
    @Autowired
    CinemaRepository cinemaRepository;
    public static final String MOVIE_SERVICE = "http://movie-service";


    //return số ghế trống của xuất chiếu bất kì
    //Request idScreening (id xuất chiếu client chọn)
    //Response ScreeningRoom( tên phòng, ds ghế trống ) giống nên dùng chỉ cần thay đổi list
    public ScreeningResponse findScreeningById(Long idScreening) {
        ResponseEntity<APIResponse> response = restTemplate.postForEntity(MOVIE_SERVICE + "/movie/Screening/getScreening?idScreening=" + idScreening,
                null, APIResponse.class);
        APIResponse raw = response.getBody();
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        ScreeningResponse screeningResponse = mapper.convertValue(raw.getResult(), ScreeningResponse.class);
        if (screeningResponse == null) {
            throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        }
        return screeningResponse;
    }

    public SeatEmptyResponse seatEmptyInRoom(Long idScreening) {
        ScreeningResponse screeningResponse = findScreeningById(idScreening);
        List<Booking> bookingsByIdScreening = bookingRepo.findBookingsByIdScreening(screeningResponse.getId());
        ScreeningRoom screeningRoom = screeningRoomRepository.findScreeningRoomByRoomName(screeningResponse.getRoomName());
        //lấy danh sách các vị trí ghế của các dãy (tên dãy , List<index>)
        List<RowSeatResponse> rowSeatList = new ArrayList<>(); //Dùng để lưu List<rowSeat>(mỗi rowSeat chứa tên row và List<index>) ds ghế
        for (RowSeat rs : screeningRoom.getRowSeats()) {
            RowSeatResponse rowSeatResponse = new RowSeatResponse();
            rowSeatResponse.setRowName(rs.getRowName());//tên row
            List<Integer> indexSeat = new ArrayList<>();
            for (int i = 1; i <= rs.getSeatCount(); i++) {
                indexSeat.add(i);
            }
            rowSeatResponse.setIndex(indexSeat);
            rowSeatList.add(rowSeatResponse);
        }

        //Xóa index đã đặt trong xuất chiếu đó
        //Booking has: List<Seat> (seat -> rowName & index)
        for (Booking b : bookingsByIdScreening) {
            for (Seat seat : b.getSeat()) {
                //Lấy ra các row của rowSeatList (List<RowSeatResponse> -> rowName & List<index>)
                for (RowSeatResponse rs : rowSeatList) {
                    if (rs.getRowName().equals(seat.getRowName())) {
                        List<Integer> indexSeatInRow = rs.getIndex();
                        indexSeatInRow.remove(Integer.valueOf(seat.getIndexSeat()));
                        rs.setIndex(indexSeatInRow);
                        break; // vì mỗi booking chỉ có 1 vị trí nên khi xóa rồi thì ngắt chạy booking tiếp theo (giảm số for)
                    }
                }
            }
        }
        //Kết quả trả về (tên phòng , ds ghế trống)
        SeatEmptyResponse result = new SeatEmptyResponse();
        result.setRoomName(screeningRoom.getRoomName());
        result.setRowSeat(rowSeatList);
        return result;

    }

    //Check đặt ghế bị trùng
    //Check lấy ghế đầu check vs các ghế sau nó cứ thế đến cuối
    public boolean checkSeatConflict(List<Seat> seats) {
        for (int i = 0; i < seats.size() - 1; i++) {
            for (int j = i + 1; j < seats.size(); j++) {
                if (seats.get(i).getRowName().equals(seats.get(j).getRowName())) {
                    if (seats.get(i).getIndexSeat() == seats.get(j).getIndexSeat()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //Chức năng booking ticket
    //Flow : kiểm tra ghế còn trống không (dùng hàm lấy ds ghế trống kiểm tra)
    // kiểm tra lấy ra xuất chiếu (screening) đã có hàm xử lý trc đó
    public BookingResponse createTicket(BookingRequest request) {
        List<Seat> seatListOrder = request.getIndexSeatList();
        //Check đặt ghế bị trùng
        //Check lấy ghế đầu check vs các ghế sau nó cứ thế đến cuối
        if (checkSeatConflict(seatListOrder)) throw new AppException(ErrorCode.ORDER_SEAT_CONFLICT);

        ScreeningResponse screening = findScreeningById(request.getIdScreening());
        SeatEmptyResponse seatEmpty = seatEmptyInRoom(request.getIdScreening()); // phòng và ds ghế trống theo xuất chiếu
        List<RowSeatResponse> rowSeatEmpty = seatEmpty.getRowSeat(); // lấy ra danh sách dãy và vị trí ghế trống
        for (Seat seat : request.getIndexSeatList()) {
            //Kiểm tra đặt ghế nhầm phòng
            String numberRowNameOrder = seat.getRowName().replaceAll("[^0-9]", "");
            String roomNumber = screening.getRoomName().replaceAll("[^0-9]", "");
            if (!numberRowNameOrder.equals(roomNumber))
                throw new AppException(ErrorCode.ORDER_SEAT_SCREENING_ROOM_INCORRECT);
            //
            for (RowSeatResponse rs : rowSeatEmpty) {
                if (seat.getRowName().equals(rs.getRowName())) {
                    if (!rs.getIndex().contains(seat.getIndexSeat())) {
                        throw new AppException(ErrorCode.SEAT_BOOKING_EXITS);
                    } else {
                        break; // Vì mỗi seat chỉ 1 dãy và 1 index nên khi cùng dãy mà không có thì break!
                    }
                }
            }
        }

//        Save data
        List<Seat> seats = new ArrayList<>();
        for (Seat seat : request.getIndexSeatList()) {
            seats.add(seat);
            seatRepository.save(seat);
        }
        double priceTotal = screening.getPrice() * request.getIndexSeatList().size();

        BookingResponse response = new BookingResponse();
        response.setEmailUser(request.getEmailUser());
        response.setScreeningResponse(screening);
        response.setSeatList(request.getIndexSeatList());
        response.setPriceTotal(priceTotal);

        PaymentRequest payment = PaymentRequest.builder()
                .idCreening(request.getIdScreening())
                .seat(seats)
                .emailUser(request.getEmailUser())
                .priceTotal(priceTotal)
                .build();

        //Gửi yêu cầu payment
        bookingRabbitMQ.sendPaymentBooking(payment);
        return response;
    }

    //Hủy vé
    public boolean cancelTicket(Long idBooking) {
        Booking b = bookingRepo.findBookingById(idBooking);
        if (b == null) throw new AppException(ErrorCode.BOOKING_NOT_EXIST);
        boolean cancel = bookingRepo.updateCancelBooking(idBooking) > 0;
        ScreeningResponse screeningResponse = findScreeningById(b.getIdScreening());
        StringBuilder seatString = new StringBuilder();
        for (Seat s : b.getSeat()) {
            String seat = s.getRowName() + s.getIndexSeat();
            seatString.append(seat).append(" ");
        }
        String s = seatString.toString();
        CancelBookingRequest request = CancelBookingRequest.builder()
                .userEmail(b.getEmailUser())
                .idBooking(b.getId())
                .timeStart(screeningResponse.getTimeStart())
                .timeFinish(screeningResponse.getTimeFinish())
                .dateScreening(screeningResponse.getDateScreening())
                .movieName(screeningResponse.getMovieName())
                .roomName(screeningResponse.getRoomName())
                .seats(s)
                .build();
        if (cancel) bookingRabbitMQ.informCancel(request);
        return cancel;
    }

    //Lấy danh sách vé theo emailUser (bên FE sẽ lấy email trong token gửi qua)
    public List<BookingResponse> getBookingByEmailUser(String emailUser) {
        List<Booking> booking = bookingRepo.findBookingsByEmailUser(emailUser);
        List<BookingResponse> result = new ArrayList<>();
        for (Booking b : booking) {
            ResponseEntity<APIResponse> response = restTemplate.postForEntity(MOVIE_SERVICE + "/movie/Screening/getScreening?idScreening=" + b.getIdScreening(),
                    null, APIResponse.class);
            APIResponse raw = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            ScreeningResponse screeningResponse = mapper.convertValue(raw.getResult(), ScreeningResponse.class);
            BookingResponse bookingResponse = BookingResponse.builder()
                    .id(b.getId())
                    .emailUser(b.getEmailUser())
                    .screeningResponse(screeningResponse)
                    .seatList(b.getSeat())
                    .priceTotal(b.getPriceTotal())
                    .paymentStatus(b.isPaymentStatus())
                    .build();
            result.add(bookingResponse);
        }
        return result;

    }

    //Lấy danh sách vé đã hủy theo emailUser (bên FE sẽ lấy email trong token gửi qua)
    public List<BookingResponse> getCancelBookingByEmailUser(String emailUser) {
        List<Booking> booking = bookingRepo.findCancelBookingsByEmailUser(emailUser);
        List<BookingResponse> result = new ArrayList<>();
        for (Booking b : booking) {
            ResponseEntity<APIResponse> response = restTemplate.postForEntity(MOVIE_SERVICE + "/movie/Screening/getScreening?idScreening=" + b.getIdScreening(),
                    null, APIResponse.class);
            APIResponse raw = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            ScreeningResponse screeningResponse = mapper.convertValue(raw.getResult(), ScreeningResponse.class);
            BookingResponse bookingResponse = BookingResponse.builder()
                    .id(b.getId())
                    .emailUser(b.getEmailUser())
                    .screeningResponse(screeningResponse)
                    .seatList(b.getSeat())
                    .priceTotal(b.getPriceTotal())
                    .paymentStatus(b.isPaymentStatus())
                    .build();
            result.add(bookingResponse);
        }
        return result;

    }

    //Data ticket information
    public DataInformationBooking data(Long idBooking) {
        Booking b = bookingRepo.findBookingById(idBooking);
        if (b == null) throw new AppException(ErrorCode.BOOKING_NOT_EXIST);
        ScreeningResponse screeningResponse = findScreeningById(b.getIdScreening());
        StringBuilder seatString = new StringBuilder();
        for (Seat s : b.getSeat()) {
            String seat = s.getRowName() + s.getIndexSeat();
            seatString.append(seat).append(" ");
        }
        CinemaResponse cinema = cinemaService.findCinemaById(screeningResponse.getIdCinema());
        String s = seatString.toString();
        return DataInformationBooking.builder()
                .userEmail(b.getEmailUser())
                .idBooking(b.getId())
                .timeStart(screeningResponse.getTimeStart())
                .timeFinish(screeningResponse.getTimeFinish())
                .dateScreening(screeningResponse.getDateScreening())
                .movieName(screeningResponse.getMovieName())
                .roomName(screeningResponse.getRoomName())
                .cinemaName(cinema.getCinemaName())
                .address(cinema.getAddress())
                .seats(s)
                .build();
    }

    //Recive inform payment status
    @RabbitListener(queues = "paymentStatusBookingQueue")
    @Transactional
    public void reciveInformPaymentStatus(PaymentStatusRequest request) {
        System.out.println("Recive Payment Status" + request);
        if (request.isStatusPayment()) {
            Booking booking = Booking.builder()
                    .idScreening(request.getIdCreening())
                    .status(true)
                    .emailUser(request.getEmailUser())
                    .createAt(LocalDateTime.now())
                    .paymentStatus(request.isStatusPayment())
                    .priceTotal(request.getPriceTotal())
                    .seat(request.getSeat())
                    .build();
            bookingRepo.save(booking);
            DataInformationBooking data = data(booking.getId());
            System.out.println("Send information sticket: " + data);
            sendTicketInformation(data);
        }


    }

    //Send ticket information when payment status success!
    public void sendTicketInformation(DataInformationBooking request) {
        rabbitTemplate.convertAndSend(RabbitMQConf.EXCHANGE, RabbitMQConf.ROUTING_DATA_TICKET, request);
        System.out.println("Send ticket information" + request);
    }

    //Danh sách booking
    public List<Booking> bookingAll() {
        return bookingRepo.findAll();
    }

    //Thống kê doanh thu theo phim
    public RevenueResponse revenueTotalByMovie(Long idMovie) {
        try {
            ResponseEntity<APIResponse> response = restTemplate.getForEntity(MOVIE_SERVICE + "/movie/Screening/getIdScreeningByIdMovie/" + idMovie, APIResponse.class);
            APIResponse apiResponse = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            RevenueByMovieRequest screening = mapper.convertValue(apiResponse.getResult(), RevenueByMovieRequest.class);
            double revenueTotal = 0;
            for (Long id : screening.getId()) {
                List<Booking> bookings = bookingRepo.findBookingsByIdScreening(id);
                for (Booking b : bookings) {
                    revenueTotal += b.getPriceTotal();
                }
            }
            return RevenueResponse.builder()
                    .description("Revenue total of Movie: " + screening.getName())
                    .revenue(revenueTotal)
                    .build();

        }catch (Exception e){
            throw new AppException(ErrorCode.MOVIE_NOT_EXIST);
        }
    }
    //Thống kê doanh thu theo rạp
    public RevenueResponse revenueTotalByCinema(Long idCinema) {
        if(!cinemaRepository.existsCinemaById(idCinema)) throw new AppException(ErrorCode.CINEMA_NOT_EXIST);
        ResponseEntity<APIResponse> response = restTemplate.getForEntity(MOVIE_SERVICE +"/movie/Screening/getIdScreeningByIdCinema/" + idCinema,APIResponse.class);
        APIResponse apiResponse = response.getBody();
        ObjectMapper mapper = new ObjectMapper();
        List<Long> idScreenings = mapper.convertValue(apiResponse.getResult(), new TypeReference<List<Long>>(){});
        double revenue = 0;
        for (Long id : idScreenings){
            List<Booking> bookings = bookingRepo.findBookingsByIdScreening(id);
            for(Booking b : bookings){
                revenue += b.getPriceTotal();
            }
        }
        Cinema cinema = cinemaRepository.findCinemaById(idCinema);
        return RevenueResponse.builder()
                .revenue(revenue)
                .description("Revenue total of Cinema: " + cinema.getCinemaName())
                .build();
    }
    //Thống kê doanh thu theo tháng
    public RevenueResponse revenueTotalByMonth(int month){
        List<Booking> bookingsByMonth = bookingRepo.getAllBooking();
        double revenue = 0;
        for (Booking b : bookingsByMonth){
            if(month == b.getCreateAt().getMonthValue()){
                revenue += b.getPriceTotal();
            }
        }
        return RevenueResponse.builder()
                .description("Revenue total of Month: " + month)
                .revenue(revenue)
                .build();
    }
}

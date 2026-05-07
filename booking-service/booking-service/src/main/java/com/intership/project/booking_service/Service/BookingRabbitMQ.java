package com.intership.project.booking_service.Service;

//import com.intership.project.booking_service.Configuration.RabbitMQConf;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.project.booking_service.Configuration.RabbitMQConf;
import com.intership.project.booking_service.DTO.Resquest.CancelBookingRequest;
import com.intership.project.booking_service.DTO.Resquest.PaymentRequest;
import com.intership.project.booking_service.DTO.Resquest.PaymentStatusRequest;
import com.intership.project.booking_service.Model.Booking;
import com.intership.project.booking_service.Repository.BookingRepo;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BookingRabbitMQ {
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    BookingRepo repo;

    ObjectMapper mapper = new ObjectMapper();

    public BookingRabbitMQ(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void sendPaymentBooking(PaymentRequest booking){
        rabbitTemplate.convertAndSend(RabbitMQConf.EXCHANGE,
                RabbitMQConf.ROUTING_KEY_PAYMENT,booking);
        System.out.println("Send inform payment booking from BookingService: " + booking.toString());
    }
// Inform cancel ticket
    public void informCancel(CancelBookingRequest booking){
        rabbitTemplate.convertAndSend(RabbitMQConf.EXCHANGE,
                RabbitMQConf.ROUTING_KEY_CANCEL,booking);
        System.out.println("Send inform cancel booking from BookingService: " + booking.toString());

    }



}

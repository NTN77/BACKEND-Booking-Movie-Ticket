package com.intership.inform_service.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.inform_service.DTO.CancelBooking;
import com.intership.inform_service.DTO.PaymentStatusResponse;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    String from;
    //gửi trạng thái thanh toán
    @RabbitListener(queues = "paymentStatusInformQueue")
    public void sendEmailConfirm(PaymentStatusResponse response) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(response.getEmailUser());
        message.setSubject("Inform Payment Movie Ticket");
        if(!response.isStatusPayment()){
            message.setText("Inform payment status of movie ticket:" +
                    "\nTotal price of movie ticket: " + response.getPriceTotal() +
                    "\nPayment status: " + false +"\n Booking Movie Ticket Failed!");
        }else {
            message.setText("Inform payment status of movie ticket: " +
                    "\nTotal price of movie ticket: " + response.getPriceTotal() +
                    "\nPayment status: " + true
                    +"\n Booking Movie Ticket Success!");
        }
        mailSender.send(message);
    }

    //Gửi khi hủy vé
    @RabbitListener(queues = "informCancelQueue")
    public void sendEmailCancelTicket(CancelBooking response) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(response.getUserEmail());
        message.setSubject("Inform Cancel Ticket");
        message.setText("You have been cancel movie ticket id: " + response.getIdBooking() +
                "\nInformation movie ticket: \n \t Movie Name: " + response.getMovieName() +
                "\n \t Room Name: " + response.getRoomName() +
                "\n \t Screening Date: " + response.getDateScreening() +
                "\n \t Screening Time: " + response.getTimeStart()+ "-" + response.getTimeFinish() +
                "\n \t Seats: " + response.getSeats() +
                "\n Thank you!");
        mailSender.send(message);
    }

    //Gửi dữ liệu vé sau khi thanh toán thành công
    @RabbitListener(queues = "sendDataTicket")
    public void sendDataTicketInformation(CancelBooking response) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(response.getUserEmail());
        message.setSubject("Information Movie Ticket");
        message.setText("Movie ticket id: " + response.getIdBooking() +
                "\nInformation movie ticket: \n \t Movie Name: " + response.getMovieName() +
                "\n \t Cinema Name: " + response.getCinemaName() +
                "\n \t Address: " + response.getAddress() +
                "\n \t Room Name: " + response.getRoomName() +
                "\n \t Screening Date: " + response.getDateScreening() +
                "\n \t Screening Time: " + response.getTimeStart()+ "-" + response.getTimeFinish() +
                "\n \t Seats: " + response.getSeats() +
                "\n Thank you! See you again!");
        mailSender.send(message);
    }


}

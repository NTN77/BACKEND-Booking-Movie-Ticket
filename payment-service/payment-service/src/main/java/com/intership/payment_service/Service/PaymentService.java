package com.intership.payment_service.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.payment_service.Configuration.RabbitMQConfiguration;
import com.intership.payment_service.DTO.Request.BookingRequest;
import com.intership.payment_service.DTO.Response.PaymentResponse;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PaymentService {
    private final RabbitTemplate rabbitTemplate;
    ObjectMapper mapper = new ObjectMapper();

    public PaymentService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "paymentBooking")
    public void reciveInformationPaymentBoking(BookingRequest request) throws JsonProcessingException {
//        BookingRequest request = mapper.readValue(json,BookingRequest.class);
        System.out.println("Mở trang thanh toán:.....");
        System.out.println("Thanh toán cho khách hàng: " +request.getEmailUser() + "\n Tổng tiền: " + request.getPriceTotal());

        boolean status = randomPaymet();
        PaymentResponse paymentResponse = PaymentResponse.builder()
                .emailUser(request.getEmailUser())
                .seat(request.getSeat())
                .idCreening(request.getIdCreening())
                .priceTotal(request.getPriceTotal())
                .statusPayment(status)
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConfiguration.EXCHANGE,
                RabbitMQConfiguration.ROUTING_KEY_PAYMENTSTATUS_BOOKING,
                paymentResponse);
        rabbitTemplate.convertAndSend(RabbitMQConfiguration.EXCHANGE,
                RabbitMQConfiguration.ROUTING_KEY_PAYMENTSTATUS_INFORM,
                paymentResponse);
        System.out.println("Send payment status to Booking and Inform " + paymentResponse);
    }

    public boolean randomPaymet(){
        Random random = new Random();
        int n = random.nextInt();
        return n % 2 == 0;
    }
}

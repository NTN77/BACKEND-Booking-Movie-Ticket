package com.intership.payment_service.Configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfiguration {
    public static final String EXCHANGE = "PaymentExchange";
    public static final String QUEUE_PAYMENTSTATUS_BOOKING = "paymentStatusBookingQueue";
    public static final String QUEUE_PAYMENTSTATUS_INFORM = "paymentStatusInformQueue";

    public static final String ROUTING_KEY_PAYMENTSTATUS_BOOKING = "paymentStatusBookingRoutingKey";
    public static final String ROUTING_KEY_PAYMENTSTATUS_INFORM = "paymentStatusInformRoutingKey";


    @Bean
    public Queue queuePaymentStatusBooking() {return new Queue(QUEUE_PAYMENTSTATUS_BOOKING,true);}
    @Bean
    public Queue queuePaymentStatusInform() {return new Queue(QUEUE_PAYMENTSTATUS_INFORM,true);}

    @Bean
    public DirectExchange exchange() {return new DirectExchange(EXCHANGE);}
    @Bean
    public Binding bindingPaymentStatusBooking(DirectExchange exchange){
        return BindingBuilder.bind(queuePaymentStatusBooking())
                .to(exchange)
                .with(ROUTING_KEY_PAYMENTSTATUS_BOOKING);
    }
    @Bean
    public Binding bindingPaymentStatusInform(DirectExchange exchange){
        return BindingBuilder.bind(queuePaymentStatusInform())
                .to(exchange)
                .with(ROUTING_KEY_PAYMENTSTATUS_INFORM);
    }

    //Dùng json convert
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}

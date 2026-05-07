package com.intership.project.booking_service.Configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConf {
    public static final String EXCHANGE = "BookingExchange";

    public static final String QUEUE_PAYMENT = "paymentBooking";
    public static final String QUEUE_CANCEL= "informCancelQueue";
    public static final String QUEUE_DATA_TICKET = "sendDataTicket";
    public static final String ROUTING_KEY_PAYMENT = "paymentBookingRoutingKey";
    public static final String ROUTING_KEY_CANCEL = "informCancelRoutingKey";
    public static final String ROUTING_DATA_TICKET = "sendDataTicketRoutingKey";

    @Bean
    public Queue queuePayment() {
        return new Queue(QUEUE_PAYMENT, true);
    }
    @Bean
    public Queue queueCancel() {return new Queue(QUEUE_CANCEL,true);}
    @Bean
    public Queue queueData(){return new Queue(QUEUE_DATA_TICKET,true);}

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Binding bindingPayment( DirectExchange exchange) {
        return BindingBuilder.bind(queuePayment())
                .to(exchange)
                .with(ROUTING_KEY_PAYMENT);
    }
    @Bean
    public Binding bindingCancel(DirectExchange exchange){
        return BindingBuilder.bind(queueCancel())
                .to(exchange)
                .with(ROUTING_KEY_CANCEL);
    }
    @Bean
    public Binding sendDataTicket(DirectExchange exchange){
        return BindingBuilder.bind(queueData())
                .to(exchange)
                .with(ROUTING_DATA_TICKET);
    }

    //Dùng Json converter
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();

        converter.setAlwaysConvertToInferredType(true);

        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}


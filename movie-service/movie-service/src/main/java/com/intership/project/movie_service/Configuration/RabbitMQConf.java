//package com.intership.project.movie_service.Configuration;
//
//import org.springframework.amqp.core.Binding;
//import org.springframework.amqp.core.BindingBuilder;
//import org.springframework.amqp.core.DirectExchange;
//import org.springframework.amqp.core.Queue;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RabbitMQConf {
//    public static final String EXCHANGE = "BookingExchange";
//    public static final String QUEUE_Cancel = "cancelBookingQueue";
//    public static final String ROUTING_KEY_Cancel = "cancelMovieRoutingKey";
//    @Bean
//    public Queue queue(){
//        return new Queue(QUEUE_Cancel,true);
//    }
//
//    @Bean
//    public DirectExchange exchange(){
//        return new DirectExchange(EXCHANGE);
//    }
//    @Bean
//    public Binding binding(Queue queue,DirectExchange exchange){
//        return BindingBuilder.bind(queue)
//                .to(exchange)
//                .with(ROUTING_KEY_Cancel);
//    }
//}
//

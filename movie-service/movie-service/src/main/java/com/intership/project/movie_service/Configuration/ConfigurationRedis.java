package com.intership.project.movie_service.Configuration;

import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationRedis {
//    @Bean
//    RedisMessageListenerContainer messageListenerContainer(RedisConnectionFactory redisConnectionFactory,
//                                                           MessageListenerAdapter messageListenerAdapterBooking,
//                                                           MessageListenerAdapter messageInform
//                                                           ){
//        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
//        container.setConnectionFactory(redisConnectionFactory);
//        container.addMessageListener(messageListenerAdapterBooking,topic());
//        container.addMessageListener(messageInform,topicInform());
//        return container;
//
//    }
//
//    @Bean
//    MessageListenerAdapter messageListenerAdapterBooking(BookingSubscriber bookingSubscriber){
//        return new MessageListenerAdapter(bookingSubscriber,"handleBookingMessage");
//    }
//    @Bean
//    MessageListenerAdapter messageInform(BookingSubscriber bookingSubscriber){
//        MessageListenerAdapter messageListenerAdapter = new MessageListenerAdapter(bookingSubscriber,"inform");
//        messageListenerAdapter.setSerializer(new StringRedisSerializer());
//        return messageListenerAdapter;
//    }
//    @Bean
//    ChannelTopic topic() {
//        return new ChannelTopic("BookingTopic");
//    }
//    @Bean
//    ChannelTopic topicInform(){
//        return new ChannelTopic("InformBooking");
//    }
}

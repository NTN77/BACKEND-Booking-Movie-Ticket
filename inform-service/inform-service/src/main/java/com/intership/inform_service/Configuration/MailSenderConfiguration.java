package com.intership.inform_service.Configuration;

import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailSenderConfiguration {
    @NonFinal
    @Value("${spring.mail.host}")
    String HOSTNAME;
    @NonFinal
    @Value("${spring.mail.password}")
    String PASSWORD;
    @NonFinal
    @Value("${spring.mail.username}")
    String USERNAME;
    @NonFinal
    @Value("${spring.mail.port}")
    int PORT;
    @NonFinal
    @Value("${spring.mail.properties.mail.smtp.auth}")
    boolean AUTH;
    @NonFinal
    @Value("${spring.mail.properties.mail.smtp.starttls.enable}")
    boolean ENABLE;

    @Bean
    public JavaMailSender mailSender (){
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(HOSTNAME);
        mailSender.setUsername(USERNAME);
        mailSender.setPassword(PASSWORD);
        mailSender.setPort(PORT);

        Properties properties = mailSender.getJavaMailProperties();
        properties.put("mail.transport.protocol","smtp");
        properties.put("mail.smtp.auth",AUTH);
        properties.put("mail.smtp.starttls.enable",ENABLE);
        properties.put("mail.debug","true");
        return mailSender;

    }
}

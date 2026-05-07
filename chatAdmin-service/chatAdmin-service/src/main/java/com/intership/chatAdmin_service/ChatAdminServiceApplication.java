package com.intership.chatAdmin_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ChatAdminServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChatAdminServiceApplication.class, args);
	}

}

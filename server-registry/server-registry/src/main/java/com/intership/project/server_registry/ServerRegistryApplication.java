package com.intership.project.server_registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ServerRegistryApplication {
//Create project booking ticket movie
	//booking-service: booking ticket,see listBooking, cancelBookingTicket
	//Movie-service: addMovie, see listMovie
	//User-service: addUser,see userList

	//Apply: architure Microservice(Eureka,GateWay, Zipkin, ConfigServer) (using LoadBlancing to communication Services)
	//implement Pub/Sub of Redis (notification booking success to Movie to update remainningSeat)
	public static void main(String[] args) {
		SpringApplication.run(ServerRegistryApplication.class, args);
	}

}

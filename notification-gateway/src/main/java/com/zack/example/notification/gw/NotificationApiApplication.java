package com.zack.example.notification.gw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import reactor.core.publisher.Hooks;

@SpringBootApplication
public class NotificationApiApplication {

	public static void main(String[] args) {
        Hooks.enableAutomaticContextPropagation();
		SpringApplication.run(NotificationApiApplication.class, args);
	}

}

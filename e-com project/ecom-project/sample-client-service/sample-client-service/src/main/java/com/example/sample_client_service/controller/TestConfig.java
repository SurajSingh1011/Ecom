package com.example.sample_client_service.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/sample-client-service")
public class TestConfig {
    @Value("${app.message:CONFIG_NOT_LOADED_YET}")
    private String message;

    private static final Logger log =
            LoggerFactory.getLogger(TestConfig.class);
    @GetMapping("/message")
    public String getMessage(@RequestHeader("X-User-Id") String userId,
                             @RequestHeader("X-User-Roles") String roles){
        log.info("Logging from controller");
        log.info("Request from user {} with role {}", userId, roles);
        return "Hello " + userId + " with role " + roles + " with config : "+message;
    }
}

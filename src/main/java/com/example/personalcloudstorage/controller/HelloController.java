package com.example.personalcloudstorage.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "Personal Cloud Storage Application is running!";
    }

    @GetMapping("/api/health")
    public String healthCheck() {
        return "OK";
    }
}
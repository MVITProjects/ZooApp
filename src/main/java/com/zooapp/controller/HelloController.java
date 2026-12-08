package com.zooapp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    /** Protected: requires a valid API key header (default for every route). */
    @GetMapping("/hello")
    public String hello() {
        return "Hello World";
    }

    /** Public: explicitly whitelisted in SecurityConfig. */
    @GetMapping("/public")
    public String publicHello() {
        return "Hello Public World";
    }
}

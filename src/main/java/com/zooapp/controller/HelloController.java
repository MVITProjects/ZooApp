package com.zooapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zooapp.service.HelloService;

@RestController
@RequiredArgsConstructor
public class HelloController {

    public final HelloService helloService;

    /** Protected: requires a valid API key header (default for every route). */
    @GetMapping("/hello")
    public String hello() {
        return helloService.getHello();
    }

    /** Public: explicitly whitelisted in SecurityConfig. */
    @GetMapping("/public")
    public String publicHello() {
        return helloService.getPublicHello();
    }
}

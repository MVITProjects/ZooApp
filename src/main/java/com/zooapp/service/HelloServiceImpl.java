package com.zooapp.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class HelloServiceImpl implements HelloService {

  public String getHello() {
    log.info("Building hello message");
    return "Hello World!";
  }

  public String getPublicHello() {
    log.info("Building public hello message");
    return "Hello Public World!";
  }

}

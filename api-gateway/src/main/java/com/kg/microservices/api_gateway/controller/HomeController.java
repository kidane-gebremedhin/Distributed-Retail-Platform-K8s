package com.kg.microservices.api_gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/api-gateway")
public class HomeController {

  @GetMapping("/is-alive")
  @ResponseStatus(HttpStatus.OK)
  public boolean checkHealth() {
    return true;
  }

}

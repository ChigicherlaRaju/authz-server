package com.raju.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthzServerApplication {

  @SuppressWarnings("resource")
  public static void main(String[] args) {
    SpringApplication.run(AuthzServerApplication.class, args);
  }

}

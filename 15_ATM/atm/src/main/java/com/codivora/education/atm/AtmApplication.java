package com.codivora.education.atm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AtmApplication {
  public static void main(String[] args) throws InterruptedException {
    AtmDemo.main(args);
    SpringApplication.run(AtmApplication.class, args).close();
  }
}

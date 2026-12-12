package com.codivora.education.scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SchedulerApplication {
  public static void main(String[] args) throws InterruptedException {
    SchedulerDemo.main(args);
    SpringApplication.run(SchedulerApplication.class, args).close();
  }
}

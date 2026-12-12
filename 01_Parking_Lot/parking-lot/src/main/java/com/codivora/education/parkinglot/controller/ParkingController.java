package com.codivora.education.parkinglot.controller;

import com.codivora.education.parkinglot.dto.ParkRequest;
import com.codivora.education.parkinglot.dto.ParkResponse;
import com.codivora.education.parkinglot.dto.StatusResponse;
import com.codivora.education.parkinglot.dto.UnparkResponse;
import com.codivora.education.parkinglot.service.ParkingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parking")
public class ParkingController {
  private final ParkingService service;

  public ParkingController(ParkingService service) {
    this.service = service;
  }

  @PostMapping("/park")
  public ResponseEntity<ParkResponse> park(@Valid @RequestBody ParkRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.park(request));
  }

  @PostMapping("/unpark/{ticketId}")
  public UnparkResponse unpark(@PathVariable String ticketId) {
    return service.unpark(ticketId);
  }

  @GetMapping("/status")
  public StatusResponse status() {
    return service.status();
  }
}

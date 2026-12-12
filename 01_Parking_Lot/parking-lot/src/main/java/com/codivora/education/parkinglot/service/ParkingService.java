package com.codivora.education.parkinglot.service;

import com.codivora.education.parkinglot.domain.EntrancePanel;
import com.codivora.education.parkinglot.domain.ExitPanel;
import com.codivora.education.parkinglot.domain.ParkingLot;
import com.codivora.education.parkinglot.domain.Receipt;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.domain.Ticket;
import com.codivora.education.parkinglot.domain.Vehicle;
import com.codivora.education.parkinglot.dto.ParkRequest;
import com.codivora.education.parkinglot.dto.ParkResponse;
import com.codivora.education.parkinglot.dto.StatusResponse;
import com.codivora.education.parkinglot.dto.UnparkResponse;
import com.codivora.education.parkinglot.exception.InvalidTicketException;
import com.codivora.education.parkinglot.factory.VehicleFactory;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ParkingService {
  private final ParkingLot parkingLot;
  private final EntrancePanel entrancePanel;
  private final ExitPanel exitPanel;

  public ParkingService(ParkingLot parkingLot, EntrancePanel entrancePanel, ExitPanel exitPanel) {
    this.parkingLot = parkingLot;
    this.entrancePanel = entrancePanel;
    this.exitPanel = exitPanel;
  }

  public ParkResponse park(ParkRequest request) {
    Vehicle vehicle = VehicleFactory.create(request.vehicleType(), request.plate());
    Ticket ticket = entrancePanel.pressGetTicket(vehicle);
    return new ParkResponse(
        ticket.id(),
        ticket.spot().id(),
        ticket.spot().type().name(),
        ticket.entryTime().toString());
  }

  public UnparkResponse unpark(String ticketId) {
    Ticket ticket =
        parkingLot.findTicket(ticketId).orElseThrow(() -> new InvalidTicketException(ticketId));
    Receipt receipt = exitPanel.scan(ticket);
    return new UnparkResponse(
        receipt.ticketId(),
        receipt.spotId(),
        receipt.fee().toString(),
        receipt.parkedFor().toMinutes());
  }

  public StatusResponse status() {
    Map<String, Integer> free =
        Arrays.stream(SpotType.values())
            .collect(
                Collectors.toMap(
                    SpotType::name, parkingLot::freeCount, (a, b) -> a, LinkedHashMap::new));
    return new StatusResponse(free);
  }
}

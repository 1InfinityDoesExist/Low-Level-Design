package com.codivora.education.parkinglot.exception;

public class InvalidTicketException extends RuntimeException {
  public InvalidTicketException(String ticketId) {
    super("no active ticket with id " + ticketId);
  }
}

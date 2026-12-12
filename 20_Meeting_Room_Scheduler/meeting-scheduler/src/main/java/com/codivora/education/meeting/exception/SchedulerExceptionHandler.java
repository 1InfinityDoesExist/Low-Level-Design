package com.codivora.education.meeting.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SchedulerExceptionHandler {
  @ExceptionHandler(NoRoomAvailableException.class)
  public ResponseEntity<Map<String, String>> noRoom(NoRoomAvailableException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "no_room_available", "reason", exception.getMessage()));
  }

  @ExceptionHandler(RoomConflictException.class)
  public ResponseEntity<Map<String, String>> conflict(RoomConflictException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "room_conflict", "reason", exception.getMessage()));
  }

  @ExceptionHandler({MeetingNotFoundException.class, RoomNotFoundException.class})
  public ResponseEntity<Map<String, String>> notFound(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }
}

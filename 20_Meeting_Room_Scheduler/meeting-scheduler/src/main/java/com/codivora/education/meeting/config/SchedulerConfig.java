package com.codivora.education.meeting.config;

import com.codivora.education.meeting.allocation.AllocationStrategy;
import com.codivora.education.meeting.allocation.BestFitByCapacity;
import com.codivora.education.meeting.domain.Feature;
import com.codivora.education.meeting.domain.Room;
import com.codivora.education.meeting.service.MeetingScheduler;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SchedulerConfig {
  @Bean
  public AllocationStrategy allocationStrategy() {
    return new BestFitByCapacity();
  }

  @Bean
  public CommandLineRunner seedRooms(MeetingScheduler scheduler) {
    return args -> {
      scheduler.registerRoom(new Room("R1", 4, Set.of()));
      scheduler.registerRoom(new Room("R2", 6, Set.of(Feature.PROJECTOR)));
      scheduler.registerRoom(
          new Room("R3", 8, Set.of(Feature.PROJECTOR, Feature.VIDEO_CONFERENCE)));
      scheduler.registerRoom(
          new Room(
              "R4", 20, Set.of(Feature.PROJECTOR, Feature.VIDEO_CONFERENCE, Feature.WHITEBOARD)));
    };
  }
}

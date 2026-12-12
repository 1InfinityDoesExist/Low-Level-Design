package com.codivora.education.elevator;

import com.codivora.education.elevator.domain.Direction;
import com.codivora.education.elevator.domain.Display;
import com.codivora.education.elevator.domain.ElevatorCar;
import com.codivora.education.elevator.domain.ElevatorState;
import com.codivora.education.elevator.domain.ElevatorSystem;
import com.codivora.education.elevator.domain.HallCall;
import com.codivora.education.elevator.scheduling.NearestCarStrategy;
import com.codivora.education.elevator.scheduling.SchedulingStrategy;
import com.codivora.education.elevator.scheduling.SectoringStrategy;
import java.util.List;
import java.util.stream.Collectors;

public final class ElevatorDemo {
  private static final int GUARD = 500;

  private ElevatorDemo() {}

  public static void main(String[] args) {
    lookSweepWithObserver();
    nearestCarDispatch();
    sectoringDispatch();
    doorSafetyInvariant();
    wrongWayPenaltyAndAging();
  }

  private static void lookSweepWithObserver() {
    System.out.println("=== A. LOOK sweep (State machine) + Observer display ===");
    ElevatorSystem sys = new ElevatorSystem(1, 6, new NearestCarStrategy());
    Display display = new Display();
    sys.cars().get(0).addObserver(display);
    sys.pressHallButton(8, Direction.UP);
    sys.pressHallButton(3, Direction.DOWN);
    sys.pressHallButton(5, Direction.DOWN);
    sys.pressHallButton(9, Direction.UP);
    trace(sys);
    System.out.println("observer log:");
    display.log().forEach(line -> System.out.println("  " + line));
  }

  private static void nearestCarDispatch() {
    System.out.println("\n=== B. Nearest-car dispatch (Strategy) ===");
    ElevatorSystem sys = new ElevatorSystem(2, 0, new NearestCarStrategy());
    sys.pressCarButton(2, 9);
    settle(sys);
    SchedulingStrategy nearest = new NearestCarStrategy();
    showPick(nearest, new HallCall(8, Direction.UP), sys.cars());
    showPick(nearest, new HallCall(1, Direction.UP), sys.cars());
  }

  private static void sectoringDispatch() {
    System.out.println("\n=== C. Sectoring dispatch (Strategy, 4 floors/zone, 3 cars) ===");
    ElevatorSystem sys = new ElevatorSystem(3, 0, new SectoringStrategy(4));
    SchedulingStrategy sectoring = new SectoringStrategy(4);
    showPick(sectoring, new HallCall(2, Direction.UP), sys.cars());
    showPick(sectoring, new HallCall(6, Direction.UP), sys.cars());
    showPick(sectoring, new HallCall(10, Direction.UP), sys.cars());
    showPick(sectoring, new HallCall(15, Direction.DOWN), sys.cars());
  }

  private static void doorSafetyInvariant() {
    System.out.println("\n=== D. Door-safety invariant (cannot move with doors open) ===");
    ElevatorCar car = new ElevatorCar(1, 4);
    car.requestStop(4);
    car.step();
    System.out.println("car1 f=" + car.currentFloor() + " " + car.state() + " (doors open)");
    try {
      car.moveUp();
    } catch (IllegalStateException e) {
      System.out.println("move blocked: " + e.getMessage());
    }
  }

  private static void wrongWayPenaltyAndAging() {
    System.out.println("\n=== E. Wrong-way penalty + starvation aging (cost function) ===");
    NearestCarStrategy strategy = new NearestCarStrategy();
    ElevatorCar upward = new ElevatorCar(1, 2);
    upward.requestStop(9);
    upward.step();
    HallCall opposite = new HallCall(1, Direction.DOWN);
    System.out.println(
        "car1 moving "
            + upward.direction()
            + "; opposite "
            + opposite
            + " cost="
            + strategy.cost(upward, opposite));
    for (int i = 0; i < 8; i++) {
      opposite.age();
    }
    System.out.println("after 8 ticks aging, cost=" + strategy.cost(upward, opposite));
  }

  private static void trace(ElevatorSystem sys) {
    int tick = 0;
    while (busy(sys) && tick < GUARD) {
      System.out.println("t" + tick + ": " + snapshot(sys));
      sys.controller().step();
      tick++;
    }
    System.out.println("t" + tick + ": " + snapshot(sys) + " [idle]");
  }

  private static void settle(ElevatorSystem sys) {
    int tick = 0;
    while (busy(sys) && tick < GUARD) {
      sys.controller().step();
      tick++;
    }
  }

  private static boolean busy(ElevatorSystem sys) {
    return !sys.controller().allIdle()
        || sys.cars().stream().anyMatch(car -> car.hasStops() || car.state() != ElevatorState.IDLE);
  }

  private static void showPick(SchedulingStrategy strategy, HallCall call, List<ElevatorCar> cars) {
    ElevatorCar pick = strategy.pickCar(call, cars);
    System.out.println(call + " -> car " + pick.id() + "  (" + positions(cars) + ")");
  }

  private static String snapshot(ElevatorSystem sys) {
    return sys.cars().stream()
        .map(
            car ->
                "car"
                    + car.id()
                    + " f="
                    + car.currentFloor()
                    + " "
                    + car.state()
                    + " "
                    + car.direction()
                    + " stops="
                    + car.pendingStops())
        .collect(Collectors.joining("  "));
  }

  private static String positions(List<ElevatorCar> cars) {
    return cars.stream()
        .map(car -> "car" + car.id() + "@" + car.currentFloor())
        .collect(Collectors.joining(", "));
  }
}

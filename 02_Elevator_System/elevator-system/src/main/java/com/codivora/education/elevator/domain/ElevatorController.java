package com.codivora.education.elevator.domain;

import com.codivora.education.elevator.scheduling.SchedulingStrategy;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Stream;

public final class ElevatorController {
  private final List<ElevatorCar> cars;
  private final SchedulingStrategy strategy;
  private final BlockingQueue<HallCall> pending = new LinkedBlockingQueue<>();

  public ElevatorController(List<ElevatorCar> cars, SchedulingStrategy strategy) {
    if (cars.isEmpty()) {
      throw new IllegalArgumentException("controller needs at least one car");
    }
    this.cars = List.copyOf(cars);
    this.strategy = strategy;
  }

  public void submitHallCall(HallCall call) {
    pending.offer(call);
  }

  public void submitCarCall(CarCall call) {
    carById(call.carId())
        .orElseThrow(() -> new IllegalArgumentException("no car " + call.carId()))
        .requestStop(call.floor());
  }

  public synchronized ElevatorCar dispatch(HallCall call) {
    ElevatorCar car = strategy.pickCar(call, cars);
    car.requestStop(call.floor());
    return car;
  }

  public void drainAndDispatch() {
    Stream.generate(pending::poll).takeWhile(Objects::nonNull).forEach(this::dispatch);
  }

  public void step() {
    agePending();
    drainAndDispatch();
    cars.forEach(ElevatorCar::step);
  }

  public boolean allIdle() {
    return pending.isEmpty() && cars.stream().allMatch(car -> car.state() == ElevatorState.IDLE);
  }

  public List<ElevatorCar> cars() {
    return cars;
  }

  private void agePending() {
    pending.forEach(HallCall::age);
  }

  private Optional<ElevatorCar> carById(int id) {
    return cars.stream().filter(car -> car.id() == id).findFirst();
  }
}

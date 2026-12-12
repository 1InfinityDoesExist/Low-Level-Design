package com.codivora.education.fooddelivery.service;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import com.codivora.education.fooddelivery.domain.MenuItem;
import com.codivora.education.fooddelivery.domain.Money;
import com.codivora.education.fooddelivery.domain.Restaurant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedData implements CommandLineRunner {
  private final DeliveryService deliveryService;

  public SeedData(DeliveryService deliveryService) {
    this.deliveryService = deliveryService;
  }

  @Override
  public void run(String... args) {
    Restaurant luigis =
        new Restaurant("r1", "Luigi's Pizza", new Location(19.100, 72.850))
            .addItem(new MenuItem("m1", "Margherita", Money.ofRupees(200)))
            .addItem(new MenuItem("m2", "Pepperoni", Money.ofRupees(260)))
            .addItem(new MenuItem("m3", "Garlic Bread", Money.ofRupees(120)));
    deliveryService.registerRestaurant(luigis);
    deliveryService.onlineAgent(new DeliveryAgent("a1", "Ravi", new Location(19.101, 72.851), 4.8));
    deliveryService.onlineAgent(
        new DeliveryAgent("a2", "Meena", new Location(19.103, 72.853), 4.9));
    deliveryService.onlineAgent(
        new DeliveryAgent("a3", "Sunil", new Location(19.099, 72.849), 4.5));
  }
}

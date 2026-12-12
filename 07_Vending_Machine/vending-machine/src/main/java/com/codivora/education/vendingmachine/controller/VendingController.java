package com.codivora.education.vendingmachine.controller;

import com.codivora.education.vendingmachine.dto.InsertMoneyRequest;
import com.codivora.education.vendingmachine.dto.PurchaseResponse;
import com.codivora.education.vendingmachine.dto.RefundResponse;
import com.codivora.education.vendingmachine.dto.StatusResponse;
import com.codivora.education.vendingmachine.service.VendingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vending")
public class VendingController {
  private final VendingService service;

  public VendingController(VendingService service) {
    this.service = service;
  }

  @PostMapping("/money")
  public StatusResponse insertMoney(@Valid @RequestBody InsertMoneyRequest request) {
    return service.insertMoney(request.denomination());
  }

  @PostMapping("/select/{slotCode}")
  public PurchaseResponse select(@PathVariable String slotCode) {
    return service.selectItem(slotCode);
  }

  @PostMapping("/cancel")
  public RefundResponse cancel() {
    return service.cancel();
  }

  @PostMapping("/restock/{slotCode}")
  public StatusResponse restock(
      @PathVariable String slotCode, @RequestParam(defaultValue = "5") int units) {
    return service.restock(slotCode, units);
  }

  @GetMapping("/status")
  public StatusResponse status() {
    return service.status();
  }
}

package com.codivora.education.vendingmachine.service;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.PurchaseResult;
import com.codivora.education.vendingmachine.domain.VendingMachine;
import com.codivora.education.vendingmachine.dto.PurchaseResponse;
import com.codivora.education.vendingmachine.dto.RefundResponse;
import com.codivora.education.vendingmachine.dto.StatusResponse;
import com.codivora.education.vendingmachine.factory.VendingMachineFactory;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class VendingService {
  private final VendingMachine machine = VendingMachineFactory.standardMachine();

  public synchronized StatusResponse insertMoney(Denomination denomination) {
    machine.insertMoney(denomination);
    return status();
  }

  public synchronized PurchaseResponse selectItem(String slotCode) {
    PurchaseResult result =
        machine
            .selectItem(slotCode)
            .orElseThrow(() -> new IllegalStateException("no item dispensed"));
    List<String> coins = result.changeCoins().stream().map(Denomination::name).toList();
    return new PurchaseResponse(
        result.product().name(),
        result.change().toString(),
        coins,
        machine.state().name(),
        machine.balance().toString());
  }

  public synchronized RefundResponse cancel() {
    String refunded = machine.cancel().toString();
    return new RefundResponse(refunded, machine.state().name(), machine.balance().toString());
  }

  public synchronized StatusResponse restock(String slotCode, int units) {
    machine.restock(slotCode, units);
    return status();
  }

  public synchronized StatusResponse status() {
    return new StatusResponse(
        machine.state().name(),
        machine.balance().toString(),
        machine.inventory().snapshot(),
        machine.bank().snapshot());
  }
}

package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.DispenseJamException;
import com.codivora.education.atm.exception.InsufficientFundsException;
import com.codivora.education.atm.exception.InvalidActionException;
import com.codivora.education.atm.transaction.TransactionResult;
import com.codivora.education.atm.transaction.WithdrawTransaction;

final class DispensingState extends AbstractAtmState {
  private final WithdrawTransaction transaction;
  private final Money amount;

  DispensingState(Atm atm, WithdrawTransaction transaction, Money amount) {
    super(atm, "DISPENSING");
    this.transaction = transaction;
    this.amount = amount;
  }

  TransactionResult execute() {
    atm.screen().show("debit-then-dispense, compensating reversal on jam");
    try {
      TransactionResult result = transaction.execute();
      atm.addWithdrawn(amount);
      atm.screen().show(result.message());
      atm.ejectCard();
      atm.setState(new IdleState(atm));
      return result;
    } catch (DispenseJamException jam) {
      atm.screen().show("JAM after debit -> reversal credited (idempotent); balance restored");
      atm.ejectCard();
      atm.setState(new IdleState(atm));
      throw jam;
    } catch (InsufficientFundsException race) {
      atm.screen().show("conditional debit lost a race -> insufficient funds");
      atm.ejectCard();
      atm.setState(new IdleState(atm));
      throw race;
    }
  }

  @Override
  public void cancel() {
    throw new InvalidActionException("cannot cancel while cash is being dispensed");
  }
}

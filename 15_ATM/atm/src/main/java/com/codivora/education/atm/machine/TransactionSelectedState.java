package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import com.codivora.education.atm.exception.AtmException;
import com.codivora.education.atm.exception.InvalidActionException;
import com.codivora.education.atm.transaction.Transaction;
import com.codivora.education.atm.transaction.TransactionResult;
import com.codivora.education.atm.transaction.WithdrawTransaction;
import com.codivora.education.atm.validation.WithdrawalRequest;

final class TransactionSelectedState extends AbstractAtmState {
  private final OperationType operation;

  TransactionSelectedState(Atm atm, OperationType operation) {
    super(atm, "TRANSACTION_SELECTED");
    this.operation = operation;
  }

  @Override
  public TransactionResult withdraw(Money amount) {
    requireOperation(OperationType.WITHDRAW, "withdraw");
    WithdrawalRequest request =
        new WithdrawalRequest(atm.currentAccount(), amount, atm.dailyLimit(), atm.dispenser());
    try {
      atm.validationChain().validate(request);
    } catch (AtmException rejection) {
      atm.screen().show("rejected: " + rejection.getMessage());
      atm.ejectCard();
      atm.setState(new IdleState(atm));
      throw rejection;
    }
    atm.screen().show("checks passed (daily limit, funds, cash) -> DISPENSING");
    WithdrawTransaction transaction =
        atm.txFactory().withdrawal(atm.currentAccount(), amount, atm.nextTxId());
    DispensingState dispensing = new DispensingState(atm, transaction, amount);
    atm.setState(dispensing);
    return dispensing.execute();
  }

  @Override
  public TransactionResult deposit(Money amount) {
    requireOperation(OperationType.DEPOSIT, "deposit");
    Transaction transaction = atm.txFactory().deposit(atm.currentAccount(), amount, atm.nextTxId());
    TransactionResult result = transaction.execute();
    atm.screen().show(result.message());
    atm.ejectCard();
    atm.setState(new IdleState(atm));
    return result;
  }

  @Override
  public Money checkBalance() {
    requireOperation(OperationType.BALANCE_INQUIRY, "check balance");
    Transaction transaction = atm.txFactory().balanceInquiry(atm.currentAccount());
    TransactionResult result = transaction.execute();
    atm.screen().show(result.message());
    atm.ejectCard();
    atm.setState(new IdleState(atm));
    return result.balance();
  }

  private void requireOperation(OperationType expected, String action) {
    if (operation != expected) {
      throw new InvalidActionException("selected " + operation + " -> cannot " + action);
    }
  }
}

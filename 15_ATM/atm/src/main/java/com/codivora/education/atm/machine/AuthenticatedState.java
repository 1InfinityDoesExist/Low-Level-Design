package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.OperationType;

final class AuthenticatedState extends AbstractAtmState {
  AuthenticatedState(Atm atm) {
    super(atm, "AUTHENTICATED");
  }

  @Override
  public void selectOperation(OperationType operation) {
    atm.screen().show("selected " + operation);
    atm.setState(new TransactionSelectedState(atm, operation));
  }
}

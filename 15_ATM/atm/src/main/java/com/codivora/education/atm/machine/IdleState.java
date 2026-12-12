package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Card;

final class IdleState extends AbstractAtmState {
  IdleState(Atm atm) {
    super(atm, "IDLE");
  }

  @Override
  public void insertCard(Card card) {
    Account account = atm.bank().accountFor(card);
    atm.startSession(card, account);
    atm.screen().show("card accepted for account " + card.accountNumber());
    atm.setState(new CardInsertedState(atm));
  }

  @Override
  public void cancel() {
    atm.screen().show("nothing to cancel (idle)");
  }
}

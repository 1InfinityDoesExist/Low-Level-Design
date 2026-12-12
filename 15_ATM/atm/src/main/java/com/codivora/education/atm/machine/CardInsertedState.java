package com.codivora.education.atm.machine;

import com.codivora.education.atm.exception.CardRetainedException;
import com.codivora.education.atm.exception.InvalidPinException;

final class CardInsertedState extends AbstractAtmState {
  private static final int MAX_PIN_ATTEMPTS = 3;

  CardInsertedState(Atm atm) {
    super(atm, "CARD_INSERTED");
  }

  @Override
  public void enterPin(String pin) {
    if (atm.auth().authenticate(atm.bank(), atm.currentCard(), pin)) {
      atm.screen().show("PIN verified by the bank (never stored on the ATM)");
      atm.setState(new AuthenticatedState(atm));
      return;
    }
    int attempts = atm.recordFailedPin();
    if (attempts >= MAX_PIN_ATTEMPTS) {
      atm.screen().show("3 wrong PINs -> card retained and flagged at the bank");
      atm.retainCard();
      atm.setState(new IdleState(atm));
      throw new CardRetainedException("card retained after 3 wrong PINs");
    }
    int remaining = MAX_PIN_ATTEMPTS - attempts;
    atm.screen().show("wrong PIN, " + remaining + " attempt(s) left");
    throw new InvalidPinException("wrong PIN, " + remaining + " attempt(s) left");
  }
}

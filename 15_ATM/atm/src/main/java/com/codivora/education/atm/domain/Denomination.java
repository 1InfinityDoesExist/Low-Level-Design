package com.codivora.education.atm.domain;

public enum Denomination {
  RS_2000(2000),
  RS_500(500),
  RS_200(200),
  RS_100(100);

  private final int rupees;

  Denomination(int rupees) {
    this.rupees = rupees;
  }

  public int rupees() {
    return rupees;
  }
}

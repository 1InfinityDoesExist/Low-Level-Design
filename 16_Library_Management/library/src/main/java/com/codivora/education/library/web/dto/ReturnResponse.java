package com.codivora.education.library.web.dto;

import com.codivora.education.library.service.ReturnReceipt;

public record ReturnResponse(String loanId, String fine, String heldForMemberId) {
  public static ReturnResponse from(ReturnReceipt receipt) {
    return new ReturnResponse(
        receipt.loanId(), receipt.fine().toString(), receipt.heldForMemberId().orElse(null));
  }
}

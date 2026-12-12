package com.codivora.education.splitwise.dto;

import com.codivora.education.splitwise.simplify.Transaction;
import java.util.List;

public record SettlementResponse(int transferCount, List<TransferView> transfers) {
  public static SettlementResponse from(List<Transaction> transactions) {
    List<TransferView> transfers =
        transactions.stream()
            .map(tx -> new TransferView(tx.from(), tx.to(), tx.amount().toString()))
            .toList();
    return new SettlementResponse(transfers.size(), transfers);
  }

  public record TransferView(String from, String to, String amount) {}
}

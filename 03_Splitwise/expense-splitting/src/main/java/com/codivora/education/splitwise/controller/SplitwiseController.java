package com.codivora.education.splitwise.controller;

import com.codivora.education.splitwise.dto.AddExpenseRequest;
import com.codivora.education.splitwise.dto.BalancesResponse;
import com.codivora.education.splitwise.dto.CreateGroupRequest;
import com.codivora.education.splitwise.dto.ExpenseResponse;
import com.codivora.education.splitwise.dto.GroupResponse;
import com.codivora.education.splitwise.dto.SettlementResponse;
import com.codivora.education.splitwise.service.ExpenseManager;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/groups")
public class SplitwiseController {
  private final ExpenseManager manager;

  public SplitwiseController(ExpenseManager manager) {
    this.manager = manager;
  }

  @PostMapping
  public ResponseEntity<GroupResponse> createGroup(@Valid @RequestBody CreateGroupRequest request) {
    GroupResponse body = GroupResponse.from(manager.createGroup(request.name(), request.members()));
    return ResponseEntity.status(HttpStatus.CREATED).body(body);
  }

  @GetMapping("/{groupId}")
  public GroupResponse group(@PathVariable String groupId) {
    return GroupResponse.from(manager.group(groupId));
  }

  @PostMapping("/{groupId}/expenses")
  public ResponseEntity<ExpenseResponse> addExpense(
      @PathVariable String groupId, @Valid @RequestBody AddExpenseRequest request) {
    ExpenseResponse body = ExpenseResponse.from(manager.addExpense(groupId, request.toCommand()));
    return ResponseEntity.status(HttpStatus.CREATED).body(body);
  }

  @PutMapping("/{groupId}/expenses/{expenseId}")
  public ExpenseResponse editExpense(
      @PathVariable String groupId,
      @PathVariable String expenseId,
      @Valid @RequestBody AddExpenseRequest request) {
    return ExpenseResponse.from(manager.editExpense(groupId, expenseId, request.toCommand()));
  }

  @GetMapping("/{groupId}/expenses")
  public List<ExpenseResponse> expenses(@PathVariable String groupId) {
    return manager.expenses(groupId).stream().map(ExpenseResponse::from).toList();
  }

  @GetMapping("/{groupId}/balances")
  public BalancesResponse balances(@PathVariable String groupId) {
    return BalancesResponse.from(manager.balances(groupId));
  }

  @GetMapping("/{groupId}/settlement")
  public SettlementResponse settlement(@PathVariable String groupId) {
    return SettlementResponse.from(manager.simplify(groupId));
  }
}

package com.codivora.education.splitwise.service;

import com.codivora.education.splitwise.domain.Expense;
import com.codivora.education.splitwise.domain.Group;
import com.codivora.education.splitwise.domain.User;
import com.codivora.education.splitwise.exception.NotFoundException;
import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.observer.ExpenseEvent;
import com.codivora.education.splitwise.observer.ExpenseObserver;
import com.codivora.education.splitwise.simplify.DebtSimplifier;
import com.codivora.education.splitwise.simplify.Transaction;
import com.codivora.education.splitwise.split.SplitFactory;
import com.codivora.education.splitwise.split.SplitInput;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ExpenseManager {
  private final SplitFactory splitFactory;
  private final DebtSimplifier debtSimplifier;
  private final List<ExpenseObserver> observers;
  private final Map<String, GroupLedger> ledgers = new ConcurrentHashMap<>();
  private final AtomicInteger groupSequence = new AtomicInteger();

  public ExpenseManager(
      SplitFactory splitFactory, DebtSimplifier debtSimplifier, List<ExpenseObserver> observers) {
    this.splitFactory = splitFactory;
    this.debtSimplifier = debtSimplifier;
    this.observers = List.copyOf(observers);
  }

  public Group createGroup(String name, List<String> memberNames) {
    if (memberNames.isEmpty()) {
      throw new IllegalArgumentException("a group needs at least one member");
    }
    List<User> members =
        memberNames.stream()
            .map(memberName -> new User(memberName, memberName))
            .collect(Collectors.toList());
    String id = "G" + groupSequence.incrementAndGet();
    Group group = new Group(id, name, members);
    ledgers.put(id, new GroupLedger(group));
    return group;
  }

  public Group group(String groupId) {
    return ledger(groupId).group();
  }

  public Expense addExpense(String groupId, ExpenseCommand command) {
    GroupLedger ledger = ledger(groupId);
    Map<String, Money> shares = validateAndSplit(ledger.group(), command);
    RecordedExpense recorded =
        ledger.record(
            command.paidBy(),
            command.total(),
            command.split().type(),
            shares,
            command.description(),
            command.idempotencyKey());
    if (recorded.created()) {
      publish(ledger.group(), recorded.expense());
    }
    return recorded.expense();
  }

  public Expense editExpense(String groupId, String expenseId, ExpenseCommand command) {
    GroupLedger ledger = ledger(groupId);
    boolean known =
        ledger.activeExpenses().stream().anyMatch(expense -> expense.id().equals(expenseId));
    if (!known) {
      throw new NotFoundException("expense " + expenseId + " not found in group " + groupId);
    }
    Map<String, Money> shares = validateAndSplit(ledger.group(), command);
    return ledger.replace(
        expenseId,
        command.paidBy(),
        command.total(),
        command.split().type(),
        shares,
        command.description(),
        command.idempotencyKey());
  }

  public Map<String, Money> balances(String groupId) {
    return ledger(groupId).netBalances();
  }

  public Money owes(String groupId, String debtor, String creditor) {
    return ledger(groupId).owes(debtor, creditor);
  }

  public List<Transaction> simplify(String groupId) {
    return debtSimplifier.simplify(ledger(groupId).netBalances());
  }

  public List<Expense> expenses(String groupId) {
    return ledger(groupId).activeExpenses();
  }

  private Map<String, Money> validateAndSplit(Group group, ExpenseCommand command) {
    if (!group.hasMember(command.paidBy())) {
      throw new IllegalArgumentException(command.paidBy() + " is not a member of the group");
    }
    SplitInput split = command.split();
    split.participants().stream()
        .filter(participant -> !group.hasMember(participant))
        .findFirst()
        .ifPresent(
            participant -> {
              throw new IllegalArgumentException(participant + " is not a member of the group");
            });
    return splitFactory.split(command.total(), split);
  }

  private void publish(Group group, Expense expense) {
    ExpenseEvent event =
        new ExpenseEvent(
            group.name(),
            expense.description(),
            expense.paidBy(),
            expense.total(),
            expense.shares().size());
    observers.forEach(observer -> observer.onExpenseAdded(event));
  }

  private GroupLedger ledger(String groupId) {
    GroupLedger ledger = ledgers.get(groupId);
    if (ledger == null) {
      throw new NotFoundException("group " + groupId + " not found");
    }
    return ledger;
  }
}

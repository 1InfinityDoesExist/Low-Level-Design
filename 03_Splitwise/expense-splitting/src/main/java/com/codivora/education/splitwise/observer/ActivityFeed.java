package com.codivora.education.splitwise.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public final class ActivityFeed implements ExpenseObserver {
  private final List<String> entries = new CopyOnWriteArrayList<>();

  @Override
  public void onExpenseAdded(ExpenseEvent event) {
    entries.add(
        event.paidBy()
            + " added \""
            + event.description()
            + "\" "
            + event.total()
            + " in "
            + event.groupName());
  }

  public List<String> entries() {
    return List.copyOf(entries);
  }
}

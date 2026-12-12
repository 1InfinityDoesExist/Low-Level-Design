package com.codivora.education.splitwise.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public final class NotificationService implements ExpenseObserver {
  private final List<String> pushes = new CopyOnWriteArrayList<>();

  @Override
  public void onExpenseAdded(ExpenseEvent event) {
    pushes.add(
        "push to "
            + event.participantCount()
            + " members: new expense "
            + event.total()
            + " ("
            + event.description()
            + ")");
  }

  public List<String> pushes() {
    return List.copyOf(pushes);
  }
}

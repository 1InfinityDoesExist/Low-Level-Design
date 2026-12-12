package com.codivora.education.splitwise.observer;

import com.codivora.education.splitwise.money.Money;

public record ExpenseEvent(
    String groupName, String description, String paidBy, Money total, int participantCount) {}

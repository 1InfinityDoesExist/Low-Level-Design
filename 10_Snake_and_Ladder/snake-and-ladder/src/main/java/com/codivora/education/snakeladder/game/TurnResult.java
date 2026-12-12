package com.codivora.education.snakeladder.game;

import com.codivora.education.snakeladder.board.MoveOutcome;

public record TurnResult(String player, MoveOutcome outcome, boolean extraTurn, boolean won) {}

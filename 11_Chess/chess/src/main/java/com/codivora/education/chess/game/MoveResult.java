package com.codivora.education.chess.game;

import com.codivora.education.chess.model.GameStatus;

public record MoveResult(boolean accepted, String detail, GameStatus status) {}

package com.codivora.education.chess.board;

import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.piece.Piece;

public record PlacedPiece(Position position, Piece piece) {}

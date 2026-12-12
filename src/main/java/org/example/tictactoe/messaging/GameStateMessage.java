package org.example.tictactoe.messaging;

import org.example.tictactoe.model.Game;

import java.time.LocalDateTime;
import java.util.List;

public record GameStateMessage(
        Long gameId,
        List<String> board,
        int boardSize,
        String currentPlayer,
        String winner,
        String status,
        LocalDateTime createdAt,
        Long startedAt,
        Long version) {

    public static org.example.tictactoe.messaging.GameStateMessage from(Game game) {
        return new org.example.tictactoe.messaging.GameStateMessage(
                game.getId(),
                List.copyOf(game.getBoard()),
                game.getBoardSize(),
                game.getCurrentPlayer(),
                game.getWinner(),
                game.getStatus(),
                game.getCreatedAt(),
                game.getStartedAt() == null ? null : game.getStartedAt().toEpochMilli(),
                game.getStateVersion()
        );
    }
}

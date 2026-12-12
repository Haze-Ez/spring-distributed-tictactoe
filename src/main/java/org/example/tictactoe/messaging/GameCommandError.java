package org.example.tictactoe.messaging;

    public record GameCommandError(
            Long gameId,
            Command command,
            Code code,
            String message) {

        public enum Command {
            SYNC,
            MOVE,
            UNDO
        }

        public enum Code {
            STATE_UNAVAILABLE,
            MOVE_REJECTED,
            UNDO_REJECTED
        }
    }
package org.example.tictactoe.messaging;

import java.security.Principal;

import org.example.tictactoe.model.Game;
import org.example.tictactoe.service.GameService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class GameMessagingController {

    private final GameService gameService;
    private final SimpMessagingTemplate messagingTemplate;

    public GameMessagingController(GameService gameService, SimpMessagingTemplate messagingTemplate) {
        this.gameService = gameService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/games/{gameId}/sync")
    public void synchronize(@DestinationVariable Long gameId, Principal principal) {
        try {
            Game game = gameService.getGameForUser(gameId, principal.getName());
            sendPrivateState(principal, GameStateMessage.from(game));
        } catch (RuntimeException exception) {
            sendPrivateError(principal, gameId,
                    GameCommandError.Command.SYNC,
                    GameCommandError.Code.STATE_UNAVAILABLE,
                    "Game state could not be loaded.");
        }
    }

    @MessageMapping("/games/{gameId}/move")
    public void move(@DestinationVariable Long gameId, @Payload MoveCommand command, Principal principal) {
        try {
            Game game = gameService.makeMove(gameId, command.position(), principal.getName());
            broadcastState(game);
        } catch (RuntimeException exception) {
            sendPrivateError(principal, gameId,
                    GameCommandError.Command.MOVE,
                    GameCommandError.Code.MOVE_REJECTED,
                    "The move was rejected.");
        }
    }

    @MessageMapping("/games/{gameId}/undo")
    public void undo(@DestinationVariable Long gameId, Principal principal) {
        try {
            Game game = gameService.undoMove(gameId, principal.getName());
            broadcastState(game);
        } catch (RuntimeException exception) {
            sendPrivateError(principal, gameId,
                    GameCommandError.Command.UNDO,
                    GameCommandError.Code.UNDO_REJECTED,
                    "Undo was rejected.");
        }
    }

    private void broadcastState(Game game) {
        messagingTemplate.convertAndSend(
                "/topic/games/" + game.getId(),
                GameStateMessage.from(game));
    }

    private void sendPrivateState(Principal principal, GameStateMessage state) {
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/games/" + state.gameId() + "/state",
                state);
    }

    private void sendPrivateError(
            Principal principal,
            Long gameId,
            GameCommandError.Command command,
            GameCommandError.Code code,
            String message) {
        if (principal == null) {
            return;
        }
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/games/" + gameId + "/errors",
                new GameCommandError(gameId, command, code, message));
    }
}

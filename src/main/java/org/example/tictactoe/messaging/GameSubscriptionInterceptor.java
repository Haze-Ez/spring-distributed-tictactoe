package org.example.tictactoe.messaging;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.example.tictactoe.service.GameService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class GameSubscriptionInterceptor implements ChannelInterceptor {

    private static final Pattern GAME_TOPIC =
            Pattern.compile("^/topic/games/(\\d+)$");
    private static final String GAME_TOPIC_PREFIX = "/topic/games/";

    private final GameService gameService;

    public GameSubscriptionInterceptor(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() != StompCommand.SUBSCRIBE) {
            return message;
        }

        String destination = accessor.getDestination();
        if (destination == null || !destination.startsWith(GAME_TOPIC_PREFIX)) {
            return message;
        }

        Matcher matcher = GAME_TOPIC.matcher(destination);
        if (!matcher.matches()) {
            throw new AccessDeniedException("Invalid game subscription destination.");
        }

        Principal user = accessor.getUser();
        if (user == null) {
            throw new AccessDeniedException(
                    "Authentication is required for game subscriptions.");
        }

        gameService.assertParticipant(
                Long.parseLong(matcher.group(1)),
                user.getName());

        return message;
    }
}
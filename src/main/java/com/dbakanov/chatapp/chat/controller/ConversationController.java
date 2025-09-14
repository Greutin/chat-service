package com.dbakanov.chatapp.chat.controller;

import com.dbakanov.chatapp.chat.dto.ChatMessageDTO;
import com.dbakanov.chatapp.chat.dto.ConversationDTO;
import com.dbakanov.chatapp.chat.dto.CreateConversationRequest;
import com.dbakanov.chatapp.chat.dto.CreateConversationResponse;
import com.dbakanov.chatapp.chat.service.ConversationService;
import com.dbakanov.chatapp.chat.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@Tag(
        name = "Conversations",
        description = "Conversation management endpoints"
)
@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final MessageService messageService;
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    @Operation(
            summary = "Get conversation messages",
            description = "Retrieve paginated messages from a specific conversation"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved messages",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - valid JWT token required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - user doesn't have access to this conversation"
            )
    })
    @GetMapping("/{conversationId}/messages")
    public Page<ChatMessageDTO> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        UUID userId = UUID.fromString(authentication.getName());
        return messageService.getMessages(conversationId, page, size, userId);
    }

    @Operation(
            summary = "Create conversation",
            description = "Create a new conversation between users"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Conversation successfully created",
                    content = @Content(schema = @Schema(implementation = CreateConversationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - valid JWT token required"
            )
    })
    @PostMapping
    public ResponseEntity<CreateConversationResponse> createChat(
            @RequestBody @Valid CreateConversationRequest req,
            Authentication authentication
    ) {
        UUID creatorId = UUID.fromString(authentication.getName());
        CreateConversationResponse response = conversationService.createConversation(req, creatorId);

        sendUserNotification(response.userId1(), response);
        sendUserNotification(response.userId2(), response);

        URI location = URI.create("/api/conversations/" + response.chatId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Get user conversations",
            description = "Retrieve paginated list of conversations for the authenticated user"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved conversations",
                    content = @Content(schema = @Schema(implementation = Page.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - valid JWT token required"
            )
    })
    @GetMapping
    public Page<ConversationDTO> getAllConversations(@PageableDefault(size = 20, sort = "username") Pageable pageable,
            Authentication authentication
    ) {
        UUID creatorId = UUID.fromString(authentication.getName());

        return conversationService.getUserConversations(creatorId, pageable);
    }

    private void sendUserNotification(UUID userId, CreateConversationResponse response) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/conversations",
                response
        );
    }
}

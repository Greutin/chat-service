package com.dbakanov.chatapp.chat.dto;

import java.util.UUID;

public record UserDTO (
        UUID id,
        String username
) {
}

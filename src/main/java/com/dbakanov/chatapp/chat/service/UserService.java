package com.dbakanov.chatapp.chat.service;

import com.dbakanov.chatapp.chat.dto.UserDTO;
import com.dbakanov.chatapp.chat.entity.User;
import com.dbakanov.chatapp.common.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Page<UserDTO> getAllUsers(UUID currentUserId, Pageable pageable) {
        return userRepository.findAllExcept(currentUserId, pageable)
                .map(this::mapToDTO);
    }

    private UserDTO mapToDTO(User u) {
        return new UserDTO(
                u.getId(),
                u.getUsername()
        );
    }
}

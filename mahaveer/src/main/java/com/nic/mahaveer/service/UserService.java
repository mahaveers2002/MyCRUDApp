package com.nic.mahaveer.service;

import com.nic.mahaveer.dto.UserDTO;
import com.nic.mahaveer.entity.UserEntity;
import com.nic.mahaveer.exception.ResourceNotFoundException;
import com.nic.mahaveer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Users can create their own account
    public UserDTO createUser(UserDTO userDTO) {
        // Prevent duplicate emails (optional but recommended)
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + userDTO.getEmail());
        }

        UserEntity user = new UserEntity();
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());

        // ✅ Encode password before saving
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        // Default role if not provided
        user.setRole(userDTO.getRole() != null ? userDTO.getRole() : "USER");

        UserEntity savedUser = userRepository.save(user);

        // Return DTO (omit password in response)
        UserDTO resp = new UserDTO();
        resp.setId(savedUser.getId());
        resp.setName(savedUser.getName());
        resp.setEmail(savedUser.getEmail());
        resp.setPhone(savedUser.getPhone());
        resp.setRole(savedUser.getRole());
        // Do NOT set password in response
        return resp;
    }

    // Users can view only their own data (no change in logic here)
    public UserDTO getUserById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        return dto;
    }

    // Users can update only their own data (do NOT override password here)
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update. User not found with id: " + id));

        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());

        // Role update only if you want to allow it (usually not for normal users)
        if (userDTO.getRole() != null) {
            user.setRole(userDTO.getRole());
        }

        UserEntity updated = userRepository.save(user);

        UserDTO resp = new UserDTO();
        resp.setId(updated.getId());
        resp.setName(updated.getName());
        resp.setEmail(updated.getEmail());
        resp.setPhone(updated.getPhone());
        resp.setRole(updated.getRole());
        return resp;
    }
}

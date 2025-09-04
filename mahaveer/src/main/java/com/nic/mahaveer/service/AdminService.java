package com.nic.mahaveer.service;

import com.nic.mahaveer.dto.UserDTO;
import com.nic.mahaveer.entity.UserEntity;
import com.nic.mahaveer.exception.ResourceNotFoundException;
import com.nic.mahaveer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    // Admin can view all users
    public List<UserDTO> getAllUsers() {
        List<UserEntity> users = userRepository.findAll();
        return users.stream().map(user -> {
            UserDTO dto = new UserDTO();
            dto.setId(user.getId());
            dto.setName(user.getName());
            dto.setEmail(user.getEmail());
            dto.setPhone(user.getPhone());
            return dto;
        }).collect(Collectors.toList());
    }

    // Admin can delete any user
    public void deleteUserByAdmin(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete. User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    // Admin can update any user's data
    public UserDTO updateUserByAdmin(Long id, UserDTO userDTO) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update. User not found with id: " + id));

        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());

        UserEntity updated = userRepository.save(user);

        userDTO.setId(updated.getId());
        return userDTO;
    }
}

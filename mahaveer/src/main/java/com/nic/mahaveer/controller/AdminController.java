package com.nic.mahaveer.controller;

import com.nic.mahaveer.dto.UserDTO;
import com.nic.mahaveer.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Admin can view all users
    @GetMapping("/users")
    public List<UserDTO> getAllUsers() {
        return adminService.getAllUsers();
    }

    // Admin can update any user
    @PutMapping("/users/{id}")
    public UserDTO updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        return adminService.updateUserByAdmin(id, userDTO);
    }

    // Admin can delete any user
    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        adminService.deleteUserByAdmin(id);
        return "User deleted by admin";
    }
}

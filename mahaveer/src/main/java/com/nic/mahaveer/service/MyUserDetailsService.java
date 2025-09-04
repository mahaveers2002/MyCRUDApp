package com.nic.mahaveer.service;

import com.nic.mahaveer.entity.UserEntity;
import com.nic.mahaveer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    //username parameter here is actually the email (you mapped email as username).

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // If you later add roles/authorities, replace Collections.emptyList() accordingly.
        return new User(user.getUsername(), user.getPassword(), Collections.emptyList());
    }
}

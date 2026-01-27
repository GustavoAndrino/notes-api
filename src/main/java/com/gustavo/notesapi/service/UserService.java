package com.gustavo.notesapi.service;

import com.gustavo.notesapi.model.UserAccount;
import com.gustavo.notesapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserAccount register (String username, String rawPassword){

        String u = normalize(username);

        if(u.isBlank()){
            throw new IllegalArgumentException("username cannot be blank");
        }

        if(rawPassword == null || rawPassword.isBlank()){
            throw new IllegalArgumentException("password cannot be blank");
        }

        if(userRepository.existsByUsername(u)){
            throw new IllegalArgumentException("username already exists");
        }

        UserAccount user = new UserAccount();

        user.setUsername(u);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setCreatedAt(Instant.now());

        return userRepository.save(user);
    }

    public boolean verifyPassword(String username, String rawPassaword){
        String u =  normalize(username);

        return userRepository.findByUsername(u)
                .map(user -> passwordEncoder.matches(rawPassaword, user.getPasswordHash()))
                .orElse(false);
    }

    public UserAccount getByUsernameOrThrow(String username) {
        String u = normalize(username);
        return userRepository.findByUsername(u)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
    }


    private String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase();
    }
}

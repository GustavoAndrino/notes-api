package com.gustavo.notesapi.controller;


import com.gustavo.notesapi.dto.LoginRequest;
import com.gustavo.notesapi.dto.RegisterRequest;
import com.gustavo.notesapi.dto.TokenResponse;
import com.gustavo.notesapi.security.JwtService;
import com.gustavo.notesapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest req){
        userService.register(req.username(), req.password());
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        boolean ok = userService.verifyPassword(req.username(), req.password());
        if (!ok) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtService.generateToken(req.username().trim().toLowerCase());
        return new TokenResponse(token);
    }

}

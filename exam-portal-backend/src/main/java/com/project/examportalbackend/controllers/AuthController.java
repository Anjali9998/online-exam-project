package com.project.examportalbackend.controllers;

import com.project.examportalbackend.models.LoginRequest;
import com.project.examportalbackend.models.LoginResponse;
import com.project.examportalbackend.models.User;
import com.project.examportalbackend.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private AuthService authService;

    // =========================
    // REGISTER USER (UPDATED)
    // =========================
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            User savedUser = authService.registerUserService(user);
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {

            // Username already exists
            if ("USERNAME_ALREADY_EXISTS".equals(e.getMessage())) {
                return ResponseEntity
                        .badRequest()
                        .body("Username already exists");
            }

            // Email already exists
            if ("EMAIL_ALREADY_EXISTS".equals(e.getMessage())) {
                return ResponseEntity
                        .badRequest()
                        .body("Email already registered");
            }

            // Any other error
            return ResponseEntity
                    .badRequest()
                    .body("Registration failed");
        }
    }

    // =========================
    // LOGIN USER (UNCHANGED)
    // =========================
    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody LoginRequest loginRequest) throws Exception {
        return authService.loginUserService(loginRequest);
    }
}
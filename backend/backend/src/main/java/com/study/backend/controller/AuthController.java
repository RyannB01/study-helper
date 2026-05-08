package com.study.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    @GetMapping("/status")
    public ResponseEntity<?> status(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return ResponseEntity.ok(Map.of("loggedIn", false));
        }
        return ResponseEntity.ok(Map.of(
            "loggedIn", true,
            "name", user.getAttribute("name") != null ? user.getAttribute("name") : "",
            "email", user.getAttribute("email") != null ? user.getAttribute("email") : ""
        ));
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginUrl() {
        return ResponseEntity.ok(Map.of(
            "loginUrl", "http://localhost:8080/oauth2/authorization/google"
        ));
    }
}

package com.project.controller;

import com.project.model.User;
import com.project.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/validate")
    public ResponseEntity<String> validateUser(@Valid @RequestBody User user) {
        String analysisResponse = userService.validateAndRegisterUser(user);
        return ResponseEntity.ok(analysisResponse);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
}

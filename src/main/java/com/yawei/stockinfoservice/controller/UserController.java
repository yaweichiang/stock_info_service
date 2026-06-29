package com.yawei.stockinfoservice.controller;

import com.yawei.stockinfoservice.dto.UserRequest;
import com.yawei.stockinfoservice.dto.UserResponse;
import com.yawei.stockinfoservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUser(userId));
    }

    @PostMapping("/{userId}/stocks/{stockCode}")
    public ResponseEntity<UserResponse> addStock(
            @PathVariable Long userId,
            @PathVariable String stockCode) {
        return ResponseEntity.ok(userService.addStock(userId, stockCode));
    }

    @DeleteMapping("/{userId}/stocks/{stockCode}")
    public ResponseEntity<Void> removeStock(
            @PathVariable Long userId,
            @PathVariable String stockCode) {
        userService.removeStock(userId, stockCode);
        return ResponseEntity.noContent().build();
    }
}

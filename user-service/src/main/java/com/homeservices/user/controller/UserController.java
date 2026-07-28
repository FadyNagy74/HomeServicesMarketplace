package com.homeservices.user.controller;

import com.homeservices.user.UserInfo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homeservices.user.service.UserService;
import com.homeservices.user.service.UserService.ProfessionType;
import com.homeservices.user.Results.Result;
import com.homeservices.user.SessionStoreUtil.Session;
import com.homeservices.user.SessionStoreUtil.SessionStoreUtil;
import com.homeservices.user.controller.UserController.LoginRequest;
import com.homeservices.user.controller.UserController.RegisterRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private UserService service;
    private SessionStoreUtil sessionStore;

    public UserController(UserService service, SessionStoreUtil sessionStore) {
        this.service = service;
        this.sessionStore = sessionStore;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterRequest request) {
        if (request.userName == null || request.userName.isEmpty() || request.password == null
                || request.password.isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password are required");
        }
        if (request.type != null && request.balance != null) {
            return ResponseEntity.badRequest().body("Can't have a profession and add balance at the same time");
        }
        if (request.type == null && request.balance == null) {
            return ResponseEntity.badRequest().body("Can't have no profession and no balance at the same time");
        }
        Result result = service.register(request.userName, request.password, request.type, request.balance);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getMessage());
        } else {
            return ResponseEntity.badRequest().body(result.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest request) {

        if (request.userName == null || request.password == null) {
            return ResponseEntity.badRequest().body(new Result(false, "Username and password are required"));
        }
        Result result = service.login(request.userName, request.password);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(401).body(result);
        }
    }

    @GetMapping("/validate-session")
    public ResponseEntity<?> validateSession(@RequestHeader("Authorization") String sessionId) {
        if (sessionId != null && sessionId.startsWith("Bearer ")) {
            sessionId = sessionId.substring(7);
        }
        Session session = sessionStore.getSession(sessionId);
        if (session == null) {
            return ResponseEntity.status(401).body(new Result(false, "Invalid or expired session"));
        }

        return ResponseEntity.ok(session);
    }

    @GetMapping
    public ResponseEntity<?> getAllUsers(
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        if (roles == null || !roles.contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403)
                    .body(new Result(false, "Unauthorized: Only admins can view all users"));
        }
        Result result = service.getAllUsers();
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/information")
    public ResponseEntity<?> getUserInformation(
            @RequestHeader("X-User-Id") Integer userId) {
        Result result = service.getUserInformation(userId);
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    public static class RegisterRequest {
        public String userName;
        public String password;
        public ProfessionType type;
        public Double balance;
    }

    public static class LoginRequest {
        public String userName;
        public String password;
    }

}

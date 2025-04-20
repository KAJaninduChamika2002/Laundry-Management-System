package org.example.laudarymanagement.controller;

import jakarta.validation.Valid;
import org.example.laudarymanagement.model.User;
import org.example.laudarymanagement.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public static class RegisterRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String phone;
        public String address;
        public String password;
    }

    public static class LoginRequest {
        public String email;
        public String password;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (userService.emailExists(request.email)) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "Email already in use");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }

        User user = new User();
        user.setFirstName(request.firstName);
        user.setLastName(request.lastName);
        user.setEmail(request.email);
        user.setPhone(request.phone);
        user.setAddress(request.address);

        User created = userService.register(user, request.password);

        Map<String, Object> body = new HashMap<>();
        body.put("id", created.getId());
        body.put("firstName", created.getFirstName());
        body.put("lastName", created.getLastName());
        body.put("email", created.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return userService.findByEmail(request.email)
                .filter(u -> userService.checkPassword(request.password, u.getPasswordHash()))
                .<ResponseEntity<?>>map(u -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("message", "Login successful");
                    body.put("user", Map.of(
                            "id", u.getId(),
                            "firstName", u.getFirstName(),
                            "lastName", u.getLastName(),
                            "email", u.getEmail()
                    ));
                    return ResponseEntity.ok(body);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Invalid email or password")));
    }
}





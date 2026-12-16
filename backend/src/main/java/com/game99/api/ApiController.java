package com.game99.api;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(
    origins = {
        "http://localhost:5502",
        "http://127.0.0.1:5502",
        "http://localhost:5500",
        "http://127.0.0.1:5500",
        "https://game99-8bvt3clmb-somtochukwu.vercel.app",
        "https://game99-five.vercel.app",
        "https://game99-somtochukwu.vercel.app"
    },
    allowCredentials = "true"
)
public class ApiController {

    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public ApiController(UserRepository users) {
        this.users = users;
    }

    public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 80) String name,
        @NotBlank @Email @Size(max = 190) String email,
        @NotBlank String phoneNumber,
        @NotBlank @Size(min = 8, max = 72) String password
    ) {}

    public record LoginRequest(
        @NotBlank String identifier,
        @NotBlank String password
    ) {}

    public record GuessRequest(@Min(1) @Max(5) int guess) {}

    private String normalizePhone(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Enter a valid phone number.");
        }

        String value = input.trim().replaceAll("[^0-9+]", "");

        if (value.startsWith("00")) {
            value = "+" + value.substring(2);
        } else if (value.startsWith("0")) {
            value = "+234" + value.substring(1);
        } else if (value.startsWith("234")) {
            value = "+" + value;
        }

        if (!value.startsWith("+")) {
            throw new IllegalArgumentException(
                "Include your country code, e.g. +2348012345678."
            );
        }

        String digits = value.substring(1);

        if (!digits.matches("[0-9]{8,15}")) {
            throw new IllegalArgumentException(
                "Enter a valid international phone number."
            );
        }

        return "+" + digits;
    }

    private ResponseStatusException invalidLogin() {
        return new ResponseStatusException(
            HttpStatus.UNAUTHORIZED,
            "Invalid email/phone number or password."
        );
    }

    private User current(HttpSession session) {
        Object id = session.getAttribute("uid");

        if (id == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Please log in."
            );
        }

        return users.findById((Long) id).orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Session expired."
            )
        );
    }

    private Map<String, Object> profile(User user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.id);
        result.put("name", user.name);
        result.put("email", user.email);
        result.put("phoneNumber",
            user.phoneNumber == null ? "" : user.phoneNumber);
        result.put("role", user.role);
        result.put("demoPoints", user.demoPoints);
        result.put("gamesPlayed", user.gamesPlayed);
        return result;
    }

    @PostMapping("/auth/register")
    public Map<String, Object> register(
        @Valid @RequestBody RegisterRequest request,
        HttpSession session
    ) {
        String email = request.email().trim().toLowerCase();

        String phone;
        try {
            phone = normalizePhone(request.phoneNumber());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, ex.getMessage()
            );
        }

        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An account with that email already exists."
            );
        }

        if (users.existsByPhoneNumber(phone)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An account with that phone number already exists."
            );
        }

        User user = new User();
        user.name = request.name().trim();
        user.email = email;
        user.phoneNumber = phone;
        user.passwordHash = encoder.encode(request.password());

        users.save(user);

        return profile(user);
    }

    @PostMapping("/auth/login")
    public Map<String, Object> login(
        @Valid @RequestBody LoginRequest request,
        HttpSession session
    ) {
        String identifier = request.identifier().trim();
        Optional<User> found;

        if (identifier.contains("@")) {
            found = users.findByEmailIgnoreCase(identifier.toLowerCase());
        } else {
            try {
                found = users.findByPhoneNumber(normalizePhone(identifier));
            } catch (IllegalArgumentException ex) {
                throw invalidLogin();
            }
        }

        User user = found.orElseThrow(this::invalidLogin);

        if (!encoder.matches(request.password(), user.passwordHash)) {
            throw invalidLogin();
        }

        session.setAttribute("uid", user.id);
        return profile(user);
    }

    @GetMapping("/auth/me")
    public Map<String, Object> me(HttpSession session) {
        return profile(current(session));
    }

    @PostMapping("/auth/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out.");
    }

    @PostMapping("/games/spin")
    public Map<String, Object> spin(HttpSession session) {
        User user = current(session);

        int result = random.nextInt(10);
        long reward = result == 0 ? 25 : result < 4 ? 5 : 0;

        user.demoPoints += reward;
        user.gamesPlayed++;
        users.save(user);

        return Map.of(
            "message", reward > 0
                ? "You won " + reward + " demo points!"
                : "No points this time. Try again.",
            "demoPoints", user.demoPoints,
            "reward", reward,
            "symbol", result
        );
    }

    @PostMapping("/games/guess")
    public Map<String, Object> guess(
        @Valid @RequestBody GuessRequest request,
        HttpSession session
    ) {
        User user = current(session);

        int answer = random.nextInt(5) + 1;
        long reward = answer == request.guess() ? 10 : 0;

        user.demoPoints += reward;
        user.gamesPlayed++;
        users.save(user);

        return Map.of(
            "message", reward > 0
                ? "Correct! You earned 10 demo points."
                : "Not this time. The number was " + answer + ".",
            "demoPoints", user.demoPoints,
            "reward", reward
        );
    }

    @GetMapping("/admin/users")
    public Object adminUsers(HttpSession session) {
        User user = current(session);

        if (!"ADMIN".equals(user.role)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Admin access required."
            );
        }

        return users.findAll().stream()
            .map(this::profile)
            .toList();
    }

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of(
            "application", "GAME99",
            "status", "running",
            "stage", "phase-2-demo"
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, String>> handleResponseStatusException(
            ResponseStatusException ex) {

        String message = ex.getReason() != null
                ? ex.getReason()
                : "Request failed. Please try again.";

        return org.springframework.http.ResponseEntity
                .status(ex.getStatusCode())
                .body(java.util.Map.of("message", message));
    }
}


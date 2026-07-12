package com.assetflow.controller;

import com.assetflow.service.AuthService;
import com.assetflow.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final OtpService otpService;

    /**
     * Step 1: User submits signup form → we send OTP to their email.
     * Payload (name, password) is stored alongside OTP for step 2.
     */
    @PostMapping("/signup/send-otp")
    public ResponseEntity<?> sendSignupOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        // Store signup data with the OTP so we can create account after verification
        var payload = Map.of(
                "firstName", body.get("firstName"),
                "lastName", body.get("lastName"),
                "email", email,
                "password", body.get("password")
        );
        String maskedEmail = otpService.sendOtp(email, payload);
        return ResponseEntity.ok(Map.of("message", "OTP sent to " + maskedEmail, "maskedEmail", maskedEmail));
    }

    /**
     * Step 2: User submits OTP → we verify it and create the account.
     */
    @PostMapping("/signup/verify-otp")
    public ResponseEntity<?> verifySignupOtp(@RequestBody Map<String, String> body) {
        var payload = otpService.verify(body.get("email"), body.get("otp"));
        // OTP valid — create the account now
        return ResponseEntity.ok(authService.signup(
                payload.get("firstName"), payload.get("lastName"),
                payload.get("email"), payload.get("password")));
    }

    /**
     * Direct signup (kept for backward compat / admin seeding).
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(authService.signup(
                body.get("firstName"), body.get("lastName"),
                body.get("email"), body.get("password")));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(authService.login(body.get("email"), body.get("password")));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@org.springframework.security.core.annotation.AuthenticationPrincipal
                                     com.assetflow.entity.Employee emp) {
        return ResponseEntity.ok(authService.toMap(emp));
    }
}

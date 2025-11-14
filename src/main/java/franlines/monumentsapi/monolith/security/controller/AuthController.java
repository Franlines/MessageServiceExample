package franlines.monumentsapi.monolith.security.controller;


import franlines.monumentsapi.monolith.security.dto.AuthResponse;
import franlines.monumentsapi.monolith.security.dto.LoginRequest;
import franlines.monumentsapi.monolith.security.dto.MessageResponse;
import franlines.monumentsapi.monolith.security.dto.RegisterRequest;
import franlines.monumentsapi.monolith.security.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/confirm")
    public ResponseEntity<MessageResponse> confirmEmail(@RequestParam String token) {
        return ResponseEntity.ok(authService.confirmEmail(token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestHeader("Authorization") String authHeader) {
        return ResponseEntity.ok(authService.refreshToken(authHeader));
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<MessageResponse> resendConfirmation(@RequestParam String email) {
        return ResponseEntity.ok(authService.resendConfirmationEmail(email));
    }

}
package franlines.monumentsapi.monolith.security.service;


import franlines.monumentsapi.monolith.email.service.EmailService;
import franlines.monumentsapi.monolith.persistence.entities.User;
import franlines.monumentsapi.monolith.persistence.repository.UserRepository;
import franlines.monumentsapi.monolith.security.dto.AuthResponse;
import franlines.monumentsapi.monolith.security.dto.LoginRequest;
import franlines.monumentsapi.monolith.security.dto.MessageResponse;
import franlines.monumentsapi.monolith.security.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Transactional
    public MessageResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        String confirmationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(false)
                .confirmationToken(confirmationToken)
                .tokenCreationDate(LocalDateTime.now())
                .tokenRenewed(false)
                .role("USER")
                .build();

        userRepository.save(user);

        emailService.sendConfirmationEmail(user.getEmail(), confirmationToken);

        return new MessageResponse("Usuario registrado. Por favor, confirma tu email.");
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!user.isEnabled()) {
            throw new RuntimeException("Por favor, confirma tu email antes de iniciar sesión");
        }

        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole())
                .build();

        var token = jwtService.generateToken(userDetails);

        return new AuthResponse(token, user.getEmail(), user.getName());
    }

    @Transactional
    public MessageResponse confirmEmail(String token) {
        User user = userRepository.findByConfirmationToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        LocalDateTime expirationTime = user.getTokenCreationDate().plusHours(24);
        LocalDateTime now = LocalDateTime.now();

        // CASO 1: Token expirado
        if (expirationTime.isBefore(now)) {
            // Verificar si ya se había renovado antes
            if (!user.isTokenRenewed()) {
                //Primera expiración → renovar token y reenviar correo
                String newToken = UUID.randomUUID().toString();
                user.setConfirmationToken(newToken);
                user.setTokenCreationDate(now);
                user.setTokenRenewed(true);
                userRepository.save(user);

                emailService.sendReminderEmail(user.getEmail(), newToken);
                return new MessageResponse("Tu enlace había expirado. Se ha enviado un nuevo correo de confirmación.");
            }
        }

        // CASO 2: Token válido → confirmar usuario
        user.setEnabled(true);
        user.setConfirmationToken(null);
        user.setTokenCreationDate(null);
        user.setTokenRenewed(false);
        userRepository.save(user);

        return new MessageResponse("Email confirmado exitosamente. Ya puedes iniciar sesión.");
    }


    public AuthResponse refreshToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Token inválido o ausente");
        }

        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!jwtService.isTokenValid(token, user)) {
            throw new RuntimeException("Token inválido o expirado");
        }

        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole())
                .build();

        var newToken = jwtService.generateToken(userDetails);

        return new AuthResponse(newToken, user.getEmail(), user.getName());
    }


    @Transactional
    public MessageResponse resendConfirmationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (user.isEnabled()) {
            return new MessageResponse("El correo ya fue confirmado.");
        }

        // Generar un nuevo token
        String newToken = UUID.randomUUID().toString();
        user.setConfirmationToken(newToken);
        user.setTokenCreationDate(LocalDateTime.now());
        userRepository.save(user);

        // Reenviar el correo
        emailService.sendConfirmationEmail(user.getEmail(), newToken);

        return new MessageResponse("Se ha reenviado el correo de confirmación.");
    }
}
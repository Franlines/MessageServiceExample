package franlines.monumentsapi.monolith.security.service;

import franlines.monumentsapi.monolith.email.service.EmailService;
import franlines.monumentsapi.monolith.persistence.entities.User;
import franlines.monumentsapi.monolith.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountCleanupService {

    private final UserRepository userRepository;
    private final EmailService emailService;

    /**
     * Se ejecuta cada día a las 2:00 AM
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void processExpiredAccounts() {
        LocalDateTime now = LocalDateTime.now();

        // Usuarios no confirmados
        List<User> pendingUsers = userRepository.findByEnabledFalse();

        for (User user : pendingUsers) {
            if (user.getTokenCreationDate().plusHours(24).isBefore(now)) {

                if (!user.isTokenRenewed()) {
                    // Primera expiración → renovar token
                    String newToken = UUID.randomUUID().toString();
                    user.setConfirmationToken(newToken);
                    user.setTokenCreationDate(now);
                    user.setTokenRenewed(true);
                    userRepository.save(user);

                    emailService.sendReminderEmail(user.getEmail(), newToken);
                    System.out.println("Recordatorio enviado a: " + user.getEmail());
                } else {
                    // Segunda expiración → eliminar cuenta
                    emailService.sendAccountDeletedEmail(user.getEmail(), user.getName());
                    userRepository.delete(user);
                    System.out.println("Usuario eliminado por inactividad: " + user.getEmail());
                }
            }
        }
    }
}

package franlines.monumentsapi.monolith.email.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendConfirmationEmail(String toEmail, String token) {
        String confirmationUrl = baseUrl + "/api/auth/confirm?token=" + token;

        String htmlContent = """
            <html>
            <body style="font-family: Arial, sans-serif;">
                <div style="max-width: 600px; margin: 20px auto; background: #ffffff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); padding: 20px;">
                    <h2 style="color: #007bff; text-align: center;">Confirma tu registro</h2>
                    <p>Hola,</p>
                    <p>Gracias por registrarte en nuestra aplicación.</p>
                    <p>Por favor, confirma tu email haciendo clic en el siguiente botón:</p>
                    <p style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background-color:#007bff;color:white;padding:12px 25px;text-decoration:none;border-radius:5px;display:inline-block;">
                            Confirmar correo
                        </a>
                    </p>
                    <p>Este enlace expirará en <strong>24 horas</strong>.</p>
                    <p>Si no te has registrado, ignora este correo.</p>
                    <p style="margin-top: 30px;">Saludos,<br>El equipo</p>
                </div>
            </body>
            </html>
            """.formatted(confirmationUrl);

        sendHtmlEmail(toEmail, "Confirma tu registro", htmlContent);
    }


    public void sendReminderEmail(String toEmail, String token) {
        String confirmationUrl = baseUrl + "/api/auth/confirm?token=" + token;

        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Recordatorio de confirmación</h2>
                    <p>Hola,</p>
                    <p>Parece que no confirmaste tu correo en el plazo de 24 horas.</p>
                    <p>Por favor, confirma tu cuenta haciendo clic en el siguiente botón:</p>
                    <p>
                        <a href="%s" style="background-color:#007bff;color:white;padding:10px 20px;text-decoration:none;border-radius:4px;">
                            Confirmar correo
                        </a>
                    </p>
                    <p>Este nuevo enlace expirará en 24 horas.</p>
                </body>
                </html>
                """.formatted(confirmationUrl);

        sendHtmlEmail(toEmail, "Recordatorio: confirma tu cuenta", htmlContent);
    }

    public void sendAccountDeletedEmail(String toEmail, String name) {
        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Cuenta eliminada</h2>
                    <p>Hola %s,</p>
                    <p>No confirmaste tu correo tras dos avisos, por lo que tu cuenta ha sido eliminada automáticamente.</p>
                    <p>Si deseas registrarte nuevamente, puedes hacerlo cuando quieras.</p>
                    <p>Saludos,<br>El equipo</p>
                </body>
                </html>
                """.formatted(name);

        sendHtmlEmail(toEmail, "Tu cuenta ha sido eliminada", htmlContent);
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo HTML", e);
        }
    }
}
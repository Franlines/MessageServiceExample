package franlines.monumentsapi.monolith.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


//Objeto enviado para realizar el ingreso del usuario.
//  - Devuelve error si el usuario no ha validado el correo.
@Data
public class LoginRequest {
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}
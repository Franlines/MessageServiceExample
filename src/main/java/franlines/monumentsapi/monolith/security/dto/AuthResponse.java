package franlines.monumentsapi.monolith.security.dto;

import lombok.AllArgsConstructor;
import lombok.Data;


//Objeto devuelto al ingresar el usuario
@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String email;
    private String name;
}

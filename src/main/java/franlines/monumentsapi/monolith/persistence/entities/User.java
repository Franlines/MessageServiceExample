package franlines.monumentsapi.monolith.persistence.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = false;

    private String confirmationToken;

    @Column(name = "token_renewed")
    private boolean tokenRenewed;

    private LocalDateTime tokenCreationDate;

    @Column(nullable = false)
    private String role = "USER";
}
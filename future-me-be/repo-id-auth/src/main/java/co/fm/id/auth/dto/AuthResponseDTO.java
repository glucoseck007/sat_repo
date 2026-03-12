package co.fm.id.auth.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthResponseDTO {
    private String accountId;
    private String email;
    private String username;
    private String role;
    private String fullName;
}

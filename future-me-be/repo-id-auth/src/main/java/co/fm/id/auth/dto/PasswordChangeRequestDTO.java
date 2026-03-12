package co.fm.id.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class PasswordChangeRequestDTO {
    @Size(message = "OLD_PASSWORD_INVALID")
    String oldPassword;

    @Size(min = 8, message = "NEW_PASSWORD_INVALID")
    String newPassword;

}

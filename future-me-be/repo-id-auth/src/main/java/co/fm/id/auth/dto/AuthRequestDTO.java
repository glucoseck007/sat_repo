package co.fm.id.auth.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequestDTO {
    @Required
    private String username;
    @Required
    private String password;
}

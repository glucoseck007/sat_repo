package co.fm.id.auth.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForgetPasswordRequestDTO {

    @Required
    String email;
}

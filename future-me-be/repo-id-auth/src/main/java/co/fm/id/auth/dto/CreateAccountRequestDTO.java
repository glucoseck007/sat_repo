package co.fm.id.auth.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateAccountRequestDTO {

    @Required
    String email;

    @Required
    String firstName;

    @Required
    String lastName;

    @Required
    String password;

    @Required
    LocalDate dob;

    @Required
    String phone;

    @Required
    String address;

    @Required
    String gender;

    @Required
    String education;
}

package co.fm.id.api.dto;


import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

//@Builder
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AccountDTO {
    private String accountId;

    private String username;

    private String email;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String address;

    private String gender;

    private LocalDate dob;

    private String avatar;

    private String status;

    private String roleName;

    private LocalDateTime createdAt;
}

package co.fm.ex.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountDTO {
    private String accountId;
    private String username;
    private String email;
    private String firstname;
    private String lastname;
    private String phoneNumber;
    private String address;
    private LocalDate dob;
}

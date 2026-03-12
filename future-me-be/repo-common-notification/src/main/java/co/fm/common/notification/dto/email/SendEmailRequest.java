package co.fm.common.notification.dto.email;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendEmailRequest {
    private List<String> to; // Primary recipients
    private List<String> cc; // Optional: CC recipients
    private List<String> bcc; // Optional: BCC recipients
    private String subject;  // Email subject
    private String body; // Email body (OTP or other content)

}

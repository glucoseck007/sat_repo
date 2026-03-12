package co.fm.common.notification.dto.email;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendOtpEmailRequest {
    private String to;            // Single recipient
    private String subject;
    private String body;
    private boolean isHtml;

}

package co.fm.id.auth.dto;

import co.fm.common.framework.validation.Required;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyOtpRequestDTO {
    @Required
    private String email;
    @Required
    private String otp;
}

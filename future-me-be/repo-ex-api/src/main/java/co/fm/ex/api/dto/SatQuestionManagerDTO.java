package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatQuestionManagerDTO {
    @Required
    private String questionId;
    @Required
    private String level;
    @Required
    private String type;
    @Required
    private String questionTitle;
    private boolean isVerify;
    @Required
    private String questionType;
    private String questionDomain;
    private String questionModule;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

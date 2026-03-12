package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatQuestionDetailsDTO {
    @Required
    private String questionId;
    @Required
    private String level;
    @Required
    private String type;
    @Required
    private String questionTitle;
    private String questionImage;
    private String questionWhenRight;
    private String questionWhenWrong;
    private String questionGeneralFeedback;
    private boolean isVerify;
    private String status;
    @Required
    private String questionTypeId;
    private String questionType;
    private String questionDomainId;
    private String questionDomain;
    private String questionModuleId;
    private String questionModule;
    @Required
    private List<SatAnswerDTO> answers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatQuestionInsertDTO {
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
    private boolean verified;
    @Required
    private String questionType;
    private String questionDomain;
    private String questionModule;
    @Required
    private List<SatAnswerInsertDTO> answers;
}

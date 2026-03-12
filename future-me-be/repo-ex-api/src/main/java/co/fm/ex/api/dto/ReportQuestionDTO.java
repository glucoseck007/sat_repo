package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ReportQuestionDTO {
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
    private String questionType;
    private String questionModule;
    @Required
    private List<SatAnswerDTO> answers;
    private String process;
    private boolean isCorrect;
    private List<ReportAnswerDTO> chosenAnswers; // get value from report answer;
}

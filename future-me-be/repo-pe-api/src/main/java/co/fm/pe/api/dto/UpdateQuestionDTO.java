package co.fm.pe.api.dto;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateQuestionDTO {
    @Required
    private String questionId;
    @Required
    private String type;
    private String description;
    @Required
    private String questionTitle;
    private String questionImage;
    private String questionVideo;
    private String questionAudio;
    private String questionWhenRight;
    private String questionWhenWrong;
    private String questionGeneralFeedback;
    @Required
    private List<UpdateAnswerDTO> answers;
    private ApiResponseResult status;
    private String message;
}

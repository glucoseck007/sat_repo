package co.fm.ex.api.dto;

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
public class SatSubmitQuestionDTO {
    @Required
    private String questionId;
    @Required
    private List<String> lstAnswerValue;
}

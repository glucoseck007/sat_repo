package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatAnswerDTO {
    @Required
    private String answerId;
    @Required
    private String value;
    private String image;
    @Required
    private boolean isCorrectAnswer;
}

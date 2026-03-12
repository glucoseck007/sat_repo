package co.fm.pe.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAnswerDTO {
    @Required
    private String answerId;
    @Required
    private String value;
    private String image;
    @Required
    private Boolean isCorrectAnswer;
}

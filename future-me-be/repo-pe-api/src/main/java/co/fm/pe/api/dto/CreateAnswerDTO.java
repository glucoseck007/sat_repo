package co.fm.pe.api.dto;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAnswerDTO {
    @Required
    private String value;
    private String image;
    @Required
    private Boolean isCorrectAnswer;
}

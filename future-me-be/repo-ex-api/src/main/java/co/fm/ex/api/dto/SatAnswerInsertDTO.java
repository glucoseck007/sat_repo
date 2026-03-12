package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SatAnswerInsertDTO {
    @Required
    private String value;
    private String image;
    @Required
    private boolean isCorrectAnswer;
}

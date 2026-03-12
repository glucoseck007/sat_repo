package co.fm.pe.api.dto;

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
public class UpdateExamDTO {
    @Required
    private String examId;
    @Required
    private String title;
    private String tag;
    private String description;
    private List<UpdateQuestionDTO> questions;
}

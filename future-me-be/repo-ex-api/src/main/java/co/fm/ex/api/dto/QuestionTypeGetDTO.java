package co.fm.ex.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuestionTypeGetDTO {
    private String questionTypeId;
    private String questionTypeName;
    private Boolean isDeleted;
}

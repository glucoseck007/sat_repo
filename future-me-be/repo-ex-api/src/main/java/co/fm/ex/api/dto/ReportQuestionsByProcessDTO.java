package co.fm.ex.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportQuestionsByProcessDTO {
    private String process;
    private Integer numberCorrectAnswer;
    private Integer numberIncorrectAnswer;
    private List<ReportQuestionDTO> questions;
}

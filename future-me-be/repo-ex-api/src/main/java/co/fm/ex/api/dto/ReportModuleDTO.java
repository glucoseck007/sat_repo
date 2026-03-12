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
public class ReportModuleDTO {
    private String moduleName;
    private Integer finalScore;
    private List<ReportQuestionsByProcessDTO> processes;
}

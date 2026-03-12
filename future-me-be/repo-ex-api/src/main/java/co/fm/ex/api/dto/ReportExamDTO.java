package co.fm.ex.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportExamDTO {
    private String reportId;
    private String accountId;
    private String examId;
    private String examTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String progress;
    private Integer finalScore;
    private List<ReportModuleDTO> modules;

}

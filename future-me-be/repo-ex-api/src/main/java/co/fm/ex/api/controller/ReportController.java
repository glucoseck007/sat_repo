package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.service.ReportService;
import co.fm.ex.common.util.SatReportMode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/")
@Validated
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{examId}/report")
    public ResponseEntity<RestApiResponse<Object>> getReport(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @PathVariable(required = false) String examId
    ) {
        return reportService.getReportExam(header, examId, SatReportMode.TEST);
    }

    @GetMapping("/get-report-practice-exam")
    public ResponseEntity<RestApiResponse<Object>> getReportForPractice(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestParam(required = false) String examId
    ) {
        return reportService.getReportExam(header, examId, SatReportMode.PRACTICE);
    }
}

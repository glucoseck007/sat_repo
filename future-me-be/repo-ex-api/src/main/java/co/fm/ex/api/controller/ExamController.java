package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.SatSubmitQuestionDTO;
import co.fm.ex.api.service.ExamInitiatorService;
import co.fm.ex.api.service.ExamSubmitService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/sat")
@Validated
public class ExamController {

    private final ExamInitiatorService examInitiatorService;
    private final ExamSubmitService examSubmitService;

    public ExamController(ExamInitiatorService examInitiatorService, ExamSubmitService examSubmitService) {
        this.examInitiatorService = examInitiatorService;
        this.examSubmitService = examSubmitService;
    }

    @GetMapping("/exam")
    public ResponseEntity<RestApiResponse<Object>> start(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestParam(required = false) String examId
    ) {
        if (examId == null) {
            return examInitiatorService.handleStartExam(header);
        } else {
            return examInitiatorService.handleContinueExam(header, examId);
        }
    }

    @PostMapping("/{examId}/submit")
    public ResponseEntity<RestApiResponse<Object>> submit(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String examId,
            @RequestBody List<SatSubmitQuestionDTO> requestBody

    ) {
        return examSubmitService.handleSubmit(header, examId, requestBody);
    }
}

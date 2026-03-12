package co.fm.pe.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.pe.api.dto.CreateExamDTO;
import co.fm.pe.api.dto.UpdateExamDTO;
import co.fm.pe.api.service.ExamManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/manage/exam")
@Validated
public class ExamManageController {

    private final ExamManageService examManageService;

    @Autowired
    public ExamManageController(ExamManageService examManageService) {
        this.examManageService = examManageService;
    }

    @PostMapping("/create")
    public ResponseEntity<RestApiResponse<Object>> create(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody CreateExamDTO requestBody
    ){
        return examManageService.create(header, requestBody);
    }

    @PostMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> update(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody UpdateExamDTO requestBody
    ){
        return examManageService.update(header, requestBody);
    }
}

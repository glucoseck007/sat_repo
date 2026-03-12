package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.service.QuestionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/question/type")
@Validated
public class QuestionTypeController {
    QuestionTypeService questionTypeService;
    @Autowired
    public QuestionTypeController(QuestionTypeService questionTypeService) {
        this.questionTypeService = questionTypeService;
    }

    @GetMapping("/all")
    public ResponseEntity<RestApiResponse<Object>> getListByDomainId(
            @Valid @RequestParam String id,
            @Valid @CustomHeaderModel RestApiRequestHeader header) {
        return questionTypeService.getListByDomainId(id, header);
    }

    @GetMapping("/{questionTypeId}")
    public ResponseEntity<RestApiResponse<Object>> getQuestionTypeById(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String questionTypeId
    ) {
        return questionTypeService.getQuestionTypeById(questionTypeId, header);
    }
}

package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.EditQuestionTypeDTO;
import co.fm.ex.api.dto.InsertQuestionTypeDTO;
import co.fm.ex.api.service.QuestionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/manager/question/type")
@Validated
public class QuestionTypeManagerController {

    QuestionTypeService questionTypeService;
    @Autowired
    public QuestionTypeManagerController(QuestionTypeService questionTypeService) {
        this.questionTypeService = questionTypeService;
    }

    @PostMapping("/insert")
    public ResponseEntity<RestApiResponse<Object>> insert(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody InsertQuestionTypeDTO requestBody
          ) {
        return questionTypeService.insert(requestBody, header);
    }

    @PutMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> edit(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody EditQuestionTypeDTO requestBody) {
        return questionTypeService.edit(requestBody, header);
    }

    @DeleteMapping("/{questionTypeId}/delete")
    public ResponseEntity<RestApiResponse<Object>> delete(
            @Valid @RequestParam String questionTypeId,
            @Valid @CustomHeaderModel RestApiRequestHeader header) {
        return questionTypeService.delete(questionTypeId, header);
    }
}

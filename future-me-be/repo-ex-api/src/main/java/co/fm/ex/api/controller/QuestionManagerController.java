package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.InsertQuestionGoogleFormDTO;
import co.fm.ex.api.dto.SatQuestionDTO;
import co.fm.ex.api.dto.SatQuestionInsertDTO;
import co.fm.ex.api.service.SatQuestionManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/sat/manager/question")
@Validated
public class QuestionManagerController {
    SatQuestionManagerService satQuestionManagerService;
    @Autowired
    public QuestionManagerController(SatQuestionManagerService satQuestionManagerService) {
        this.satQuestionManagerService = satQuestionManagerService;
    }

    @GetMapping("{questionId}")
    public ResponseEntity<RestApiResponse<Object>> getQuestionById(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String questionId
    ){
        return satQuestionManagerService.getQuestionDetailsByQuestionId(questionId,header);
    }

    @PostMapping("/google/insert")
    public ResponseEntity<RestApiResponse<Object>> insertGoogleForm(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody List<InsertQuestionGoogleFormDTO> requestBody
    ){
        return satQuestionManagerService.insertGoogleForm(requestBody,header);
    }

    @PostMapping("/insert")
    public ResponseEntity<RestApiResponse<Object>> insert(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody List<SatQuestionInsertDTO> requestBody
    ){
        return satQuestionManagerService.insert(requestBody,header);
    }

    @PutMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> update(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody SatQuestionDTO requestBody
    ){
        return satQuestionManagerService.update(requestBody, header);
    }

    @PutMapping("/{questionId}/verify")
    public ResponseEntity<RestApiResponse<Object>> verify(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String questionId
    ){
        return satQuestionManagerService.verify(questionId,header);
    }

    @DeleteMapping("/{questionId}/delete")
    public ResponseEntity<RestApiResponse<Object>> delete(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String questionId
    ){
        return satQuestionManagerService.delete(questionId,header);
    }

    @GetMapping("/{questionId}/get-details")
    public ResponseEntity<RestApiResponse<Object>> getDetails(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String questionId
    ){
        return satQuestionManagerService.getQuestionDetailsByQuestionId(questionId,header);
    }

    @GetMapping("/get-all-with-filter-and-sort")
    public ResponseEntity<RestApiResponse<Object>> getAllWithFilterAndSort(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @RequestParam(value = "moduleId", required = false) String moduleId,
            @RequestParam(value = "domainId", required = false) String domainId,
            @RequestParam(value = "questionTypeId", required = false) String questionTypeId,
            @RequestParam(value = "level", required = false) String level,
            @RequestParam(value = "isVerify", required = false) String isVerify,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "orderType", required = false) String orderType,
            @RequestParam(value = "pageNumber", required = false, defaultValue = "1") int pageNumber,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize
    ) {
        String inputSortBy = (sortBy == null || sortBy.isEmpty()) ? "questionId" : sortBy;
        Sort.Direction direction = (orderType != null && orderType.equalsIgnoreCase("ASC")) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.by(direction, inputSortBy));

        return satQuestionManagerService.getAllWithFilterAndSort(header, pageable,moduleId, domainId, questionTypeId, level, isVerify);
    }

}

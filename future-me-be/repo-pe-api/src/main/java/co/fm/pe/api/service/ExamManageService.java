package co.fm.pe.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.pe.api.dto.CreateExamDTO;
import co.fm.pe.api.dto.UpdateExamDTO;
import org.springframework.http.ResponseEntity;

public interface ExamManageService {
    ResponseEntity<RestApiResponse<Object>> create(RestApiRequestHeader header, CreateExamDTO requestBody);
    ResponseEntity<RestApiResponse<Object>> update(RestApiRequestHeader header, UpdateExamDTO requestBody);
}

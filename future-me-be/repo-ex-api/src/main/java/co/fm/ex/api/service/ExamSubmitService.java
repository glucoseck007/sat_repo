package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.SatSubmitQuestionDTO;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ExamSubmitService {
    ResponseEntity<RestApiResponse<Object>> handleSubmit(RestApiRequestHeader header, String examId, List<SatSubmitQuestionDTO> requestBody);

}

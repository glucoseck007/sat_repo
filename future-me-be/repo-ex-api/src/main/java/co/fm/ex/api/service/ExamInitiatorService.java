package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.SatQuestionDTO;
import co.fm.ex.api.dto.SatSubmitQuestionDTO;
import co.fm.ex.common.entity.SatExam;
import co.fm.ex.common.entity.SatQuestion;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

public interface ExamInitiatorService {
    ResponseEntity<RestApiResponse<Object>> handleStartExam(RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> handleContinueExam(RestApiRequestHeader header, String examId);
    List<SatQuestion> generateQuestionsForExam(Map<String, Integer> mapDomainPercent, int totalQuestion, String level, SatExam satExam);
    List<SatQuestionDTO> convertToQuestionDTO(List<SatQuestion> lstSatQuestion);
}

package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import org.springframework.http.ResponseEntity;

public interface ReportService {

    ResponseEntity<RestApiResponse<Object>> getReportExam(RestApiRequestHeader header, String examId, String mode);
}

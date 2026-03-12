package co.fm.id.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.api.dto.TutorDTO;
import org.springframework.http.ResponseEntity;

public interface TutorService {
    ResponseEntity<RestApiResponse<Object>> updateTutor(RestApiRequestHeader header, TutorDTO requestBody);
}

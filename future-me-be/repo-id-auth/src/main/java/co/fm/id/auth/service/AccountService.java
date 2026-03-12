package co.fm.id.auth.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.auth.dto.*;
import org.springframework.http.ResponseEntity;

public interface AccountService {
    ResponseEntity<RestApiResponse<Object>> changePassword(RestApiRequestHeader header, PasswordChangeRequestDTO request);
    ResponseEntity<RestApiResponse<Object>> changePasswordFirstTime(RestApiRequestHeader header, FirstPasswordChangeRequestDTO request);
}

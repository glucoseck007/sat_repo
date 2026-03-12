package co.fm.id.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.api.dto.AccountDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface AccountService {
    ResponseEntity<RestApiResponse<Object>> getMyInfo(RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> getAll(RestApiRequestHeader header, Pageable pageable,
                                                   String role, String fullName, String phoneNumber,
                                                   String email, String accountStatus);
    ResponseEntity<RestApiResponse<Object>> getAccountDetailsByAccountId(RestApiRequestHeader header, String accountId);
    ResponseEntity<RestApiResponse<Object>> updateAccount(RestApiRequestHeader header, AccountDTO requestBody);
    ResponseEntity<RestApiResponse<Object>> getNumberOfAccounts(RestApiRequestHeader header);
}

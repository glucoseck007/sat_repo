package co.fm.ex.api.service;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.DomainInsertDTO;
import co.fm.ex.api.dto.DomainUpdateDTO;
import org.springframework.http.ResponseEntity;

import javax.validation.Valid;

public interface DomainService {
    ResponseEntity<RestApiResponse<Object>> getDomainById(RestApiRequestHeader header, String domainId);

    ResponseEntity<RestApiResponse<Object>> getAll(RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> getByModuleId(RestApiRequestHeader header, String moduleId);

    ResponseEntity<RestApiResponse<Object>> insertDomain(RestApiRequestHeader header, DomainInsertDTO requestBody);

    ResponseEntity<RestApiResponse<Object>> updateDomain(RestApiRequestHeader header, DomainUpdateDTO requestBody);

    ResponseEntity<RestApiResponse<Object>> deleteDomain(RestApiRequestHeader header,String domainId);
}

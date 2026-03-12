package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.ModuleInsertDTO;
import co.fm.ex.api.dto.ModuleUpdateDto;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ModuleService {
    ResponseEntity<RestApiResponse<Object>> createSatModule(ModuleInsertDTO satModule, RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> getSatModuleById(String moduleId, RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> updateSatModule(ModuleUpdateDto updatedModule, RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> deleteSatModule(String moduleId, RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> getAllSatModules(RestApiRequestHeader header);
}

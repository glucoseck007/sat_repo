package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.EditQuestionTypeDTO;
import co.fm.ex.api.dto.InsertQuestionTypeDTO;
import org.springframework.http.ResponseEntity;

public interface QuestionTypeService {
    ResponseEntity<RestApiResponse<Object>> insert(InsertQuestionTypeDTO item, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> edit(EditQuestionTypeDTO item, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> delete(String id, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> getListByDomainId(String id, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> getQuestionTypeById(String questionTypeId, RestApiRequestHeader header);
}

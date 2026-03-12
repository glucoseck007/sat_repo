package co.fm.ex.api.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.InsertQuestionGoogleFormDTO;
import co.fm.ex.api.dto.SatQuestionDTO;
import co.fm.ex.api.dto.SatQuestionInsertDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface SatQuestionManagerService {
    ResponseEntity<RestApiResponse<Object>> insertGoogleForm(List<InsertQuestionGoogleFormDTO> requestBody, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> insert(List<SatQuestionInsertDTO> requestBody, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> update(SatQuestionDTO requestBody, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> verify(String questionId, RestApiRequestHeader header);
    ResponseEntity<RestApiResponse<Object>> delete(String questionId, RestApiRequestHeader header);

    ResponseEntity<RestApiResponse<Object>> getAllWithFilterAndSort(RestApiRequestHeader header, Pageable pageable,
                                                                    String moduleId,
                                                                    String domainId,
                                                                    String questionTypeId,
                                                                    String level,
                                                                    String isVerify);

    ResponseEntity<RestApiResponse<Object>> getQuestionDetailsByQuestionId(String questionId, RestApiRequestHeader header);

//    @Query(value = """
//            SELECT
//                q.*
//            FROM
//                sat_question q
//                INNER JOIN sat_question_type qt ON q.question_type_id = qt.question_type_id
//                INNER JOIN sat_domain d ON qt.domain_id = d.domain_id
//                INNER JOIN sat_module m ON d.module_id = m.module_id
//            WHERE
//                q.deleted = 0
//                AND (:moduleId = '' OR :moduleId IS NULL OR m.module_id = :moduleId)
//                AND (:domainId = '' OR :domainId IS NULL OR d.domain_id = :domainId)
//                AND (:questionTypeId = '' OR :questionTypeId IS NULL OR qt.question_type_id = :questionTypeId)
//                AND (:level = '' OR :level IS NULL OR q.level = :level)
//                AND (:isVerify IS NULL OR q.is_verify = :isVerify)
//            ORDER BY
//                CASE :sortBy\s
//                    WHEN 'questionId' THEN q.question_id
//                    WHEN 'level' THEN q.level
//                    WHEN 'createdAt' THEN q.created_at
//                END
//            LIMIT :pageSize OFFSET :offset
//            """, nativeQuery = true)
//    List<SatQuestion> findQuestionsWithDetails(
//            @Param("moduleId") String moduleId,
//            @Param("domainId") String domainId,
//            @Param("questionTypeId") String questionTypeId,
//            @Param("level") String level,
//            @Param("isVerify") Boolean isVerify,
//            @Param("sortBy") String sortBy,
//            @Param("pageSize") int pageSize,
//            @Param("offset") int pageNumber
//    );
}
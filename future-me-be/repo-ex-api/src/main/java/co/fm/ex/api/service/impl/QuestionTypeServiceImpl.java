package co.fm.ex.api.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.ex.api.dto.EditQuestionTypeDTO;
import co.fm.ex.api.dto.InsertQuestionTypeDTO;
import co.fm.ex.api.dto.QuestionTypeGetDTO;
import co.fm.ex.api.service.QuestionTypeService;
import co.fm.ex.common.entity.SatDomain;
import co.fm.ex.common.entity.SatQuestionType;
import co.fm.ex.common.repository.SatDomainRepository;
import co.fm.ex.common.repository.SatQuestionTypeRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class QuestionTypeServiceImpl implements QuestionTypeService {
    SatDomainRepository satDomainRepository;
    SatQuestionTypeRepository satQuestionTypeRepository;

    @Override
    public ResponseEntity<RestApiResponse<Object>> insert(InsertQuestionTypeDTO item, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        try {

            SatDomain satDomain = satDomainRepository.findById(item.getDomainId())
                    .orElseThrow(() -> new NotFoundException("DomainID: '" + item.getDomainId() + "'"));
            satQuestionTypeRepository.findByQuestionTypeName(item.getQuestionTypeName()).ifPresent(
                    existing -> {
                        throw new DataIntegrityViolationException("Question type already exists");
                    }
            );

            SatQuestionType satQuestionType = SatQuestionType.builder()
                    .questionTypeName(item.getQuestionTypeName())
                    .domain(satDomain)
                    .build();

            // Save question type
            SatQuestionType savedType = satQuestionTypeRepository.save(satQuestionType);
        } catch (NotFoundException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E227.getCode())
                            .errorMessage(FmErrorCode.E227.messageFormatted(e.getMessage()))
                            .build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E204.getCode()) // Lỗi dữ liệu không hợp lệ
                            .errorMessage(FmErrorCode.E204.messageFormatted("Invalid question type data"))
                            .build());
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E220.getCode()) // Lỗi dữ liệu đã tồn tại
                            .errorMessage(FmErrorCode.E220.messageFormatted("Question type already exists"))
                            .build());
        } catch (org.springframework.dao.DataAccessException e) {
            e.printStackTrace();
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E280.getCode()) // Lỗi kết nối database
                            .errorMessage(FmErrorCode.E280.messageFormatted("Database connection error"))
                            .build());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E399.getCode()) // Lỗi chung
                            .errorMessage(FmErrorCode.E399.messageFormatted("Unexpected error: " + e.getMessage()))
                            .build());
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build());

    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> edit(EditQuestionTypeDTO item, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            SatQuestionType questionType = satQuestionTypeRepository.findById(item.getId())
                    .orElseThrow(() -> new NotFoundException("Question type Id" + item.getId() + "'"));

            SatDomain satDomain = satDomainRepository.findById(item.getDomainId())
                    .orElseThrow(() -> new NotFoundException("DomainID: '" + item.getDomainId() + "'"));

            satQuestionTypeRepository.findByQuestionTypeName(item.getName()).ifPresent(
                    existing -> {
                        throw new DataIntegrityViolationException("Question type already exists");
                    }
            );

            questionType.setQuestionTypeName(item.getName());
            questionType.setDomain(satDomain);
            // Save question type
            satQuestionTypeRepository.save(questionType);

        } catch (NotFoundException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E227.getCode())
                            .errorMessage(FmErrorCode.E227.messageFormatted(e.getMessage()))
                            .build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E204.getCode()) // Lỗi dữ liệu không hợp lệ
                            .errorMessage(FmErrorCode.E204.messageFormatted("Invalid question type data"))
                            .build());
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E220.getCode()) // Lỗi dữ liệu đã tồn tại
                            .errorMessage(FmErrorCode.E220.messageFormatted("Question already exists"))
                            .build());
        } catch (org.springframework.dao.DataAccessException e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E280.getCode()) // Lỗi kết nối database
                            .errorMessage(FmErrorCode.E280.messageFormatted("Database connection error"))
                            .build());
        } catch (Exception e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E399.getCode()) // Lỗi chung
                            .errorMessage(FmErrorCode.E399.messageFormatted("Unexpected error: " + e.getMessage()))
                            .build());
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build());

    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> delete(String id, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        try {
            SatQuestionType questionType = satQuestionTypeRepository.findById(id.trim())
                    .orElseThrow(() -> new NotFoundException("Question type Id" + id + "'"));

            log.info("Found questionType with id: : {}", id);
            questionType.setDeleted(true);
            satQuestionTypeRepository.save(questionType);
        } catch (NotFoundException e) {
            e.printStackTrace();
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E227.getCode())
                            .errorMessage(FmErrorCode.E227.messageFormatted(e.getMessage()))
                            .build());
        } catch (Exception e) {
            return ResponseEntity.ok().body(
                    RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E399.getCode()) // Lỗi chung
                            .errorMessage(FmErrorCode.E399.messageFormatted("Unexpected error: " + e.getMessage()))
                            .build());
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build());

    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getListByDomainId(String id, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            if (id.isEmpty()) {
                throw new IllegalArgumentException("DomainID required.");
            }

            List<SatQuestionType> satQuestionTypes = satQuestionTypeRepository.findActiveQuestionTypesByDomain(id);

            List<QuestionTypeGetDTO> questionTypeDTOs = satQuestionTypes.stream()
                    .map(t -> new QuestionTypeGetDTO(
                            t.getQuestionTypeId(),
                            t.getQuestionTypeName(),
                            t.isDeleted()
                    ))
                    .collect(Collectors.toList());

            var response = RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.OK)
                    .data(questionTypeDTOs)
                    .build();

            return ResponseEntity.ok().body(response);

        } catch (DataAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage(FmErrorCode.E280.getMessageTemplate())
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E500.getCode())
                            .errorMessage(FmErrorCode.E500.getMessageTemplate())
                            .build());
        }
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getQuestionTypeById(String questionTypeId, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        SatQuestionType satQuestionType = satQuestionTypeRepository.findByQuestionTypeIdAndDeletedIsFalse(questionTypeId).orElseThrow(
                () -> new NotFoundException("questionTypeId: " + questionTypeId)
        );

        QuestionTypeGetDTO questionTypeGetDTO = QuestionTypeGetDTO.builder()
                .questionTypeId(satQuestionType.getQuestionTypeId())
                .questionTypeName(satQuestionType.getQuestionTypeName())
                .isDeleted(satQuestionType.isDeleted())
                .build();

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .result(ApiResponseResult.OK)
                        .correlationId(correlationId)
                        .data(questionTypeGetDTO)
                        .build());
    }

}

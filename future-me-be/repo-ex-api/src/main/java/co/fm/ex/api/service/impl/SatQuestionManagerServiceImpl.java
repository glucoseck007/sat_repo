package co.fm.ex.api.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.BadRequestException;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.ex.api.dto.*;
import co.fm.ex.api.service.SatQuestionManagerService;
import co.fm.ex.common.entity.*;
import co.fm.ex.common.repository.*;
import co.fm.ex.common.specification.SatQuestionSpecification;
import co.fm.ex.common.util.SatQuestionAnswerType;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@Log4j2
public class SatQuestionManagerServiceImpl implements SatQuestionManagerService {
    SatQuestionTypeRepository satQuestionTypeRepository;
    SatQuestionRepository satQuestionRepository;
    SatDomainRepository satDomainRepository;
    SatModuleRepository satModuleRepository;
    SatAnswerRepository satAnswerRepository;

    @Autowired
    public SatQuestionManagerServiceImpl(SatQuestionTypeRepository satQuestionTypeRepository, SatQuestionRepository satQuestionRepository, SatDomainRepository satDomainRepository, SatModuleRepository satModuleRepository, SatAnswerRepository satAnswerRepository) {
        this.satQuestionTypeRepository = satQuestionTypeRepository;
        this.satQuestionRepository = satQuestionRepository;
        this.satDomainRepository = satDomainRepository;
        this.satModuleRepository = satModuleRepository;
        this.satAnswerRepository = satAnswerRepository;
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> insertGoogleForm(List<InsertQuestionGoogleFormDTO> requestBody,
                                                                    RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        for (InsertQuestionGoogleFormDTO item : requestBody) {
            try {
                String[] path = item.getDescription().split("\\|");
                if (path.length < 2) {
                    item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                            .status(false)
                            .description(FmErrorCode.E243.messageFormatted("questionType, level"))
                            .build());
                    continue;
                }
                String questionType = path[0].trim();
                String level = path[1].trim();

                co.fm.ex.common.entity.SatQuestionType satQuestionType = satQuestionTypeRepository.findByQuestionTypeName(questionType)
                        .orElseThrow(() -> new NotFoundException("questionType: '" + questionType + "'"));

                // Convert to SatQuestion
                SatQuestion satQuestion = SatQuestion.builder()
                        .type(Optional.ofNullable(item.getQuestionItem().getQuestion().getChoiceQuestion())
                                .map(choiceQuestion -> choiceQuestion.getType().toUpperCase())
                                .orElse(SatQuestionAnswerType.TEXT))
                        .level(level)
                        .questionType(satQuestionType)
                        .questionTitle(item.getTitle())
                        .questionImage(Optional.ofNullable(item.getQuestionItem().getImage())
                                .map(InsertQuestionGoogleFormDTO.Image::getContentUri)
                                .orElse(null))
                        .questionWhenRight(Optional.ofNullable(item.getQuestionItem().getQuestion().getGrading().getWhenRight())
                                .map(InsertQuestionGoogleFormDTO.Feedback::getText)
                                .orElse(null))
                        .questionWhenWrong(Optional.ofNullable(item.getQuestionItem().getQuestion().getGrading().getWhenWrong())
                                .map(InsertQuestionGoogleFormDTO.Feedback::getText)
                                .orElse(null))
                        .questionGeneralFeedback(Optional.ofNullable(item.getQuestionItem().getQuestion().getGrading().getGeneralFeedback())
                                .map(InsertQuestionGoogleFormDTO.Feedback::getText)
                                .orElse(null))
                        .build();


                // Get lst Option ( lstAnswer)
                List<InsertQuestionGoogleFormDTO.Option> lstOption = Optional.ofNullable(item.getQuestionItem().getQuestion().getChoiceQuestion())
                        .map(InsertQuestionGoogleFormDTO.ChoiceQuestion::getOptions)
                        .orElse(item.getQuestionItem().getQuestion().getGrading().getCorrectAnswers().getAnswers()
                                .stream().map(answer -> new InsertQuestionGoogleFormDTO.Option(answer.getValue(), null))
                                .collect(Collectors.toList())
                        );

                // Get lstCorrectAnswer and check number of correct answer
                List<InsertQuestionGoogleFormDTO.Answer> lstCorrectAnswer = item.getQuestionItem().getQuestion().getGrading().getCorrectAnswers().getAnswers();
                if (lstCorrectAnswer.size() > 1 && satQuestion.getType().equalsIgnoreCase(SatQuestionAnswerType.CHECKBOX)) {
                    throw new BadRequestException("Invalid number of correct answer, Type: " + satQuestion.getType());
                }

                // Convert lstOption to lstAnswer
                List<SatAnswer> lstSatAnswer = new ArrayList<>();
                for (InsertQuestionGoogleFormDTO.Option option : lstOption) {
                    SatAnswer satAnswer = SatAnswer.builder()
                            .value(option.getValue())
                            .image(Optional.ofNullable(option.getImage())
                                    .map(InsertQuestionGoogleFormDTO.Image::getContentUri)
                                    .orElse(null)
                            )
                            .build();
                    if (lstCorrectAnswer.stream().anyMatch(v -> Objects.equals(v.getValue(), option.getValue()))) {
                        satAnswer.setCorrectAnswer(true);
                    }
                    lstSatAnswer.add(satAnswer);
                }
                // Save
                handleInsertQuestion(satQuestion, lstSatAnswer);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder().status(true).build());
            } catch (NotFoundException e) {
                log.error(e);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                        .status(false)
                        .description(FmErrorCode.E227.messageFormatted(e.getMessage()))
                        .build());
            } catch (IllegalArgumentException e) {
                log.error(e);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                        .status(false)
                        .description(FmErrorCode.E204.messageFormatted("Invalid question data"))
                        .build());
            } catch (org.springframework.dao.DataIntegrityViolationException e) {
                log.error(e);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                        .status(false)
                        .description(FmErrorCode.E220.messageFormatted("Question already exists"))
                        .build());
            } catch (org.springframework.dao.DataAccessException e) {
                log.error(e);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                        .status(false)
                        .description(FmErrorCode.E280.messageFormatted("Database connection error"))
                        .build());
            } catch (Exception e) {
                log.error(e);
                item.setResponse(InsertQuestionGoogleFormDTO.Response.builder()
                        .status(false)
                        .description(FmErrorCode.E399.messageFormatted("Unexpected error: " + e.getMessage()))
                        .build());
            }
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .data(requestBody)
                        .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> insert(List<SatQuestionInsertDTO> requestBody, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        for(SatQuestionInsertDTO item : requestBody){
                co.fm.ex.common.entity.SatQuestionType satQuestionType = satQuestionTypeRepository.findByQuestionTypeName(item.getQuestionType())
                        .orElseThrow(() -> new NotFoundException("questionType: '" + item.getQuestionType() + "'"));

                // Convert to SatQuestion
                SatQuestion satQuestion = SatQuestion.builder()
                        .type(item.getType())
                        .level(item.getLevel())
                        .questionType(satQuestionType)
                        .questionTitle(item.getQuestionTitle())
                        .questionImage(item.getQuestionImage())
                        .questionWhenRight(item.getQuestionWhenRight())
                        .questionWhenWrong(item.getQuestionWhenWrong())
                        .questionGeneralFeedback(item.getQuestionGeneralFeedback())
                        .build();

                // Convert lstAnswer
                List<SatAnswer> lstSatAnswer = new ArrayList<>();
                for (SatAnswerInsertDTO satAnswerDTO : item.getAnswers()) {
                    SatAnswer satAnswer = SatAnswer.builder()
                            .value(satAnswerDTO.getValue())
                            .image(satAnswerDTO.getImage())
                            .isCorrectAnswer(satAnswerDTO.isCorrectAnswer())
                            .build();
                    lstSatAnswer.add(satAnswer);
                }

                //Save
                handleInsertQuestion(satQuestion, lstSatAnswer);
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .data(requestBody)
                        .build());
    }


    public void handleInsertQuestion(SatQuestion satQuestion, List<SatAnswer> lstAnswer) {
        SatQuestion satQuestionSaved = satQuestionRepository.save(satQuestion);
        for (SatAnswer answer : lstAnswer) {
            answer.setQuestion(satQuestionSaved);
            satAnswerRepository.save(answer);
        }
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> update(SatQuestionDTO requestBody, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        SatQuestion satQuestion = satQuestionRepository.findByQuestionId(requestBody.getQuestionId()).orElseThrow(
                () -> new NotFoundException("questionId: " + requestBody.getQuestionId())
        );
        co.fm.ex.common.entity.SatQuestionType satQuestionType = satQuestionTypeRepository.findByQuestionTypeName(requestBody.getQuestionType()).orElseThrow(
                () -> new NotFoundException("questionType: " + requestBody.getQuestionType())
        );
        satQuestion.setQuestionTitle(requestBody.getQuestionTitle());
        satQuestion.setQuestionImage(requestBody.getQuestionImage());
        satQuestion.setQuestionType(satQuestionType);
        satQuestion.setLevel(requestBody.getLevel());
        satQuestion.setType(requestBody.getType());
        satQuestion.setQuestionWhenRight(requestBody.getQuestionWhenRight());
        satQuestion.setQuestionWhenWrong(requestBody.getQuestionWhenWrong());
        satQuestion.setQuestionGeneralFeedback(requestBody.getQuestionGeneralFeedback());
        // Save Update: Question
        satQuestionRepository.save(satQuestion);
        int numberOfCorrectAnswer = 0;
        for (SatAnswerDTO answerDTO : requestBody.getAnswers()) {
            SatAnswer satAnswer = satAnswerRepository.findByAnswerIdAndQuestion(answerDTO.getAnswerId(), satQuestion).orElseThrow(
                    () -> new NotFoundException(String.format("answerId: %s with questionId: %s", answerDTO.getAnswerId(), requestBody.getQuestionId()))
            );
            satAnswer.setValue(answerDTO.getValue());
            satAnswer.setImage(answerDTO.getImage());
            satAnswer.setCorrectAnswer(answerDTO.isCorrectAnswer());

            if (answerDTO.isCorrectAnswer()) {
                numberOfCorrectAnswer++;
            }
            //Save Update: Answer
            satAnswerRepository.save(satAnswer);
        }

        //Check number of Answer
        if (numberOfCorrectAnswer > 1 && !requestBody.getType().equalsIgnoreCase(SatQuestionAnswerType.CHECKBOX)) {
            throw new BadRequestException("Invalid number of correct answer");
        }

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> verify(String questionId, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        SatQuestion question = satQuestionRepository.findByQuestionId(questionId).orElseThrow(
                () -> new NotFoundException("questionId: " + questionId)
        );

        question.setVerified(true);
        satQuestionRepository.save(question);

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build()
        );
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> delete(String questionId, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        SatQuestion question = satQuestionRepository.findByQuestionId(questionId).orElseThrow(
                () -> new NotFoundException("questionId: " + questionId)
        );

        question.setDeleted(true);
        satQuestionRepository.save(question);

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build()
        );
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getAllWithFilterAndSort(RestApiRequestHeader header, Pageable pageable,
                                                                           String moduleId,
                                                                           String domainId,
                                                                           String questionTypeId,
                                                                           String level,
                                                                           String isVerify) {

        String correlationId = header.getXOneTimeUuid();

        if(questionTypeId != null && !questionTypeId.isEmpty()) {
            satQuestionTypeRepository.findByQuestionTypeIdAndDeletedIsFalse(questionTypeId).orElseThrow(
                    () -> new NotFoundException("questionType not found or deleted: " + questionTypeId)
            );
        }

        if(domainId != null && !domainId.isEmpty()) {
            satDomainRepository.findByDomainIdAndDeletedIsFalse(domainId).orElseThrow(
                    () -> new NotFoundException("domain not found or deleted: " + domainId)
            );
        }
        if(moduleId != null && !moduleId.isEmpty()) {
            satModuleRepository.findByModuleIdAndDeletedIsFalse(moduleId).orElseThrow(
                    () -> new NotFoundException("module not found or deleted: " + moduleId)
            );
        }

        Specification<SatQuestion> filterQuestions = SatQuestionSpecification.filterQuestions(moduleId,
                                                                                    domainId,
                                                                                    questionTypeId,
                                                                                    level,
                                                                                    isVerify);


        Page<SatQuestion> satQuestions = satQuestionRepository.findAll(filterQuestions, pageable);

        ResultPaginationDTO result = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(satQuestions.getNumber() + 1);
        meta.setPageSize(satQuestions.getSize());
        meta.setTotalPages(satQuestions.getTotalPages());
        meta.setTotalItems(satQuestions.getTotalElements());

        result.setMeta(meta);
        result.setItems(satQuestions.stream().map(question -> {
            SatQuestionType satQuestionType = question.getQuestionType();
            SatDomain satDomain = satQuestionType.getDomain();
            SatModule satModule = satDomain.getModule();

            return SatQuestionManagerDTO.builder()
                    .questionId(question.getQuestionId())
                    .questionTitle(question.getQuestionTitle())
                    .questionType(satQuestionType.getQuestionTypeName())
                    .questionDomain(satDomain.getDomainName())
                    .questionModule(satModule.getModuleName())
                    .type(question.getType())
                    .level(question.getLevel())
                    .updatedAt(question.getUpdatedAt())
                    .createdAt(question.getCreatedAt())
                    .isVerify(question.isVerified())
                    .build();
        }).toList());

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(result)
                .result(ApiResponseResult.OK)
                .build());

    }
    @Override
    public ResponseEntity<RestApiResponse<Object>> getQuestionDetailsByQuestionId(String questionId, RestApiRequestHeader header) {

        String correlationId = header.getXOneTimeUuid();

        SatQuestion question = satQuestionRepository.findByQuestionIdAndDeletedIsFalse(questionId).orElseThrow(
                () -> new NotFoundException("Question not found or deleted, questionId: " + questionId)
        );

        SatQuestionType satQuestionType = question.getQuestionType();
        SatDomain satDomain = satQuestionType.getDomain();
        SatModule satModule = satDomain.getModule();

        List<SatAnswer> answers = satAnswerRepository.findByQuestionAndDeletedIsFalse(question);

        SatQuestionDetailsDTO satQuestionDTO = SatQuestionDetailsDTO.builder()
                .questionId(question.getQuestionId())
                .questionTitle(question.getQuestionTitle())
                .questionImage(question.getQuestionImage())
                .questionTypeId(satQuestionType.getQuestionTypeId())
                .questionType(satQuestionType.getQuestionTypeName())
                .questionDomainId(satDomain.getDomainId())
                .questionDomain(satDomain.getDomainName())
                .questionModuleId(satModule.getModuleId())
                .questionModule(satModule.getModuleName())
                .questionGeneralFeedback(question.getQuestionGeneralFeedback())
                .questionWhenRight(question.getQuestionWhenRight())
                .questionWhenWrong(question.getQuestionWhenWrong())
                .type(question.getType())
                .level(question.getLevel())
                .isVerify(question.isVerified())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .answers(answers.stream().map(
                        ans -> SatAnswerDTO.builder()
                                .answerId(ans.getAnswerId())
                                .value(ans.getValue())
                                .image(ans.getImage())
                                .isCorrectAnswer(ans.isCorrectAnswer())
                                .build()
                        ).toList())
                .build();

        return ResponseEntity.ok().body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .data(satQuestionDTO)
                        .result(ApiResponseResult.OK)
                        .build()
        );
    }
}
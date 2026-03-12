package co.fm.ex.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.BadRequestException;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.ex.api.dto.ExamResponseDTO;
import co.fm.ex.api.dto.SatQuestionDTO;
import co.fm.ex.api.dto.SatSubmitQuestionDTO;
import co.fm.ex.api.service.ExamInitiatorService;
import co.fm.ex.api.service.ExamSubmitService;
import co.fm.ex.common.entity.*;
import co.fm.ex.common.repository.*;
import co.fm.ex.common.util.SatExamProgress;
import co.fm.ex.common.util.SatExamProperty;
import co.fm.ex.common.util.SatQuestionAnswerType;
import co.fm.ex.common.util.SatQuestionLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamSubmitServiceImpl implements ExamSubmitService {
    private final SatExamRepository satExamRepository;
    private final SatQuestionRepository satQuestionRepository;
    private final SatReportExamRepository satReportExamRepository;
    private final SatAnswerRepository satAnswerRepository;
    private final SatReportQuestionRepository satReportQuestionRepository;
    private final SatReportAnswerRepository satReportAnswerRepository;
    private final AccountRepository accountRepository;
    private final ExamInitiatorService examInitiatorService;

    @Autowired
    public ExamSubmitServiceImpl(SatExamRepository satExamRepository, SatQuestionRepository satQuestionRepository, SatReportExamRepository satReportExamRepository, SatAnswerRepository satAnswerRepository, SatReportQuestionRepository satReportQuestionRepository, SatReportAnswerRepository satReportAnswerRepository, AccountRepository accountRepository, ExamInitiatorService examInitiatorService) {
        this.satExamRepository = satExamRepository;
        this.satQuestionRepository = satQuestionRepository;
        this.satReportExamRepository = satReportExamRepository;
        this.satAnswerRepository = satAnswerRepository;
        this.satReportQuestionRepository = satReportQuestionRepository;
        this.satReportAnswerRepository = satReportAnswerRepository;
        this.accountRepository = accountRepository;
        this.examInitiatorService = examInitiatorService;
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> handleSubmit(RestApiRequestHeader header, String examId, List<SatSubmitQuestionDTO> requestBody) {
        String correlationId = header.getXOneTimeUuid();
        //Get User
        String username = SecurityUtil.getCurrentUsername();
        Account account = accountRepository.findByUsernameAndDeletedIsFalse(username).orElseThrow(
                () -> new NotFoundException("username: " + username)
        );
        //Get Exam
        SatExam satExam = satExamRepository.findByExamIdAndDeletedIsFalse(examId).orElseThrow(
                () -> new NotFoundException("examId: " + examId)
        );
        //Get Process
        List<SatReportExam> lstSatReportExam = satReportExamRepository.findByExamAndAccountAndDeletedIsFalseOrderByReportExamIdDesc(satExam, account);
        if (lstSatReportExam.isEmpty()) {
            throw new NotFoundException("no report exam found");
        }
        SatReportExam satReportExam = lstSatReportExam.get(0);
        String progress = satReportExam.getProgress();

        //Get Question
        int offset = 0;
        int get = 0;
        switch (progress) {
            case SatExamProgress.Phase_1:
                satReportExam.setProgress(SatExamProgress.Phase_2);
                get = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_2:
                satReportExam.setProgress(SatExamProgress.Phase_3);
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                get = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_3:
                satReportExam.setProgress(SatExamProgress.Phase_4);
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION * 2;
                get = SatExamProperty.Math.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_4:
                satReportExam.setProgress(SatExamProgress.End);
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION * 2 + SatExamProperty.Math.NUMBER_QUESTION;
                get = SatExamProperty.Math.NUMBER_QUESTION;
                break;
        }
        List<SatQuestion> lstSysSatQuestion = satQuestionRepository.findByExamIdAndDeletedIsFalse(examId, offset, get);
        List<SatAnswer> lstSysSatAnswer = satAnswerRepository.findByQuestionInAndDeletedIsFalse(lstSysSatQuestion);
        Map<String, List<SatAnswer>> mapSysAnswerByQuestions = lstSysSatAnswer.stream()
                .collect(Collectors.groupingBy(a -> a.getQuestion().getQuestionId()));
        if (lstSysSatQuestion.size() != requestBody.size()) {
            throw new BadRequestException("Inappropriate number of questions");
        }
        //Compare answer with question in db
        List<SatReportQuestion> lstSatReportQuestion = new ArrayList<>();
        List<SatReportAnswer> lstSatReportAnswer = new ArrayList<>();
        for (SatQuestion sysSatQuestion : lstSysSatQuestion) {
            //Create report
            SatReportQuestion satReportQuestion = SatReportQuestion.builder()
                    .reportExam(satReportExam)
                    .question(sysSatQuestion)
                    .progress(progress)
                    .build();
            // Get user's answerDTO
            SatSubmitQuestionDTO userAnswerDTO = requestBody.stream()
                    .filter(dto -> dto.getQuestionId().equals(sysSatQuestion.getQuestionId()))
                    .findFirst()
                    .orElseThrow(
                            () -> new BadRequestException("Inappropriate number of questions: " + sysSatQuestion.getQuestionId())
                    );
            //If not check box -> user must have only one answer
            if (!sysSatQuestion.getType().equalsIgnoreCase(SatQuestionAnswerType.CHECKBOX)) {
                // Case not check box
                if (userAnswerDTO.getLstAnswerValue().size() != 1) {
                    throw new BadRequestException("Inappropriate value of answer:");
                }

                String userAnswer = userAnswerDTO.getLstAnswerValue().get(0).trim();
                //Get system answer base on user's answer and questionId
                SatAnswer sysAnswer = null;
                try {
                    sysAnswer = mapSysAnswerByQuestions.get(sysSatQuestion.getQuestionId())
                            .stream()
                            .filter(item -> item.getValue().equalsIgnoreCase(userAnswer))
                            .filter(SatAnswer::isCorrectAnswer)
                            .toList()
                            .get(0);
                } catch (Exception e) {
                    System.out.println(sysSatQuestion.getQuestionId());
                }


                // Check answer
                satReportQuestion.setIsCorrect(sysAnswer != null);
                lstSatReportAnswer.add(SatReportAnswer.builder()
                        .value(userAnswer)
                        .satReportQuestion(satReportQuestion)
                        .build());
            } else {
                // Case check box
                if (userAnswerDTO.getLstAnswerValue().isEmpty()) {
                    throw new BadRequestException("Inappropriate value of answer:");
                }
                List<String> lstUserAnswer = userAnswerDTO.getLstAnswerValue();
                List<String> lstSysCorrectAnswerValue = mapSysAnswerByQuestions.get(sysSatQuestion.getQuestionId())
                        .stream()
                        .filter(SatAnswer::isCorrectAnswer)
                        .map(SatAnswer::getValue)
                        .toList();
                satReportQuestion.setIsCorrect(lstUserAnswer.equals(lstSysCorrectAnswerValue));

                lstSatReportAnswer.addAll(lstUserAnswer.stream()
                        .map(item -> SatReportAnswer.builder()
                                .value(item)
                                .satReportQuestion(satReportQuestion)
                                .build())
                        .toList());
            }
            lstSatReportQuestion.add(satReportQuestion);
        }

        satReportExamRepository.save(satReportExam);
        satReportQuestionRepository.saveAll(lstSatReportQuestion);
        satReportAnswerRepository.saveAll(lstSatReportAnswer);

        //=======PATH 2: Generate new question for exam=======

        int numberOfCorrectQuestions = lstSatReportQuestion.stream().filter(SatReportQuestion::getIsCorrect).toList().size();
        String level = numberOfCorrectQuestions > 12 ? SatQuestionLevel.HARD : SatQuestionLevel.EASY;
        List<SatQuestion> lstSatQuestion = null;
        switch (satReportExam.getProgress()) {
            case SatExamProgress.Phase_1, SatExamProgress.Phase_2 -> {
                lstSatQuestion = examInitiatorService.generateQuestionsForExam(SatExamProperty.ReadAndWriting.DOMAIN_PERCENT, SatExamProperty.ReadAndWriting.NUMBER_QUESTION, level, satExam);
            }
            case SatExamProgress.Phase_3, SatExamProgress.Phase_4-> {
                lstSatQuestion = examInitiatorService.generateQuestionsForExam(SatExamProperty.Math.DOMAIN_PERCENT, SatExamProperty.Math.NUMBER_QUESTION, level, satExam);
            }
        }

        //Get answers for question
        List<SatQuestionDTO> lstSatQuestionData = null;
        if(lstSatQuestion != null){
            lstSatQuestionData = examInitiatorService.convertToQuestionDTO(lstSatQuestion);
        }
        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(ExamResponseDTO.builder()
                        .examId(satExam.getExamId())
                        .progress(satReportExam.getProgress())
                        .questions(lstSatQuestionData)
                        .build())
                .build());
    }

}

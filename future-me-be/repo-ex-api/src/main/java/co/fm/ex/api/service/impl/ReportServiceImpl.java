package co.fm.ex.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.ex.api.dto.*;
import co.fm.ex.api.service.ReportService;
import co.fm.ex.common.entity.*;
import co.fm.ex.common.noSqlEntity.matrixSatScore.MathScore;
import co.fm.ex.common.noSqlEntity.matrixSatScore.ReadingAndWritingScore;
import co.fm.ex.common.repository.*;
import co.fm.ex.common.util.SatExamProgress;
import co.fm.ex.common.util.SatModuleName;
import co.fm.ex.common.util.SatReportMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {
    private final SatReportQuestionRepository satReportQuestionRepository;
    private final SatReportAnswerRepository satReportAnswerRepository;
    private final SatExamRepository satExamRepository;
    private final SatQuestionRepository satQuestionRepository;
    private final SatQuestionTypeRepository satQuestionTypeRepository;
    private final SatExamQuestionRepository satExamQuestionRepository;
    private final SatAnswerRepository satAnswerRepository;
    private final AccountRepository accountRepository;
    private final SatReportExamRepository satReportExamRepository;
    private final SatMathScoreRepository satMathScoreRepository;
    private final SatReadingAndWritingScoreRepository satReadingAndWritingScoreRepository;

    @Autowired
    public ReportServiceImpl(SatReportQuestionRepository satReportQuestionRepository, SatReportAnswerRepository satReportAnswerRepository, SatExamRepository satExamRepository, SatQuestionRepository satQuestionRepository, SatQuestionTypeRepository satQuestionTypeRepository, SatExamQuestionRepository satExamQuestionRepository, SatAnswerRepository satAnswerRepository, AccountRepository accountRepository, SatReportExamRepository satReportExamRepository, SatMathScoreRepository mathScoreRepository, SatReadingAndWritingScoreRepository satReadingAndWritingScoreRepository) {
        this.satReportQuestionRepository = satReportQuestionRepository;
        this.satReportAnswerRepository = satReportAnswerRepository;
        this.satExamRepository = satExamRepository;
        this.satQuestionRepository = satQuestionRepository;
        this.satQuestionTypeRepository = satQuestionTypeRepository;
        this.satExamQuestionRepository = satExamQuestionRepository;
        this.satAnswerRepository = satAnswerRepository;
        this.accountRepository = accountRepository;
        this.satReportExamRepository = satReportExamRepository;
        this.satMathScoreRepository = mathScoreRepository;
        this.satReadingAndWritingScoreRepository = satReadingAndWritingScoreRepository;
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getReportExam(RestApiRequestHeader header, String examId, String mode) {
        String correlationId = header.getXOneTimeUuid();
        SatExam satExam = satExamRepository.findByExamIdAndDeletedIsFalse(examId).orElseThrow(
                () -> new NotFoundException("examId: " + examId)
        );

        String username = SecurityUtil.getCurrentUsername();

        Account account = accountRepository.findByUsernameAndDeletedIsFalse(username).orElseThrow(
                () -> new NotFoundException("Can't find user to take test, username: " + username)
        );

        SatReportExam satReportExam = satReportExamRepository.findByAccountAndExamAndDeletedIsFalse(account, satExam);
        if (satReportExam == null) {
            throw new NotFoundException("Can't find report exam with examId: " + examId);
        }

        List<SatReportQuestion> satReportQuestions = satReportQuestionRepository.findByReportExamAndDeletedIsFalse(satReportExam);
        if (satReportQuestions == null) {
            throw new NotFoundException("satReportQuestions not found, examId: " + examId);
        }


        List<ReportModuleDTO> reportModuleDTOS = new ArrayList<>();

        if(SatReportMode.TEST.equals(mode)) {
            List<ReportQuestionDTO> reportQuestionDTOS = convertToReportQuestionDTOForTest(satReportQuestions);
            if (reportQuestionDTOS == null) {
                throw new NotFoundException("reportQuestionDTOS not found, examId: " + examId);
            }

             reportModuleDTOS = mapReportQuestionDTOSToReportModuleDTOForTest(reportQuestionDTOS);

            if (reportModuleDTOS == null) {
                throw new NotFoundException("reportModuleDTOS not found, examId: " + examId);
            }

        } else if(SatReportMode.PRACTICE.equals(mode))  {

            List<ReportQuestionDTO> reportQuestionDTOS = convertToReportQuestionDTOForPractice(satReportQuestions);
            if (reportQuestionDTOS == null) {
                throw new NotFoundException("reportQuestionDTOS not found, examId: " + examId);
            }

            reportModuleDTOS = mapReportQuestionDTOSToReportModuleDTOForPractice(reportQuestionDTOS);
            if (reportModuleDTOS == null) {
                throw new NotFoundException("reportModuleDTOS not found, examId: " + examId);
            }
        } else {
            throw new NotFoundException("Report mode is missing");
        }

        int finalScore = 0;

        for (ReportModuleDTO reportModuleDTO : reportModuleDTOS) {
            finalScore += reportModuleDTO.getFinalScore();
        }

        ReportExamDTO reportExamDTO = ReportExamDTO.builder()
                .reportId(satReportExam.getReportExamId())
                .examId(satReportExam.getExam().getExamId())
                .examTitle(satReportExam.getExam().getTitle())
                .accountId(satReportExam.getAccount().getAccountId())
                .startTime(satReportExam.getStartTime())
                .endTime(satReportExam.getEndTime())
                .progress(satReportExam.getProgress())
                .finalScore(finalScore)
                .modules(reportModuleDTOS)
                .build();

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(reportExamDTO)
                .build());
    }


    private List<ReportQuestionDTO> convertToReportQuestionDTOForPractice(List<SatReportQuestion> satReportQuestions) {

        List<SatQuestion> satQuestions = new ArrayList<>();

        for (SatReportQuestion satReportQuestion : satReportQuestions) {
            satQuestions.add(satReportQuestion.getQuestion());
        }


        List<SatAnswer> answers = satAnswerRepository.findByQuestionInAndDeletedIsFalse(satQuestions);
        Map<String, List<SatAnswer>> mapAnswerByQuestions = answers.stream()
                .collect(Collectors.groupingBy(a -> a.getQuestion().getQuestionId()));

        return satReportQuestions.stream().map(
                rq -> {
                    SatQuestion ques = rq.getQuestion();
                    SatQuestionType satQuestionType = ques.getQuestionType();
                    SatDomain satDomain = satQuestionType.getDomain();
                    SatModule satModule = satDomain.getModule();

                    List<ReportAnswerDTO> chosenAnswers = rq.getSatReportAnswers().stream()
                            .map(reportAnswer -> ReportAnswerDTO.builder()
                                    .reportAnswerId(reportAnswer.getReportAnswerId())
                                    .value(reportAnswer.getValue())
                                    .build()
                            ).toList();

//                    boolean isCorrect = mapAnswerByQuestions.get(ques.getQuestionId()).stream()
//                            .anyMatch(ans -> ans.isCorrectAnswer() && ans.getValue().equals(chosenAnswerValue));

                    return ReportQuestionDTO.builder()
                            .questionId(ques.getQuestionId())
                            .level(ques.getLevel())
                            .type(ques.getType())
                            .questionTitle(ques.getQuestionTitle())
                            .questionImage(ques.getQuestionImage())
                            .questionType(ques.getQuestionType().getQuestionTypeName())
                            .questionModule(satModule.getModuleName())
                            .questionGeneralFeedback(ques.getQuestionGeneralFeedback())
                            .questionWhenRight(ques.getQuestionWhenRight())
                            .questionWhenWrong(ques.getQuestionWhenWrong())
                            .answers(mapAnswerByQuestions.get(ques.getQuestionId()).stream().map(
                                            ans -> SatAnswerDTO.builder()
                                                    .answerId(ans.getAnswerId())
                                                    .value(ans.getValue())
                                                    .image(ans.getImage())
                                                    .isCorrectAnswer(ans.isCorrectAnswer())
                                                    .build()
                                    ).toList()
                            )
                            .process(rq.getProgress())
                            .isCorrect(rq.getIsCorrect())
                            .chosenAnswers(chosenAnswers)
                            .build();
                }
        ).toList();
    }

    private List<ReportQuestionDTO> convertToReportQuestionDTOForTest(List<SatReportQuestion> satReportQuestions) {

        return satReportQuestions.stream().map(
                rq -> {
                    SatQuestion ques = rq.getQuestion();
                    SatQuestionType satQuestionType = ques.getQuestionType();
                    SatDomain satDomain = satQuestionType.getDomain();
                    SatModule satModule = satDomain.getModule();

                    return ReportQuestionDTO.builder()
                            .questionId(ques.getQuestionId())
                            .questionModule(satModule.getModuleName())
                            .process(rq.getProgress())
                            .isCorrect(rq.getIsCorrect())
                            .build();
                }
        ).toList();
    }

    private List<ReportModuleDTO> mapReportQuestionDTOSToReportModuleDTOForPractice(List<ReportQuestionDTO> allQuestions) {

        Map<String, List<ReportQuestionDTO>> questionsByModule = allQuestions.stream()
                .collect(Collectors.groupingBy(q -> Optional.ofNullable(q.getQuestionModule()).orElse("UNKNOWN_MODULE")));

        List<ReportModuleDTO> moduleDTOList = questionsByModule.entrySet().stream().map(moduleEntry -> {

            Map<String, List<ReportQuestionDTO>> questionsByProcess = moduleEntry.getValue().stream()
                    .collect(Collectors.groupingBy(q -> Optional.ofNullable(q.getProcess()).orElse("UNKNOWN_PROCESS")));

            List<ReportQuestionsByProcessDTO> processDTOList = questionsByProcess.entrySet().stream().map(processEntry -> {

                List<ReportQuestionDTO> questionsInProcess = processEntry.getValue();

                int numberCorrectAnswer = (int) questionsInProcess.stream().filter(ReportQuestionDTO::isCorrect).count();
                int numberIncorrectAnswer = questionsInProcess.size() - numberCorrectAnswer;

                return ReportQuestionsByProcessDTO.builder()
                        .process(processEntry.getKey()) // Chỉ lấy process thực tế có dữ liệu
                        .numberCorrectAnswer(numberCorrectAnswer)
                        .numberIncorrectAnswer(numberIncorrectAnswer)
                        .questions(questionsInProcess)
                        .build();

            }).collect(Collectors.toList());

            Integer finalScore = 0;
            if (moduleEntry.getKey().equalsIgnoreCase(SatModuleName.MATH)) {
                // Tính điểm cho module Math
                MathScore mathScore = satMathScoreRepository.findByM1AndM2(
                        getNumberCorrectAnswersForPhase(questionsByProcess, SatExamProgress.Phase_3),
                        getNumberCorrectAnswersForPhase(questionsByProcess, SatExamProgress.Phase_4)
                );

                if (mathScore == null) {
                    throw new NotFoundException("mathScore not found");
                }

                finalScore = mathScore.getScore();

            } else if (moduleEntry.getKey().equalsIgnoreCase(SatModuleName.READING_AND_WRITING)) {
                ReadingAndWritingScore readingAndWritingScore = satReadingAndWritingScoreRepository.findByM1AndM2(
                        getNumberCorrectAnswersForPhase(questionsByProcess, SatExamProgress.Phase_1),
                        getNumberCorrectAnswersForPhase(questionsByProcess, SatExamProgress.Phase_2)
                );

                if (readingAndWritingScore == null) {
                    throw new NotFoundException("readingAndWritingScore not found");
                }

                finalScore = readingAndWritingScore.getScore();
            }

            return ReportModuleDTO.builder()
                    .moduleName(moduleEntry.getKey())
                    .finalScore(finalScore)
                    .processes(processDTOList)
                    .build();

        }).collect(Collectors.toList());

        return moduleDTOList;
    }

    private List<ReportModuleDTO> mapReportQuestionDTOSToReportModuleDTOForTest(List<ReportQuestionDTO> allQuestions) {
        Map<String, List<ReportQuestionDTO>> questionsByModule = allQuestions.stream()
                .collect(Collectors.groupingBy(q -> Optional.ofNullable(q.getQuestionModule()).orElse("UNKNOWN_MODULE")));

        List<ReportModuleDTO> moduleDTOList = new ArrayList<>();
        for (Map.Entry<String, List<ReportQuestionDTO>> entry : questionsByModule.entrySet()) {
            String moduleName = entry.getKey();
            List<ReportQuestionDTO> questions = entry.getValue();
            Map<String, Integer> phaseCounts = countCorrectAnswersByPhase(questions);

            int finalScore = 0;
            if (moduleName.equalsIgnoreCase(SatModuleName.MATH)) {
                int phase3 = phaseCounts.getOrDefault(SatExamProgress.Phase_3, 0);
                int phase4 = phaseCounts.getOrDefault(SatExamProgress.Phase_4, 0);
                MathScore mathScore = satMathScoreRepository.findByM1AndM2(phase3, phase4);
                if (mathScore == null) {
                    throw new NotFoundException("mathScore not found");
                }
                finalScore = mathScore.getScore();
            } else if (moduleName.equalsIgnoreCase(SatModuleName.READING_AND_WRITING)) {
                int phase1 = phaseCounts.getOrDefault(SatExamProgress.Phase_1, 0);
                int phase2 = phaseCounts.getOrDefault(SatExamProgress.Phase_2, 0);
                ReadingAndWritingScore readingAndWritingScore = satReadingAndWritingScoreRepository.findByM1AndM2(phase1, phase2);
                if (readingAndWritingScore == null) {
                    throw new NotFoundException("readingAndWritingScore not found");
                }
                finalScore = readingAndWritingScore.getScore();
            }

            moduleDTOList.add(ReportModuleDTO.builder()
                    .moduleName(moduleName)
                    .finalScore(finalScore)
                    .build());
        }
        return moduleDTOList;
    }

    private int getNumberCorrectAnswersForPhase(Map<String, List<ReportQuestionDTO>> questionsByProcess, String phase) {
        List<ReportQuestionDTO> questionsInPhase = questionsByProcess.getOrDefault(phase, new ArrayList<>());
        return questionsInPhase.isEmpty() ? 0 : (int) questionsInPhase.stream()
                .filter(ReportQuestionDTO::isCorrect)
                .count();
    }

    //for test
    private Map<String, Integer> countCorrectAnswersByPhase(List<ReportQuestionDTO> questions) {
        Map<String, Integer> phaseCorrectCounts = new HashMap<>();
        for (ReportQuestionDTO q : questions) {
            if (q.isCorrect() && q.getProcess() != null) {
                phaseCorrectCounts.merge(q.getProcess(), 1, Integer::sum);
            }
        }
        return phaseCorrectCounts;
    }


}

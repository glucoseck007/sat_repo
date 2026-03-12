package co.fm.ex.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.ex.api.dto.ExamResponseDTO;
import co.fm.ex.api.dto.SatAnswerDTO;
import co.fm.ex.api.dto.SatQuestionDTO;
import co.fm.ex.api.service.ExamInitiatorService;
import co.fm.ex.common.entity.*;
import co.fm.ex.common.repository.*;
import co.fm.ex.common.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExamInitiatorServiceImpl implements ExamInitiatorService {
    private final SatExamRepository satExamRepository;
    private final SatQuestionRepository satQuestionRepository;
    private final SatQuestionTypeRepository satQuestionTypeRepository;
    private final SatExamQuestionRepository satExamQuestionRepository;
    private final SatAnswerRepository satAnswerRepository;
    private final AccountRepository accountRepository;
    private final SatReportExamRepository satReportExamRepository;

    @Autowired
    public ExamInitiatorServiceImpl(SatExamRepository satExamRepository, SatQuestionRepository satQuestionRepository, SatQuestionTypeRepository satQuestionTypeRepository, SatExamQuestionRepository satExamQuestionRepository, SatAnswerRepository satAnswerRepository, AccountRepository accountRepository, SatReportExamRepository satReportExamRepository) {
        this.satExamRepository = satExamRepository;
        this.satQuestionRepository = satQuestionRepository;
        this.satQuestionTypeRepository = satQuestionTypeRepository;
        this.satExamQuestionRepository = satExamQuestionRepository;
        this.satAnswerRepository = satAnswerRepository;
        this.accountRepository = accountRepository;
        this.satReportExamRepository = satReportExamRepository;
    }


    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> handleStartExam(RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        //Create Exam
        SatExam satExam = SatExam.builder()
                .title(null)
                .tag(SatExamTag.SAT_EXAM)
                .description(null)
                .build();

        satExam = satExamRepository.save(satExam);
        //Get Question
        List<SatQuestion> lstSatQuestion = generateQuestionsForExam(SatExamProperty.ReadAndWriting.DOMAIN_PERCENT, SatExamProperty.ReadAndWriting.NUMBER_QUESTION, SatQuestionLevel.EASY, satExam);
        //Create report ( Save )
        String username = SecurityUtil.getCurrentUsername();

        Account account = accountRepository.findByUsernameAndDeletedIsFalse(username).orElseThrow(
                () -> new NotFoundException("Can't find user to take test, username: " + username)
        );

        SatReportExam satReportExam = SatReportExam.builder()
                .exam(satExam)
                .account(account)
                .startTime(LocalDateTime.now())
                .endTime(null)
                .progress(SatExamProgress.Phase_1)
                .build();

        satReportExamRepository.save(satReportExam);
        //Get answers for question
        List<SatQuestionDTO> lstSatQuestionData = convertToQuestionDTO(lstSatQuestion);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(ExamResponseDTO.builder()
                        .examId(satExam.getExamId())
                        .progress(SatExamProgress.Phase_1)
                        .questions(lstSatQuestionData)
                        .build())
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> handleContinueExam(RestApiRequestHeader header, String examId) {
        String correlationId = header.getXOneTimeUuid();
        SatExam satExam = satExamRepository.findByExamIdAndDeletedIsFalse(examId).orElseThrow(
                () -> new NotFoundException("examId: " + examId)
        );

        String username = SecurityUtil.getCurrentUsername();

        Account account = accountRepository.findByUsernameAndDeletedIsFalse(username).orElseThrow(
                () -> new NotFoundException("Can't find user to take test, username: " + username)
        );
        //Get Current Exam Process
        List<SatReportExam> satReportExams = satReportExamRepository.findByExamAndAccountAndDeletedIsFalseOrderByReportExamIdDesc(satExam, account);
        if (satReportExams.isEmpty()) {
            throw new NotFoundException("User's exam not found, examId: " + examId);
        }
        String progress = satReportExams.get(0).getProgress();

        //Get List Question
        int offset = 0;
        int get = 0;
        switch (progress) {
            case SatExamProgress.Phase_1:
                get = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_2:
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                get = SatExamProperty.ReadAndWriting.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_3:
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION * 2;
                get = SatExamProperty.Math.NUMBER_QUESTION;
                break;
            case SatExamProgress.Phase_4:
                offset = SatExamProperty.ReadAndWriting.NUMBER_QUESTION * 2 + SatExamProperty.Math.NUMBER_QUESTION;
                get = SatExamProperty.Math.NUMBER_QUESTION;
                break;
            default: //Case process = END
                return ResponseEntity.ok().body(RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .data(ExamResponseDTO.builder()
                                .examId(satExam.getExamId())
                                .progress(progress)
                                .questions(null)
                                .build())
                        .build());
        }
        List<SatQuestion> lstSatQuestion = satQuestionRepository.findByExamIdAndDeletedIsFalse(examId, offset, get);

        //Get answers for question
        List<SatQuestionDTO> lstSatQuestionData = convertToQuestionDTO(lstSatQuestion);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(ExamResponseDTO.builder()
                        .examId(satExam.getExamId())
                        .progress(progress)
                        .questions(lstSatQuestionData)
                        .build())
                .build());
    }

    @Override
    public List<SatQuestion> generateQuestionsForExam(Map<String, Integer> mapDomainPercent, int totalQuestion, String level, SatExam satExam) {
        List<SatQuestion> finalQuestions = new ArrayList<>();
        Map<String, Integer> domainAllocatedMap = new HashMap<>();

        // Bước 1: Tính số câu hỏi cho từng domain theo phần trăm (làm tròn xuống)
        int allocatedSum = 0;
        for (Map.Entry<String, Integer> entry : mapDomainPercent.entrySet()) {
            int allocated = (entry.getValue() * totalQuestion) / 100;
            domainAllocatedMap.put(entry.getKey(), allocated);
            allocatedSum += allocated;
        }

        // Nếu tổng ban đầu chưa đủ, bù thêm vào domain có số câu hỏi ít nhất
        int remaining = totalQuestion - allocatedSum;
        while (remaining > 0) {
            String domainMin = null;
            int minAllocated = Integer.MAX_VALUE;
            for (String domain : domainAllocatedMap.keySet()) {
                int count = domainAllocatedMap.get(domain);
                if (count < minAllocated) {
                    minAllocated = count;
                    domainMin = domain;
                }
            }
            domainAllocatedMap.put(domainMin, domainAllocatedMap.get(domainMin) + 1);
            remaining--;
        }
        // Bước 2: Với mỗi domain, đảm bảo có đủ câu hỏi theo số lượng được phân bổ và đủ đa dạng về questionType.
        for (Map.Entry<String, Integer> entry : domainAllocatedMap.entrySet()) {
            String domainName = entry.getKey();
            int allocated = entry.getValue();
            List<SatQuestion> domainSelected = new ArrayList<>();

            // Lấy danh sách questionType của domain đó
            List<SatQuestionType> questionTypes = satQuestionTypeRepository.findByDomainNameAndDeletedIsFalse(domainName);

            // Với mỗi questionType, lấy 1 câu hỏi (nếu có) để đảm bảo đa dạng
            for (SatQuestionType qt : questionTypes) {
                List<SatQuestion> questionsForType = satQuestionRepository
                        .findByQuestionTypeNameAndLevelAndQuestionNotInAndDeletedIsFalseAndVerifiedIsTrue(qt.getQuestionTypeName(), level, "MEDIUM",1,satExam.getExamId());
                if (!questionsForType.isEmpty()) {
                    domainSelected.add(questionsForType.get(0));
                }
            }

            // Tính số câu hỏi đã chọn cho domain và bổ sung nếu chưa đủ số đã phân bổ
            int selectedCount = domainSelected.size();
            int additionalNeeded = allocated - selectedCount;
            if (additionalNeeded > 0) {
                // Lấy thêm câu hỏi cho domain (giả sử repository dùng rand() để chọn ngẫu nhiên)
                // Lấy thêm một số câu (additionalNeeded + 5) để phòng trường hợp có trùng
                List<SatQuestion> additionalQuestions = satQuestionRepository
                        .findByDomainNameAndLevelAndQuestionNotInAndDeletedIsFalseAndVerifiedIsTrue(domainName, level, "MEDIUM", additionalNeeded + 5,satExam.getExamId());
                // Loại bỏ các câu đã được chọn dựa trên questionId
                Set<String> selectedIds = domainSelected.stream()
                        .map(SatQuestion::getQuestionId)
                        .collect(Collectors.toSet());
                for (SatQuestion q : additionalQuestions) {
                    if (additionalNeeded <= 0) break;
                    if (!selectedIds.contains(q.getQuestionId())) {
                        domainSelected.add(q);
                        additionalNeeded--;
                    }
                }
            }
            finalQuestions.addAll(domainSelected);
        }

        // Bước 3: Điều chỉnh tổng số câu hỏi nếu dư hoặc thiếu.
        if (finalQuestions.size() > totalQuestion) {
            finalQuestions = finalQuestions.subList(0, totalQuestion);
        } else if (finalQuestions.size() < totalQuestion) {
            int diff = totalQuestion - finalQuestions.size();
            // Bổ sung thêm từ các domain; theo yêu cầu, bổ sung từ domain có ít câu hỏi nhất
            // Duyệt qua từng domain trong map phân bổ
            for (String domainName : domainAllocatedMap.keySet()) {
                if (diff <= 0) break;
                Set<String> selectedIds = finalQuestions.stream()
                        .map(SatQuestion::getQuestionId)
                        .collect(Collectors.toSet());
                List<SatQuestion> extraQuestions = satQuestionRepository
                        .findByQuestionTypeNameAndLevelAndQuestionNotInAndDeletedIsFalseAndVerifiedIsTrue(domainName, level, "MEDIUM", diff + 5,satExam.getExamId());
                for (SatQuestion q : extraQuestions) {
                    if (diff <= 0) break;
                    if (!selectedIds.contains(q.getQuestionId())) {
                        finalQuestions.add(q);
                        diff--;
                    }
                }
            }
        }
        /*return finalQuestions;*/
        //Create Question for Exam ( Save )
        List<SatExamQuestion> lstSatExamQuestion = new ArrayList<>();
        for (SatQuestion satQuestion : finalQuestions) {
            SatExamQuestion satExamQuestion = SatExamQuestion.builder()
                    .exam(satExam)
                    .question(satQuestion)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .deleted(false)
                    .build();
            lstSatExamQuestion.add(satExamQuestion);
        }

        satExamQuestionRepository.saveAll(lstSatExamQuestion);
        return finalQuestions;
    }

    @Override
    public List<SatQuestionDTO> convertToQuestionDTO(List<SatQuestion> lstSatQuestion) {
        List<SatAnswer> lstSatAnswer = satAnswerRepository.findByQuestionInAndTypeIsNotTextAndDeletedIsFalse(lstSatQuestion);
        Map<String, List<SatAnswer>> mapAnswerByQuestions = lstSatAnswer.stream()
                .collect(Collectors.groupingBy(a -> a.getQuestion().getQuestionId()));

        return lstSatQuestion.stream().map(
                ques -> {
                    SatQuestionType satQuestionType = ques.getQuestionType();
                    SatDomain satDomain = satQuestionType.getDomain();
                    SatModule satModule = satDomain.getModule();
                    return SatQuestionDTO.builder()
                            .questionId(ques.getQuestionId())
                            .questionTitle(ques.getQuestionTitle())
                            .questionImage(ques.getQuestionImage())
                            .questionType(satQuestionType.getQuestionTypeName())
                            .questionDomain(satDomain.getDomainName())
                            .questionModule(satModule.getModuleName())
                            .level(ques.getLevel())
                            .type(ques.getType())
                            .answers(ques.getType().equals(SatQuestionAnswerType.TEXT) ? null : mapAnswerByQuestions.get(ques.getQuestionId()).stream().map(
                                    ans -> SatAnswerDTO.builder()
                                            .answerId(ans.getAnswerId())
                                            .value(ans.getValue())
                                            .image(ans.getImage())
                                            .isCorrectAnswer(false)
                                            .build()
                            ).toList())
                            .build();
                }
        ).toList();
    }
}

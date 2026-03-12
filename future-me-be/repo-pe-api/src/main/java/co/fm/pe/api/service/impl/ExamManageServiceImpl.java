package co.fm.pe.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.pe.api.dto.*;
import co.fm.pe.api.service.ExamManageService;
import co.fm.pe.common.entity.Account;
import co.fm.pe.common.entity.Answer;
import co.fm.pe.common.entity.Exam;
import co.fm.pe.common.entity.Question;
import co.fm.pe.common.repository.AccountRepository;
import co.fm.pe.common.repository.AnswerRepository;
import co.fm.pe.common.repository.ExamRepository;
import co.fm.pe.common.repository.QuestionRepository;
import co.fm.pe.common.util.QuestionAnswerType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExamManageServiceImpl implements ExamManageService {

    private final AccountRepository accountRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    @Autowired
    public ExamManageServiceImpl(AccountRepository accountRepository, ExamRepository examRepository, QuestionRepository questionRepository, AnswerRepository answerRepository) {
        this.accountRepository = accountRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> create(RestApiRequestHeader header, CreateExamDTO requestBody) {
        String correlationId = header.getXOneTimeUuid();
        // Get Current Username
        String username = SecurityUtil.getCurrentUsername();

        Account account = accountRepository.findAccountByUsername(username).orElseThrow(
                () -> new NotFoundException("Account not found, username: " + username)
        );
        // Map Exam
        Exam exam = Exam.builder()
                .title(requestBody.getTitle())
                .tag(requestBody.getTag())
                .description(requestBody.getDescription())
                .ownerId(account.getAccountId())
                .build();
        // Save Exam
        examRepository.save(exam);

        // Map questions and answers
        List<Answer> answers = new ArrayList<>();
        List<Question> questions = new ArrayList<>();
        for (CreateQuestionDTO questionDTO : requestBody.getQuestions()) {
            if (!questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.RADIO) &&
                    !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.CHECKBOX) &&
                    !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.TEXT)) {
                questionDTO.setStatus(ApiResponseResult.NG);
                questionDTO.setMessage("Invalid question type: " + questionDTO.getType());
                continue;
            }
            // Map question
            Question question = Question.builder()
                    .description(questionDTO.getDescription())
                    .type(questionDTO.getType().toUpperCase())
                    .questionTitle(questionDTO.getQuestionTitle())
                    .questionImage(questionDTO.getQuestionImage())
                    .questionVideo(questionDTO.getQuestionVideo())
                    .questionAudio(questionDTO.getQuestionAudio())
                    .questionWhenRight(questionDTO.getQuestionWhenRight())
                    .questionWhenWrong(questionDTO.getQuestionWhenWrong())
                    .questionGeneralFeedback(questionDTO.getQuestionGeneralFeedback())
                    .exam(exam)
                    .build();
            // Map Answer
            int numberOfCorrectAnswers = 0;
            List<Answer> tempLstAnswer = new ArrayList<>();
            for (CreateAnswerDTO answerDTO : questionDTO.getAnswers()) {
                numberOfCorrectAnswers += answerDTO.getIsCorrectAnswer() ? 1 : 0;
                Answer answer = Answer.builder()
                        .question(question)
                        .value(answerDTO.getValue())
                        .image(answerDTO.getImage())
                        .isCorrectAnswer(answerDTO.getIsCorrectAnswer())
                        .build();
                tempLstAnswer.add(answer);
            }
            //Check questionType and number of correct answer
            if (numberOfCorrectAnswers != 1 && !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.CHECKBOX)) {
                questionDTO.setStatus(ApiResponseResult.NG);
                questionDTO.setMessage("Invalid number of correct answer: " + numberOfCorrectAnswers);
                continue;
            }
            questions.add(question);
            answers.addAll(tempLstAnswer);
        }

        // Save all questions and answers
        questionRepository.saveAll(questions);
        answerRepository.saveAll(answers);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(requestBody)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> update(RestApiRequestHeader header, UpdateExamDTO requestBody) {
        String correlationId = header.getXOneTimeUuid();

        //Get Current Username
        String username = SecurityUtil.getCurrentUsername();
        Account account = accountRepository.findAccountByUsername(username).orElseThrow(
                () -> new NotFoundException("Account not found, username: " + SecurityUtil.getCurrentUsername())
        );

        Exam exam = examRepository.findByExamIdAndOwnerIdAndDeletedIsFalse(requestBody.getExamId(),account.getAccountId()).orElseThrow(
                () -> new NotFoundException("Exam not found, examId: " + requestBody.getExamId())
        );

        exam.setTitle(requestBody.getTitle());
        exam.setTag(requestBody.getTag());
        exam.setDescription(requestBody.getDescription());

        List<Question> questions = new ArrayList<>();
        List<Answer> answers = new ArrayList<>();
        for(UpdateQuestionDTO questionDTO : requestBody.getQuestions()) {
            //Check questionType
            if (!questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.RADIO) &&
                    !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.CHECKBOX) &&
                    !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.TEXT)) {
                questionDTO.setStatus(ApiResponseResult.NG);
                questionDTO.setMessage("Invalid question type: " + questionDTO.getType());
                continue;
            }

            Question question = questionRepository.findByQuestionIdAndDeletedIsFalse(questionDTO.getQuestionId()).orElseThrow(
                    () -> new NotFoundException("Question not found, questionId: " + questionDTO.getQuestionId())
            );

            question.setDescription(questionDTO.getDescription());
            question.setType(questionDTO.getType());
            question.setQuestionTitle(questionDTO.getQuestionTitle());
            question.setQuestionImage(questionDTO.getQuestionImage());
            question.setQuestionVideo(questionDTO.getQuestionVideo());
            question.setQuestionAudio(questionDTO.getQuestionAudio());
            question.setQuestionWhenRight(questionDTO.getQuestionWhenRight());
            question.setQuestionWhenWrong(questionDTO.getQuestionWhenWrong());
            question.setQuestionGeneralFeedback(questionDTO.getQuestionGeneralFeedback());

            // Map Answer
            int numberOfCorrectAnswers = 0;
            List<Answer> tempLstAnswer = new ArrayList<>();
            for (UpdateAnswerDTO answerDTO : questionDTO.getAnswers()) {
                numberOfCorrectAnswers += answerDTO.getIsCorrectAnswer() ? 1 : 0;
                Answer answer = answerRepository.findByAnswerIdAndDeletedIsFalse(answerDTO.getAnswerId()).orElseThrow(
                        () -> new NotFoundException("Answer not found, answerId: " + answerDTO.getAnswerId() + ",questionId: " + questionDTO.getQuestionId())
                );
                answer.setValue(answerDTO.getValue());
                answer.setImage(answerDTO.getImage());
                answer.setCorrectAnswer(answerDTO.getIsCorrectAnswer());
                tempLstAnswer.add(answer);
            }
            //Check questionType and number of correct answer
            if (numberOfCorrectAnswers != 1 && !questionDTO.getType().equalsIgnoreCase(QuestionAnswerType.CHECKBOX)) {
                questionDTO.setStatus(ApiResponseResult.NG);
                questionDTO.setMessage("Invalid number of correct answer: " + numberOfCorrectAnswers);
                continue;
            }

            questions.add(question);
            answers.addAll(tempLstAnswer);
        }

        examRepository.save(exam);
        questionRepository.saveAll(questions);
        answerRepository.saveAll(answers);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(requestBody)
                .build());
    }

}

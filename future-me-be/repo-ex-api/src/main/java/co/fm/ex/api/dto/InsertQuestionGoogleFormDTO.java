package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsertQuestionGoogleFormDTO {
    @Required
    String title;
    @Required
    String description;// questionType - level - tag
    @Required
    QuestionItem questionItem;
    Response response;
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionItem {
        Question question;
        Image image;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Question {
        Grading grading;
        ChoiceQuestion choiceQuestion;
        TextQuestion textQuestion;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Grading {
        CorrectAnswers correctAnswers;
        Feedback whenRight;
        Feedback whenWrong;
        Feedback generalFeedback;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CorrectAnswers {
        List<Answer> answers;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Answer {
        String value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Feedback {
        String text;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChoiceQuestion {
        String type;
        List<Option> options;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TextQuestion{
        String value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Option {
        String value;
        Image image;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Image {
        String contentUri;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        boolean status;
        String description;
    }
}

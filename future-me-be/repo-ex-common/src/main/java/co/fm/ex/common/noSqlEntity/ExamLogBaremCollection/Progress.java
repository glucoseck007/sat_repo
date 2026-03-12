package co.fm.ex.common.noSqlEntity.ExamLogBaremCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Progress {
    private TimePerQuestion timePerQuestion;
    private AnswerChanges answerChanges;
    private SkippedQuestions skippedQuestions;
}

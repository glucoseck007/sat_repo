package co.fm.ex.common.noSqlEntity.ExamLogBaremCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerChanges {
    private int threshold;
    private int penaltyAbove;
    private int penaltyPoints;
}

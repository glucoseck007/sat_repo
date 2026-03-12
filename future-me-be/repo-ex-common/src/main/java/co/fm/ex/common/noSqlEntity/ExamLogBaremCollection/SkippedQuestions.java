package co.fm.ex.common.noSqlEntity.ExamLogBaremCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkippedQuestions {
    private int thresholdPercent;
    private int penaltyPoints;
}

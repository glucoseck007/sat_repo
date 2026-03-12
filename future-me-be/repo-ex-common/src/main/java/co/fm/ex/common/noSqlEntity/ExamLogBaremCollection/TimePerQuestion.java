package co.fm.ex.common.noSqlEntity.ExamLogBaremCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimePerQuestion {
    private List<Integer> idealRange;
    private int penaltyAbove;
    private int penaltyPoints;
}

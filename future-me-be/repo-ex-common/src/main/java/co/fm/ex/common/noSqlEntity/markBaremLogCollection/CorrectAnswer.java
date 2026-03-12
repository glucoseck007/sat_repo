package co.fm.ex.common.noSqlEntity.markBaremLogCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CorrectAnswer {
    private int pointsPerQuestion;
}

package co.fm.ex.common.noSqlEntity.examLogCollection;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Action {
    private String type;
    private String timestamp;
}

package co.fm.ex.common.entity.id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SatExamQuestionId implements java.io.Serializable {
    private String exam;
    private String question;
}


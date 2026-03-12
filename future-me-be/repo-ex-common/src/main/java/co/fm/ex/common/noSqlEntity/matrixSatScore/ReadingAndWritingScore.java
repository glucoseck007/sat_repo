package co.fm.ex.common.noSqlEntity.matrixSatScore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "reading_and_writing")
public class ReadingAndWritingScore {
    @Field("M1")
    private int m1;
    @Field("M2")
    private int m2;
    @Field("Score")
    private int score;
}

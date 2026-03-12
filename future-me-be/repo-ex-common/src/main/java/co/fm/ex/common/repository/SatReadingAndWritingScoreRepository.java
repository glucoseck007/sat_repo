package co.fm.ex.common.repository;

import co.fm.ex.common.noSqlEntity.matrixSatScore.ReadingAndWritingScore;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SatReadingAndWritingScoreRepository extends MongoRepository<ReadingAndWritingScore, String> {
    ReadingAndWritingScore findByM1AndM2(int m1, int m2);
}

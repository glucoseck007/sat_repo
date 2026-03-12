package co.fm.ex.common.repository;

import co.fm.ex.common.noSqlEntity.matrixSatScore.MathScore;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SatMathScoreRepository extends MongoRepository<MathScore, String> {
    MathScore findByM1AndM2(int m1, int m2);
}

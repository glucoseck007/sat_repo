package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatAnswer;
import co.fm.ex.common.entity.SatQuestion;
import co.fm.ex.common.entity.SatReportQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SatAnswerRepository extends JpaRepository<SatAnswer, String> {
    Optional<SatAnswer> findByAnswerIdAndQuestion(String answerId, SatQuestion question);

    @Query("SELECT a FROM SatAnswer a JOIN a.question q " +
            "WHERE q IN :satQuestions AND q.type <> 'TEXT' AND a.deleted = false")
    List<SatAnswer> findByQuestionInAndTypeIsNotTextAndDeletedIsFalse(@Param("satQuestions") List<SatQuestion> satQuestions);

    @Query("SELECT a FROM SatAnswer a JOIN a.question q " +
            "WHERE q IN :satQuestions AND a.deleted = false")
    List<SatAnswer> findByQuestionInAndDeletedIsFalse(@Param("satQuestions") List<SatQuestion> satQuestions);

    List<SatAnswer> findByQuestionAndDeletedIsFalse(SatQuestion satQuestion);


}

package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatExam;
import co.fm.ex.common.entity.SatQuestion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SatQuestionRepository extends JpaRepository<SatQuestion, String>, JpaSpecificationExecutor<SatQuestion> {
    Optional<SatQuestion> findByQuestionId(String questionId);

    @Query(value = "SELECT DISTINCT q.*,eq.created_at " +
            "FROM sat_question q " +
            "INNER JOIN sat_exam_question eq ON eq.question_id = q.question_id " +
            "INNER JOIN sat_exam e ON e.exam_id = eq.exam_id " +
            "WHERE e.exam_id = :examId " +
            "AND q.deleted = 0 " +
            "AND q.verified = 1 " +
            "AND e.deleted = 0 " +
            "ORDER BY eq.created_at ASC " +
            "LIMIT :offset, :get ",
            nativeQuery = true)
    List<SatQuestion> findByExamIdAndDeletedIsFalse(String examId, int offset, int get);
    @Query(value = """
            SELECT DISTINCT q.*
            FROM sat_question q
            INNER JOIN sat_question_type qt ON q.question_type_id = qt.question_type_id
            INNER JOIN sat_domain d ON qt.domain_id = d.domain_id
            WHERE d.domain_name = :domainName
            AND (q.level = :level OR q.level = :defaultLevel)
            AND q.question_id NOT IN (
                    SELECT DISTINCT q.question_id
                    FROM sat_question q
                    INNER JOIN sat_exam_question eq
                        ON eq.question_id = q.question_id
                    INNER JOIN sat_exam e
                        ON e.exam_id = eq.exam_id
                    WHERE e.exam_id = :examId
                        AND q.deleted = 0
                        AND e.deleted = 0
            )
            AND q.deleted = 0
            AND q.verified = 1
            ORDER BY RAND()
            LIMIT :limit
            """, nativeQuery = true)
    List<SatQuestion> findByDomainNameAndLevelAndQuestionNotInAndDeletedIsFalseAndVerifiedIsTrue(
            @Param("domainName") String domainName,
            @Param("level") String level,
            @Param("defaultLevel") String defaultLevel,
            @Param("limit") int limit,
            @Param("examId") String examId
    );

    @Query(value = """
            SELECT DISTINCT q.*
            FROM sat_question q
            INNER JOIN sat_question_type qt ON q.question_type_id = qt.question_type_id
            WHERE qt.question_type_name = :questionTypeName
            AND (q.level = :level OR q.level = :defaultLevel)
            AND q.deleted = 0
            AND q.verified = 1
            AND q.question_id NOT IN (
                    SELECT DISTINCT q.question_id
                    FROM sat_question q
                    INNER JOIN sat_exam_question eq
                        ON eq.question_id = q.question_id
                    INNER JOIN sat_exam e
                        ON e.exam_id = eq.exam_id
                    WHERE e.exam_id = :examId
                        AND q.deleted = 0
                        AND e.deleted = 0
            )
            ORDER BY RAND()
            LIMIT :numberOfQuestion""",
            nativeQuery = true)
    List<SatQuestion> findByQuestionTypeNameAndLevelAndQuestionNotInAndDeletedIsFalseAndVerifiedIsTrue(
            @Param("questionTypeName") String questionTypeName,
            @Param("level") String level,
            @Param("defaultLevel") String defaultLevel,
            @Param("numberOfQuestion") int numberOfQuestion,
            @Param("examId") String examId
    );

    Optional<SatQuestion> findByQuestionIdAndDeletedIsFalse(String id);

}

package co.fm.pe.common.repository;

import co.fm.pe.common.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, String> {
    Optional<Answer> findByAnswerIdAndDeletedIsFalse(String answerId);
}

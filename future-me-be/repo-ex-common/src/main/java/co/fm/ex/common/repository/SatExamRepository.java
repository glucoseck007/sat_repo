package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatExam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SatExamRepository extends JpaRepository<SatExam,String> {
    Optional<SatExam> findByExamIdAndDeletedIsFalse(String examId);
}

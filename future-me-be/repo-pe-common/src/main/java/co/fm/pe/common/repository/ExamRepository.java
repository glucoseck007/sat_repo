package co.fm.pe.common.repository;

import co.fm.pe.common.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, String> {
    Optional<Exam> findByExamIdAndOwnerIdAndDeletedIsFalse(String examId, String ownerId);
}

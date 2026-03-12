package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatReportExam;
import co.fm.ex.common.entity.SatReportQuestion;
import org.hibernate.metamodel.model.convert.spi.JpaAttributeConverter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SatReportQuestionRepository extends JpaRepository<SatReportQuestion,String> {
    List<SatReportQuestion> findByReportExamAndDeletedIsFalse(SatReportExam satReportExam);
}

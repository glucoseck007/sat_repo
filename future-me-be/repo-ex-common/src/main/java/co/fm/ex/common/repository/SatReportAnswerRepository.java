package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatReportAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SatReportAnswerRepository extends JpaRepository<SatReportAnswer,String> {
}

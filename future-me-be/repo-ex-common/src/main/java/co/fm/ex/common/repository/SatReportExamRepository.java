package co.fm.ex.common.repository;

import co.fm.ex.common.entity.Account;
import co.fm.ex.common.entity.SatExam;
import co.fm.ex.common.entity.SatReportExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SatReportExamRepository extends JpaRepository<SatReportExam, String> {
    @Query("""
                SELECT re
                FROM SatReportExam re 
                WHERE re.exam = :satExam 
                AND re.account = :account 
                AND re.deleted = false 
                ORDER BY re.reportExamId DESC
            """)
    List<SatReportExam> findByExamAndAccountAndDeletedIsFalseOrderByReportExamIdDesc(SatExam satExam, Account account);

    SatReportExam findByAccountAndExamAndDeletedIsFalse(Account account, SatExam satExam);

}

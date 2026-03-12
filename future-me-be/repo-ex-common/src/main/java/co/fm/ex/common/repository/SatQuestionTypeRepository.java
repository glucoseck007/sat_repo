package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatQuestionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SatQuestionTypeRepository extends JpaRepository<SatQuestionType,String> {
    Optional<SatQuestionType> findByQuestionTypeIdAndDeletedIsFalse(String questionTypeId);
    Optional<SatQuestionType> findByQuestionTypeName(String questionTypeName);
    @Query(value = "SELECT qt FROM SatQuestionType qt WHERE qt.domain.domainId = :domainId AND qt.deleted = false")
    List<SatQuestionType> findActiveQuestionTypesByDomain(@Param("domainId") String domainId);

    @Query("SELECT qt FROM SatQuestionType qt JOIN qt.domain d WHERE d.domainName = :domainName AND qt.deleted = false")
    List<SatQuestionType> findByDomainNameAndDeletedIsFalse(@Param("domainName") String domainName);


}

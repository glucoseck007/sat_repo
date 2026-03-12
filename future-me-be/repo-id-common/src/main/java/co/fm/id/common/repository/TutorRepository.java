package co.fm.id.common.repository;

import co.fm.id.common.entity.Tutor;
import feign.Param;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TutorRepository extends JpaRepository<Tutor,String> {

@Query("SELECT t FROM Tutor t WHERE t.account.accountId = :accountId")
Optional<Tutor> findByAccountIdAndDeletedIsFalse(@Param("accountId") String accountId);

}

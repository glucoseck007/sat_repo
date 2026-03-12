package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatDomain;
import co.fm.ex.common.entity.SatModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SatDomainRepository extends JpaRepository<SatDomain, String> {
    Optional<SatDomain> findByDomainIdAndDeletedIsFalse(String domain);

    List<SatDomain> findByModuleAndDeletedIsFalse(SatModule satModule);

    Optional<SatDomain> findByDomainNameAndDeletedIsFalse(String domainName);

    List<SatDomain> findByDeletedIsFalse();
}

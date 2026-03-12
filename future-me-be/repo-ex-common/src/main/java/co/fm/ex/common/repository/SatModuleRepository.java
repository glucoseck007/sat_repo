package co.fm.ex.common.repository;

import co.fm.ex.common.entity.SatModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SatModuleRepository extends JpaRepository<SatModule, String> {

    Optional<SatModule> findByModuleNameAndDeletedIsFalse(String moduleName);

    List<SatModule> findAllByDeletedIsFalse();

    Optional<SatModule> findByModuleIdAndDeletedIsFalse(String moduleId);
}

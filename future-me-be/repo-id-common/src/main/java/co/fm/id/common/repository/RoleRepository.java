package co.fm.id.common.repository;

import co.fm.id.common.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role,Integer> {
    Role findByRoleNameAndDeletedIsFalse(String roleName);
}

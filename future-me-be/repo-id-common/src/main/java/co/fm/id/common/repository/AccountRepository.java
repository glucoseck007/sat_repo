package co.fm.id.common.repository;

import co.fm.id.common.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account,String> , JpaSpecificationExecutor<Account> {
    Optional<Account> findByUsernameAndDeletedIsFalse(String username);
    Optional<Account> findByEmailAndDeletedIsFalse(String email);

    @Query(value = """
            SELECT *
            FROM account a
            WHERE (
                a.email = :username
                OR a.phone_number = :username
                OR a.username = :username
            )
            AND deleted = 0
            """,nativeQuery = true)
    Optional<Account> findByEmailOrPhoneNumberOrUsernameAndDeletedIsFalse(@Param("username") String username);
    Optional<Account> findByEmailOrPhoneNumberAndDeletedIsFalse(String email, String phoneNumber);
    List<Account> findByParent_AccountIdAndDeletedIsFalse(String parentId);
}

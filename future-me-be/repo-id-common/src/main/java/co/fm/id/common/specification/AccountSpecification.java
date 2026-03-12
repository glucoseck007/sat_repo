package co.fm.id.common.specification;

import co.fm.id.common.entity.Account;

import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class AccountSpecification {
    public static Specification<Account> filterAccounts(String role, String fullName, String phoneNumber, String email, String accountStatus) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (role != null && !role.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("role").get("roleName"), role));
            }
            if (fullName != null && !fullName.isEmpty()) {
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("firstName"), "%" + fullName + "%"),
                        criteriaBuilder.like(root.get("lastName"), "%" + fullName + "%")
                ));
            }
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("phoneNumber"), "%" + phoneNumber + "%"));
            }
            if (email != null && !email.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("email"), "%" + email + "%"));
            }
            if (accountStatus != null && !accountStatus.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), accountStatus));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

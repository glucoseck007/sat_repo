package co.fm.ex.common.specification;

import co.fm.ex.common.entity.SatDomain;
import co.fm.ex.common.entity.SatModule;
import co.fm.ex.common.entity.SatQuestion;
import co.fm.ex.common.entity.SatQuestionType;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class SatQuestionSpecification {

    public static Specification<SatQuestion> filterQuestions(String moduleId,
                                                             String domainId,
                                                             String questionTypeId,
                                                             String level,
                                                             String isVerify) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Join đến questionType (SatQuestionType)
            Join<SatQuestion, SatQuestionType> questionTypeJoin = root.join("questionType", JoinType.INNER);

            // Join tiếp đến domain (SatDomain)
            Join<SatQuestionType, SatDomain> domainJoin = questionTypeJoin.join("domain", JoinType.INNER);

            // Join đến module (SatModule)
            Join<SatDomain, SatModule> moduleJoin = domainJoin.join("module", JoinType.INNER);

            // Filter theo moduleId
            if (moduleId != null && !moduleId.isEmpty()) {
                predicates.add(criteriaBuilder.equal(moduleJoin.get("moduleId"), moduleId));
            }

            // Filter theo domainId
            if (domainId != null && !domainId.isEmpty()) {
                predicates.add(criteriaBuilder.equal(domainJoin.get("domainId"), domainId));
            }

            // Filter theo questionTypeId
            if (questionTypeId != null && !questionTypeId.isEmpty()) {
                predicates.add(criteriaBuilder.equal(questionTypeJoin.get("questionTypeId"), questionTypeId));
            }

            // Filter theo level
            if (level != null && !level.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("level"), level));
            }

            // Filter theo isVerify
            if (isVerify != null && !isVerify.isEmpty()) {
                boolean verifyValue = Boolean.parseBoolean(isVerify);
                predicates.add(criteriaBuilder.equal(root.get("isVerify"), verifyValue));
            }

            // Mặc định lọc deleted = false
            predicates.add(criteriaBuilder.equal(root.get("deleted"), false));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

}

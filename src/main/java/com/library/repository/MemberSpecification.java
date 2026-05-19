package com.library.repository;

import com.library.dto.MemberSearchRequest;
import com.library.entity.Member;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class MemberSpecification {

    private MemberSpecification() {}

    public static Specification<Member> withFilters(MemberSearchRequest search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search.getName())) {
                predicates.add(cb.like(cb.lower(root.get("name")),
                        "%" + search.getName().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(search.getEmail())) {
                predicates.add(cb.like(cb.lower(root.get("email")),
                        "%" + search.getEmail().toLowerCase() + "%"));
            }
            if (search.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), search.getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

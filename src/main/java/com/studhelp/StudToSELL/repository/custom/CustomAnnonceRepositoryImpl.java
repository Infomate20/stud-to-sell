package com.studhelp.StudToSELL.repository.custom;


import com.studhelp.StudToSELL.entity.Annonce;
import com.studhelp.StudToSELL.entity.enums.TypeAnnonce;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomAnnonceRepositoryImpl implements CustomAnnonceRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Annonce> findByDynamicFilters(Map<String, Object> filters, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Annonce> query = cb.createQuery(Annonce.class);
        Root<Annonce> root = query.from(Annonce.class);

        List<Predicate> predicates = new ArrayList<>();

        // Toujours filtrer sur disponible = true
        predicates.add(cb.equal(root.get("disponible"), true));

        // Appliquer les filtres dynamiques
        filters.forEach((key, value) -> {
            if (value != null) {
                switch (key) {
                    case "ville" -> predicates.add(
                            cb.like(cb.lower(root.get("ville")),
                                    "%" + value.toString().toLowerCase() + "%")
                    );
                    case "type" -> predicates.add(
                            cb.equal(root.get("type"), TypeAnnonce.valueOf(value.toString()))
                    );
                    case "prixMax" -> predicates.add(
                            cb.lessThanOrEqualTo(root.get("prix"), (Double) value)
                    );
                    case "prixMin" -> predicates.add(
                            cb.greaterThanOrEqualTo(root.get("prix"), (Double) value)
                    );
                    case "nombreChambres" -> predicates.add(
                            cb.greaterThanOrEqualTo(root.get("nombreChambres"), (Integer) value)
                    );
                    case "meuble" -> predicates.add(
                            cb.equal(root.get("meuble"), (Boolean) value)
                    );
                }
            }
        });

        query.where(predicates.toArray(new Predicate[0]));
        query.orderBy(cb.desc(root.get("datePublication")));

        TypedQuery<Annonce> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Annonce> results = typedQuery.getResultList();

        // Compter le total
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Annonce> countRoot = countQuery.from(Annonce.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(predicates.toArray(new Predicate[0]));
        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(results, pageable, total);
    }
}

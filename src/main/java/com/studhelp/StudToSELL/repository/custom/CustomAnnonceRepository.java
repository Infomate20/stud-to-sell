package com.studhelp.StudToSELL.repository.custom;


import com.studhelp.StudToSELL.entity.Annonce;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface CustomAnnonceRepository {
    Page<Annonce> findByDynamicFilters(Map<String, Object> filters, Pageable pageable);
}
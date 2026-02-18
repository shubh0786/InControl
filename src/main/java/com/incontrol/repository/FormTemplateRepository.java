package com.incontrol.repository;

import com.incontrol.model.FormTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormTemplateRepository extends JpaRepository<FormTemplate, Long> {

    List<FormTemplate> findBySiteId(Long siteId);
    List<FormTemplate> findBySiteIdAndActive(Long siteId, boolean active);
    List<FormTemplate> findByIsTemplate(boolean isTemplate);
}

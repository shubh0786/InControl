package com.incontrol.repository;

import com.incontrol.model.FormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormFieldRepository extends JpaRepository<FormField, Long> {

    List<FormField> findByFormTemplateIdOrderBySortOrderAsc(Long formTemplateId);
}

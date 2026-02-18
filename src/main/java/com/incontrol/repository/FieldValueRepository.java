package com.incontrol.repository;

import com.incontrol.model.FieldValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldValueRepository extends JpaRepository<FieldValue, Long> {

    List<FieldValue> findByFormSubmissionId(Long formSubmissionId);
}

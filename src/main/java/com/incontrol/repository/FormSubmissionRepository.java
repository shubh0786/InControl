package com.incontrol.repository;

import com.incontrol.model.FormSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FormSubmissionRepository extends JpaRepository<FormSubmission, Long> {

    List<FormSubmission> findByFormTemplateId(Long formTemplateId);
    List<FormSubmission> findBySubmittedById(Long submittedById);
    List<FormSubmission> findByFormTemplateIdOrderBySubmittedAtDesc(Long formTemplateId);
    long countByFormTemplateId(Long formTemplateId);

    @Query("SELECT COUNT(fs) FROM FormSubmission fs WHERE fs.formTemplate.site.id = :siteId " +
            "AND fs.submittedAt >= :start AND fs.submittedAt < :end")
    long countByFormTemplateSiteIdAndSubmittedAtBetween(@Param("siteId") Long siteId,
                                                       @Param("start") LocalDateTime start,
                                                       @Param("end") LocalDateTime end);
}

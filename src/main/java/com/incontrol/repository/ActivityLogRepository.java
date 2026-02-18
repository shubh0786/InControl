package com.incontrol.repository;

import com.incontrol.model.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    Page<ActivityLog> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId, Pageable pageable);
    List<ActivityLog> findTop20ByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
}

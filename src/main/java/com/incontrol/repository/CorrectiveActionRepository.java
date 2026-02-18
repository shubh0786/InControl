package com.incontrol.repository;

import com.incontrol.model.CorrectiveAction;
import com.incontrol.model.CorrectiveAction.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {

    List<CorrectiveAction> findBySiteId(Long siteId);
    List<CorrectiveAction> findByAssignedToId(Long assignedToId);
    List<CorrectiveAction> findByStatus(Status status);
    List<CorrectiveAction> findBySiteIdAndStatus(Long siteId, Status status);
    long countByStatus(Status status);
    long countByStatusIn(List<Status> statuses);
    long countBySiteId(Long siteId);
}

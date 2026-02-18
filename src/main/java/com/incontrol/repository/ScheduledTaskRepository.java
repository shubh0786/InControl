package com.incontrol.repository;

import com.incontrol.model.ScheduledTask;
import com.incontrol.model.ScheduledTask.Frequency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduledTaskRepository extends JpaRepository<ScheduledTask, Long> {

    List<ScheduledTask> findBySiteId(Long siteId);
    List<ScheduledTask> findBySiteIdAndActive(Long siteId, boolean active);
    List<ScheduledTask> findByAssignedToId(Long assignedToId);
    List<ScheduledTask> findBySiteIdAndFrequency(Long siteId, Frequency frequency);
}

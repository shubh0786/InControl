package com.incontrol.repository;

import com.incontrol.model.TaskCompletion;
import com.incontrol.model.TaskCompletion.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskCompletionRepository extends JpaRepository<TaskCompletion, Long> {

    List<TaskCompletion> findByScheduledTaskId(Long scheduledTaskId);
    List<TaskCompletion> findByScheduledTaskIdAndDueDate(Long scheduledTaskId, LocalDate dueDate);
    List<TaskCompletion> findByCompletedById(Long completedById);
    long countByScheduledTaskIdAndStatus(Long scheduledTaskId, Status status);
    List<TaskCompletion> findByDueDateAndStatus(LocalDate dueDate, Status status);
    long countByScheduledTask_SiteIdAndDueDateBetweenAndStatus(Long siteId, LocalDate from, LocalDate to, Status status);
}

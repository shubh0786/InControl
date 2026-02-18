package com.incontrol.service;

import com.incontrol.model.ScheduledTask;
import com.incontrol.model.TaskCompletion;
import com.incontrol.model.User;
import com.incontrol.repository.ScheduledTaskRepository;
import com.incontrol.repository.TaskCompletionRepository;
import com.incontrol.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskCompletionService {

    private final TaskCompletionRepository taskCompletionRepository;
    private final ScheduledTaskRepository scheduledTaskRepository;
    private final UserRepository userRepository;

    @Autowired
    public TaskCompletionService(TaskCompletionRepository taskCompletionRepository,
                                 ScheduledTaskRepository scheduledTaskRepository,
                                 UserRepository userRepository) {
        this.taskCompletionRepository = taskCompletionRepository;
        this.scheduledTaskRepository = scheduledTaskRepository;
        this.userRepository = userRepository;
    }

    public TaskCompletion completeTask(Long taskId, Long userId, String pin, String notes, LocalDate dueDate) {
        ScheduledTask task = scheduledTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        TaskCompletion completion = new TaskCompletion();
        completion.setScheduledTask(task);
        completion.setCompletedBy(user);
        completion.setDueDate(dueDate);
        completion.setPinUsed(pin);
        completion.setNotes(notes);
        completion.setStatus(TaskCompletion.Status.COMPLETED);
        completion.setCompletedAt(LocalDateTime.now());

        return taskCompletionRepository.save(completion);
    }

    public List<TaskCompletion> findByTask(Long taskId) {
        return taskCompletionRepository.findByScheduledTaskId(taskId);
    }

    public List<TaskCompletion> findByUser(Long userId) {
        return taskCompletionRepository.findByCompletedById(userId);
    }

    public double getCompletionRate(Long siteId, LocalDate from, LocalDate to) {
        long completed = taskCompletionRepository.countByScheduledTask_SiteIdAndDueDateBetweenAndStatus(
                siteId, from, to, TaskCompletion.Status.COMPLETED);

        List<ScheduledTask> activeTasks = scheduledTaskRepository.findBySiteIdAndActive(siteId, true);
        if (activeTasks.isEmpty()) {
            return 100.0;
        }

        long totalExpected = 0;
        LocalDate current = from;
        while (!current.isAfter(to)) {
            totalExpected += activeTasks.size();
            current = current.plusDays(1);
        }

        if (totalExpected == 0) {
            return 100.0;
        }
        return (completed * 100.0) / totalExpected;
    }
}

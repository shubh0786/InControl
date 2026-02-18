package com.incontrol.service;

import com.incontrol.model.ScheduledTask;
import com.incontrol.model.TaskCompletion;
import com.incontrol.repository.ScheduledTaskRepository;
import com.incontrol.repository.TaskCompletionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ScheduledTaskService {

    private final ScheduledTaskRepository scheduledTaskRepository;
    private final TaskCompletionRepository taskCompletionRepository;

    @Autowired
    public ScheduledTaskService(ScheduledTaskRepository scheduledTaskRepository,
                                TaskCompletionRepository taskCompletionRepository) {
        this.scheduledTaskRepository = scheduledTaskRepository;
        this.taskCompletionRepository = taskCompletionRepository;
    }

    public Optional<ScheduledTask> findById(Long id) {
        return scheduledTaskRepository.findById(id);
    }

    public List<ScheduledTask> findBySite(Long siteId) {
        return scheduledTaskRepository.findBySiteId(siteId);
    }

    public List<ScheduledTask> findActiveBySite(Long siteId) {
        return scheduledTaskRepository.findBySiteIdAndActive(siteId, true);
    }

    public ScheduledTask save(ScheduledTask task) {
        return scheduledTaskRepository.save(task);
    }

    public void delete(Long id) {
        scheduledTaskRepository.deleteById(id);
    }

    public List<Map<String, Object>> getTasksWithStatus(Long siteId, LocalDate date) {
        List<ScheduledTask> activeTasks = findActiveBySite(siteId);
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (ScheduledTask task : activeTasks) {
            Map<String, Object> map = new HashMap<>();
            map.put("task", task);

            List<TaskCompletion> completions = taskCompletionRepository.findByScheduledTaskIdAndDueDate(task.getId(), date);
            TaskCompletion completion = completions.isEmpty() ? null : completions.get(0);

            String status;
            if (completion != null && completion.getStatus() == TaskCompletion.Status.COMPLETED) {
                status = "completed";
            } else if (date.isBefore(today) && completion == null) {
                status = "overdue";
            } else {
                status = "pending";
            }

            map.put("status", status);
            map.put("completion", completion);
            result.add(map);
        }

        return result;
    }
}

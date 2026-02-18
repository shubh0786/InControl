package com.incontrol.service;

import com.incontrol.model.CorrectiveAction;
import com.incontrol.model.Equipment;
import com.incontrol.model.ScheduledTask;
import com.incontrol.model.TaskCompletion;
import com.incontrol.repository.CorrectiveActionRepository;
import com.incontrol.repository.EquipmentRepository;
import com.incontrol.repository.FormSubmissionRepository;
import com.incontrol.repository.ScheduledTaskRepository;
import com.incontrol.repository.TaskCompletionRepository;
import com.incontrol.repository.TemperatureReadingRepository;
import com.incontrol.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

    private final TaskCompletionRepository taskCompletionRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final EquipmentRepository equipmentRepository;
    private final TemperatureReadingRepository temperatureReadingRepository;
    private final UserRepository userRepository;
    private final ScheduledTaskRepository scheduledTaskRepository;

    @Autowired
    public DashboardService(TaskCompletionRepository taskCompletionRepository,
                           CorrectiveActionRepository correctiveActionRepository,
                           FormSubmissionRepository formSubmissionRepository,
                           EquipmentRepository equipmentRepository,
                           TemperatureReadingRepository temperatureReadingRepository,
                           UserRepository userRepository,
                           ScheduledTaskRepository scheduledTaskRepository) {
        this.taskCompletionRepository = taskCompletionRepository;
        this.correctiveActionRepository = correctiveActionRepository;
        this.formSubmissionRepository = formSubmissionRepository;
        this.equipmentRepository = equipmentRepository;
        this.temperatureReadingRepository = temperatureReadingRepository;
        this.userRepository = userRepository;
        this.scheduledTaskRepository = scheduledTaskRepository;
    }

    public Map<String, Object> getDashboardStats(Long siteId) {
        Map<String, Object> stats = new HashMap<>();

        int totalTasks = scheduledTaskRepository.findBySiteIdAndActive(siteId, true).size();
        stats.put("totalTasks", totalTasks);

        LocalDate today = LocalDate.now();
        long completedToday = taskCompletionRepository.countByScheduledTask_SiteIdAndDueDateBetweenAndStatus(
                siteId, today, today, TaskCompletion.Status.COMPLETED);
        stats.put("completedToday", completedToday);

        stats.put("pendingTasks", Math.max(0, totalTasks - (int) completedToday));

        long openActions = correctiveActionRepository.findBySiteIdAndStatus(siteId, CorrectiveAction.Status.OPEN).size();
        stats.put("openActions", openActions);

        int totalEquipment = equipmentRepository.findBySiteId(siteId).size();
        stats.put("totalEquipment", totalEquipment);

        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        List<Long> equipmentIds = new ArrayList<>();
        for (Equipment e : equipmentRepository.findBySiteId(siteId)) {
            equipmentIds.add(e.getId());
        }
        long alertCount = 0;
        for (Long eqId : equipmentIds) {
            alertCount += temperatureReadingRepository.countByEquipmentIdAndAlertAndRecordedAtAfter(
                    eqId, true, twentyFourHoursAgo);
        }
        stats.put("alertCount", alertCount);

        int totalStaff = userRepository.findBySiteId(siteId).size();
        stats.put("totalStaff", totalStaff);

        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        long formSubmissionsToday = formSubmissionRepository.countByFormTemplateSiteIdAndSubmittedAtBetween(
                siteId, startOfDay, endOfDay);
        stats.put("formSubmissionsToday", formSubmissionsToday);

        return stats;
    }

    public int getComplianceScore(Long siteId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(7);
        long completed = taskCompletionRepository.countByScheduledTask_SiteIdAndDueDateBetweenAndStatus(
                siteId, start, end, TaskCompletion.Status.COMPLETED);
        List<ScheduledTask> activeTasks = scheduledTaskRepository.findBySiteIdAndActive(siteId, true);
        if (activeTasks.isEmpty()) {
            return 100;
        }
        long totalExpected = 7L * activeTasks.size();
        if (totalExpected == 0) {
            return 100;
        }
        return (int) Math.min(100, (completed * 100) / totalExpected);
    }

    public Map<String, List<Object>> getWeeklyTaskData(Long siteId) {
        Map<String, List<Object>> result = new HashMap<>();
        List<Object> labels = new ArrayList<>();
        List<Object> completed = new ArrayList<>();
        List<Object> missed = new ArrayList<>();

        LocalDate today = LocalDate.now();
        List<ScheduledTask> activeTasks = scheduledTaskRepository.findBySiteIdAndActive(siteId, true);
        int activeTaskCount = activeTasks.size();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            labels.add(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault()));

            long completedCount = taskCompletionRepository.countByScheduledTask_SiteIdAndDueDateBetweenAndStatus(
                    siteId, date, date, TaskCompletion.Status.COMPLETED);
            completed.add(completedCount);

            long missedCount = 0;
            if (date.isBefore(today) && activeTaskCount > 0) {
                missedCount = activeTaskCount - completedCount;
            }
            missed.add(missedCount);
        }

        result.put("labels", labels);
        result.put("completed", completed);
        result.put("missed", missed);
        return result;
    }
}

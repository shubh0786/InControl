package com.incontrol.controller;

import com.incontrol.model.CorrectiveAction;
import com.incontrol.model.ScheduledTask;
import com.incontrol.model.Site;
import com.incontrol.model.User;
import com.incontrol.service.CorrectiveActionService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.ScheduledTaskService;
import com.incontrol.service.SiteService;
import com.incontrol.service.TaskCompletionService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class TaskController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final ScheduledTaskService scheduledTaskService;
    private final TaskCompletionService taskCompletionService;
    private final CorrectiveActionService correctiveActionService;
    private final SiteService siteService;

    @Autowired
    public TaskController(UserService userService,
                          NotificationService notificationService,
                          ScheduledTaskService scheduledTaskService,
                          TaskCompletionService taskCompletionService,
                          CorrectiveActionService correctiveActionService,
                          SiteService siteService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.scheduledTaskService = scheduledTaskService;
        this.taskCompletionService = taskCompletionService;
        this.correctiveActionService = correctiveActionService;
        this.siteService = siteService;
    }

    private void addCommonModelAttributes(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("organization", user.getOrganization());
            model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        }
    }

    private Site getCurrentSite(User user) {
        Site site = user.getSite();
        if (site == null && user.getOrganization() != null) {
            List<Site> sites = siteService.findByOrganization(user.getOrganization().getId());
            site = sites.isEmpty() ? null : sites.get(0);
        }
        return site;
    }

    private ScheduledTask.Frequency parseFrequency(String filter) {
        if ("daily".equalsIgnoreCase(filter)) return ScheduledTask.Frequency.DAILY;
        if ("weekly".equalsIgnoreCase(filter)) return ScheduledTask.Frequency.WEEKLY;
        if ("monthly".equalsIgnoreCase(filter)) return ScheduledTask.Frequency.MONTHLY;
        return null;
    }

    @GetMapping("/tasks")
    public String listTasks(Principal principal, Model model, @RequestParam(required = false) String filter) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        if (site == null) {
            model.addAttribute("tasksWithStatus", new ArrayList<>());
            model.addAttribute("filter", filter);
            return "tasks/list";
        }

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> tasksWithStatus = scheduledTaskService.getTasksWithStatus(site.getId(), today);
        if (filter != null && !filter.isEmpty() && !"all".equals(filter)) {
            ScheduledTask.Frequency freq = parseFrequency(filter);
            if (freq != null) {
                final ScheduledTask.Frequency finalFreq = freq;
                tasksWithStatus = tasksWithStatus.stream()
                        .filter(m -> finalFreq.equals(((ScheduledTask) m.get("task")).getFrequency()))
                        .collect(Collectors.toList());
            }
        }
        model.addAttribute("tasksWithStatus", tasksWithStatus);
        model.addAttribute("site", site);
        model.addAttribute("date", today);
        model.addAttribute("filter", filter);
        return "tasks/list";
    }

    @GetMapping("/tasks/new")
    public String newTaskForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        ScheduledTask task = new ScheduledTask();
        task.setSite(site);
        model.addAttribute("task", task);
        model.addAttribute("site", site);
        model.addAttribute("users", site != null ? userService.findByOrganization(user.getOrganization().getId()) : new ArrayList<>());
        return "tasks/form";
    }

    @PostMapping("/tasks")
    public String saveTask(Principal principal, @ModelAttribute ScheduledTask task,
                           @RequestParam(required = false) Long assignedToId,
                           RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            task.setSite(site);
            task.setAssignedTo(assignedToId != null ? userService.findById(assignedToId).orElse(null) : null);
            scheduledTaskService.save(task);
            redirectAttributes.addFlashAttribute("success", "Task created successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskForm(Principal principal, @PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return scheduledTaskService.findById(id)
                .map(task -> {
                    model.addAttribute("task", task);
                    model.addAttribute("site", task.getSite());
                    model.addAttribute("users", user.getOrganization() != null
                            ? userService.findByOrganization(user.getOrganization().getId())
                            : new ArrayList<>());
                    return "tasks/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Task not found");
                    return "redirect:/tasks";
                });
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(Principal principal, @PathVariable Long id,
                             @ModelAttribute ScheduledTask taskForm,
                             @RequestParam(required = false) Long assignedToId,
                             RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        return scheduledTaskService.findById(id)
                .map(existing -> {
                    existing.setTitle(taskForm.getTitle());
                    existing.setDescription(taskForm.getDescription());
                    existing.setFrequency(taskForm.getFrequency());
                    existing.setPriority(taskForm.getPriority());
                    existing.setDueTime(taskForm.getDueTime());
                    existing.setCategory(taskForm.getCategory());
                    existing.setActive(taskForm.isActive());
                    existing.setAssignedTo(assignedToId != null ? userService.findById(assignedToId).orElse(null) : null);
                    existing.setReminderMinutesBefore(taskForm.getReminderMinutesBefore());
                    existing.setEscalationEnabled(taskForm.isEscalationEnabled());
                    scheduledTaskService.save(existing);
                    redirectAttributes.addFlashAttribute("success", "Task updated successfully");
                    return "redirect:/tasks";
                })
                .orElse("redirect:/tasks");
    }

    @PostMapping("/tasks/{id}/complete")
    public String completeTask(Principal principal,
                               @PathVariable Long id,
                               @RequestParam String pin,
                               @RequestParam(required = false) String notes,
                               RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        LocalDate today = LocalDate.now();
        try {
            taskCompletionService.completeTask(id, user.getId(), pin, notes, today);
            redirectAttributes.addFlashAttribute("success", "Task completed successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(Principal principal, @PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        scheduledTaskService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Task deleted");
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/corrective-actions")
    public String listCorrectiveActions(Principal principal, Model model,
                                        @RequestParam(required = false) String status) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<CorrectiveAction> actions = site != null
                ? correctiveActionService.findBySite(site.getId())
                : new ArrayList<>();
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            try {
                CorrectiveAction.Status statusEnum = CorrectiveAction.Status.valueOf(status);
                actions = actions.stream()
                        .filter(a -> statusEnum.equals(a.getStatus()))
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {}
        }
        model.addAttribute("correctiveActions", actions);
        model.addAttribute("site", site);
        model.addAttribute("statusFilter", status);
        return "tasks/corrective-actions";
    }

    @GetMapping("/tasks/corrective-actions/new")
    public String newCorrectiveActionForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        CorrectiveAction action = new CorrectiveAction();
        action.setSite(site);
        action.setCreatedBy(user);
        model.addAttribute("correctiveAction", action);
        model.addAttribute("site", site);
        model.addAttribute("users", user.getOrganization() != null
                ? userService.findByOrganization(user.getOrganization().getId())
                : new ArrayList<>());
        return "tasks/corrective-action-form";
    }

    @PostMapping("/tasks/corrective-actions")
    public String saveCorrectiveAction(Principal principal,
                                       @ModelAttribute CorrectiveAction action,
                                       @RequestParam(required = false) Long assignedToId,
                                       RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            action.setSite(site);
            action.setCreatedBy(user);
            action.setAssignedTo(assignedToId != null ? userService.findById(assignedToId).orElse(null) : null);
            correctiveActionService.save(action);
            redirectAttributes.addFlashAttribute("success", "Corrective action created");
        }
        return "redirect:/tasks/corrective-actions";
    }

    @GetMapping("/tasks/corrective-actions/{id}")
    public String viewCorrectiveAction(Principal principal, @PathVariable Long id,
                                       Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return correctiveActionService.findById(id)
                .map(action -> {
                    model.addAttribute("correctiveAction", action);
                    return "tasks/corrective-action-detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Corrective action not found");
                    return "redirect:/tasks/corrective-actions";
                });
    }

    @PostMapping("/tasks/corrective-actions/{id}/resolve")
    public String resolveCorrectiveAction(Principal principal,
                                          @PathVariable Long id,
                                          @RequestParam String resolution,
                                          RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        try {
            correctiveActionService.resolve(id, resolution);
            redirectAttributes.addFlashAttribute("success", "Corrective action resolved");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tasks/corrective-actions";
    }
}

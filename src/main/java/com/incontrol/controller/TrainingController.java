package com.incontrol.controller;

import com.incontrol.model.TrainingModule;
import com.incontrol.model.TrainingRecord;
import com.incontrol.model.User;
import com.incontrol.service.NotificationService;
import com.incontrol.service.TrainingService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class TrainingController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final TrainingService trainingService;

    @Autowired
    public TrainingController(UserService userService,
                              NotificationService notificationService,
                              TrainingService trainingService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.trainingService = trainingService;
    }

    private void addCommonModelAttributes(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("organization", user.getOrganization());
            model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        }
    }

    @GetMapping("/training")
    public String listTraining(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Long orgId = user.getOrganization() != null ? user.getOrganization().getId() : null;
        List<TrainingModule> modules = orgId != null ? trainingService.findModulesByOrg(orgId) : List.of();
        model.addAttribute("modules", modules);
        return "training/list";
    }

    @GetMapping("/training/new")
    public String newTrainingForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        TrainingModule module = new TrainingModule();
        module.setOrganization(user.getOrganization());
        model.addAttribute("module", module);
        return "training/form";
    }

    @PostMapping("/training")
    public String saveTraining(Principal principal, @ModelAttribute TrainingModule module, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        if (module.getOrganization() == null && user.getOrganization() != null) {
            module.setOrganization(user.getOrganization());
        }
        trainingService.saveModule(module);
        redirectAttributes.addFlashAttribute("success", "Training module saved successfully");
        return "redirect:/training";
    }

    @GetMapping("/training/{id}")
    public String viewTraining(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return trainingService.findModuleById(id)
                .map(module -> {
                    model.addAttribute("module", module);
                    model.addAttribute("questions", module.getQuestions());
                    return "training/detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Training module not found");
                    return "redirect:/training";
                });
    }

    @PostMapping("/training/{id}/quiz")
    public String submitQuiz(Principal principal,
                            @PathVariable Long id,
                            @RequestParam(required = false) Map<String, String> params,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Map<Long, String> answers = new HashMap<>();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey().startsWith("q_")) {
                    try {
                        Long questionId = Long.parseLong(entry.getKey().substring(2));
                        answers.put(questionId, entry.getValue());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        try {
            trainingService.submitQuiz(id, user.getId(), answers);
            redirectAttributes.addFlashAttribute("success", "Quiz submitted");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/training/" + id + "?result";
    }

    @GetMapping("/training/records")
    public String trainingRecords(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        List<TrainingRecord> records = trainingService.getRecordsByUser(user.getId());
        model.addAttribute("records", records);
        return "training/records";
    }
}

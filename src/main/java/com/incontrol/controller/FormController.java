package com.incontrol.controller;

import com.incontrol.model.FormSubmission;
import com.incontrol.model.FormTemplate;
import com.incontrol.model.User;
import com.incontrol.service.FormService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FormController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final FormService formService;
    private final SiteService siteService;

    @Autowired
    public FormController(UserService userService,
                          NotificationService notificationService,
                          FormService formService,
                          SiteService siteService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.formService = formService;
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

    private Long getCurrentSiteId(User user) {
        if (user.getSite() != null) return user.getSite().getId();
        if (user.getOrganization() != null) {
            var sites = siteService.findByOrganization(user.getOrganization().getId());
            return sites.isEmpty() ? null : sites.get(0).getId();
        }
        return null;
    }

    @GetMapping("/forms")
    public String listForms(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Long siteId = getCurrentSiteId(user);
        List<FormTemplate> templates = siteId != null ? formService.findTemplatesBySite(siteId) : List.of();
        model.addAttribute("templates", templates);
        return "forms/list";
    }

    @GetMapping("/forms/builder")
    public String formBuilder(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        model.addAttribute("template", null);
        return "forms/builder";
    }

    @GetMapping("/forms/builder/{id}")
    public String formBuilderWithTemplate(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return formService.findTemplateById(id)
                .map(template -> {
                    model.addAttribute("template", template);
                    return "forms/builder";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Form template not found");
                    return "redirect:/forms";
                });
    }

    @PostMapping("/api/forms/templates")
    @ResponseBody
    public ResponseEntity<?> saveFormTemplate(@RequestBody FormTemplate template, Principal principal) {
        User user = userService.getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        Long siteId = getCurrentSiteId(user);
        if (siteId != null && template.getSite() == null) {
            siteService.findById(siteId).ifPresent(template::setSite);
        }
        template.setCreatedBy(user);
        FormTemplate saved = formService.saveTemplate(template);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/forms/{id}/fill")
    public String fillForm(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return formService.findTemplateById(id)
                .map(template -> {
                    model.addAttribute("template", template);
                    model.addAttribute("fields", template.getFields());
                    return "forms/fill";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Form not found");
                    return "redirect:/forms";
                });
    }

    @PostMapping("/forms/{id}/submit")
    public String submitForm(Principal principal,
                             @PathVariable Long id,
                             @RequestParam String pin,
                             @RequestParam(required = false) Map<String, String> params,
                             RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Map<Long, String> fieldValues = new HashMap<>();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey().startsWith("field_") && !"pin".equals(entry.getKey())) {
                    try {
                        Long fieldId = Long.parseLong(entry.getKey().substring(6));
                        fieldValues.put(fieldId, entry.getValue());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        try {
            formService.submitForm(id, user, pin, fieldValues);
            redirectAttributes.addFlashAttribute("success", "Form submitted successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/forms";
    }

    @GetMapping("/forms/{id}/submissions")
    public String listSubmissions(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return formService.findTemplateById(id)
                .map(template -> {
                    List<FormSubmission> submissions = formService.findSubmissionsByTemplate(id);
                    model.addAttribute("template", template);
                    model.addAttribute("submissions", submissions);
                    return "forms/submissions";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Form not found");
                    return "redirect:/forms";
                });
    }

    @PostMapping("/forms/{id}/delete")
    public String deleteForm(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        formService.deleteTemplate(id);
        redirectAttributes.addFlashAttribute("success", "Form template deleted");
        return "redirect:/forms";
    }

    @GetMapping("/forms/submissions/{id}")
    public String viewSubmission(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return formService.findSubmissionById(id)
                .map(submission -> {
                    model.addAttribute("submission", submission);
                    model.addAttribute("template", submission.getFormTemplate());
                    return "forms/submission-detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Submission not found");
                    return "redirect:/forms";
                });
    }
}

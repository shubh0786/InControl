package com.incontrol.controller;

import com.incontrol.model.User;
import com.incontrol.service.NotificationService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class ReportController {

    private final UserService userService;
    private final NotificationService notificationService;

    @Autowired
    public ReportController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    private void addCommonModelAttributes(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("organization", user.getOrganization());
            model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        }
    }

    @GetMapping("/reports")
    public String reportsIndex(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        return "reports/index";
    }

    @GetMapping("/reports/compliance")
    public String complianceReport(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        return "reports/compliance";
    }

    @GetMapping("/reports/tasks")
    public String taskReport(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        return "reports/tasks";
    }

    @GetMapping("/reports/temperature")
    public String temperatureReport(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        return "reports/temperature";
    }

    @GetMapping("/reports/audit")
    public String auditReport(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        return "reports/audit";
    }
}

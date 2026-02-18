package com.incontrol.controller;

import com.incontrol.model.Site;
import com.incontrol.model.User;
import com.incontrol.service.ActivityLogService;
import com.incontrol.service.DashboardService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final DashboardService dashboardService;
    private final SiteService siteService;
    private final ActivityLogService activityLogService;

    @Autowired
    public DashboardController(UserService userService,
                               NotificationService notificationService,
                               DashboardService dashboardService,
                               SiteService siteService,
                               ActivityLogService activityLogService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.dashboardService = dashboardService;
        this.siteService = siteService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("organization", user.getOrganization());
        model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));

        Site site = user.getSite();
        if (site == null && user.getOrganization() != null) {
            List<Site> sites = siteService.findByOrganization(user.getOrganization().getId());
            site = sites.isEmpty() ? null : sites.get(0);
        }

        if (site != null) {
            Long siteId = site.getId();
            Map<String, Object> stats = dashboardService.getDashboardStats(siteId);
            int complianceScore = dashboardService.getComplianceScore(siteId);
            Map<String, List<Object>> weeklyData = dashboardService.getWeeklyTaskData(siteId);
            List<?> recentActivity = activityLogService.getRecentActivity(user.getOrganization().getId());

            model.addAttribute("site", site);
            model.addAttribute("stats", stats);
            model.addAttribute("weeklyData", weeklyData);
            model.addAttribute("complianceScore", complianceScore);
            model.addAttribute("recentActivity", recentActivity);
        }

        return "dashboard";
    }

    @GetMapping("/api/dashboard/stats/{siteId}")
    @ResponseBody
    public Map<String, Object> getDashboardStatsApi(@PathVariable Long siteId) {
        return dashboardService.getDashboardStats(siteId);
    }
}

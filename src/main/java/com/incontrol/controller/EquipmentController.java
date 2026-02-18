package com.incontrol.controller;

import com.incontrol.model.Equipment;
import com.incontrol.model.Site;
import com.incontrol.model.TemperatureReading;
import com.incontrol.model.User;
import com.incontrol.service.EquipmentService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class EquipmentController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final EquipmentService equipmentService;
    private final SiteService siteService;

    @Autowired
    public EquipmentController(UserService userService,
                               NotificationService notificationService,
                               EquipmentService equipmentService,
                               SiteService siteService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.equipmentService = equipmentService;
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

    @GetMapping("/equipment")
    public String listEquipment(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<Equipment> equipment = site != null ? equipmentService.findBySite(site.getId()) : List.of();
        model.addAttribute("equipment", equipment);
        model.addAttribute("site", site);
        return "equipment/list";
    }

    @GetMapping("/equipment/new")
    public String newEquipmentForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        Equipment equipment = new Equipment();
        equipment.setSite(site);
        model.addAttribute("equipment", equipment);
        model.addAttribute("site", site);
        return "equipment/form";
    }

    @PostMapping("/equipment")
    public String saveEquipment(Principal principal, @ModelAttribute Equipment equipment, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            equipment.setSite(site);
            equipmentService.save(equipment);
            redirectAttributes.addFlashAttribute("success", "Equipment saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/equipment";
    }

    @GetMapping("/equipment/{id}")
    public String viewEquipment(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return equipmentService.findById(id)
                .map(equipment -> {
                    List<TemperatureReading> readings = equipmentService.getReadings(id);
                    model.addAttribute("equipment", equipment);
                    model.addAttribute("readings", readings);
                    return "equipment/detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Equipment not found");
                    return "redirect:/equipment";
                });
    }

    @GetMapping("/equipment/{id}/edit")
    public String editEquipmentForm(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return equipmentService.findById(id)
                .map(equipment -> {
                    model.addAttribute("equipment", equipment);
                    model.addAttribute("site", equipment.getSite());
                    return "equipment/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Equipment not found");
                    return "redirect:/equipment";
                });
    }

    @PostMapping("/equipment/{id}")
    public String updateEquipment(Principal principal, @PathVariable Long id, @ModelAttribute Equipment equipmentForm, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        return equipmentService.findById(id)
                .map(existing -> {
                    existing.setName(equipmentForm.getName());
                    existing.setType(equipmentForm.getType());
                    existing.setBrand(equipmentForm.getBrand());
                    existing.setModel(equipmentForm.getModel());
                    existing.setSerialNumber(equipmentForm.getSerialNumber());
                    existing.setLocation(equipmentForm.getLocation());
                    existing.setMinTemp(equipmentForm.getMinTemp());
                    existing.setMaxTemp(equipmentForm.getMaxTemp());
                    existing.setLastMaintenanceDate(equipmentForm.getLastMaintenanceDate());
                    existing.setNextMaintenanceDate(equipmentForm.getNextMaintenanceDate());
                    existing.setMaintenanceNotes(equipmentForm.getMaintenanceNotes());
                    existing.setActive(equipmentForm.isActive());
                    existing.setMonitoringEnabled(equipmentForm.isMonitoringEnabled());
                    equipmentService.save(existing);
                    redirectAttributes.addFlashAttribute("success", "Equipment updated successfully");
                    return "redirect:/equipment/" + id;
                })
                .orElse("redirect:/equipment");
    }

    @PostMapping("/equipment/{id}/temperature")
    public String recordTemperature(Principal principal,
                                    @PathVariable Long id,
                                    @RequestParam Double temperature,
                                    @RequestParam(required = false) String notes,
                                    RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        try {
            equipmentService.recordTemperature(id, temperature, user, notes);
            redirectAttributes.addFlashAttribute("success", "Temperature recorded");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/equipment/" + id;
    }

    @PostMapping("/equipment/{id}/delete")
    public String deleteEquipment(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        equipmentService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Equipment deleted");
        return "redirect:/equipment";
    }

    @GetMapping("/equipment/monitoring")
    public String monitoringDashboard(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<Equipment> equipment = site != null ? equipmentService.findBySite(site.getId()) : List.of();
        List<Equipment> equipmentWithAlerts = site != null ? equipmentService.getEquipmentWithAlerts(site.getId()) : List.of();
        model.addAttribute("equipment", equipment);
        model.addAttribute("equipmentWithAlerts", equipmentWithAlerts);
        model.addAttribute("site", site);
        return "equipment/monitoring";
    }

    @GetMapping("/api/equipment/{id}/readings")
    @ResponseBody
    public List<TemperatureReading> getReadingsApi(@PathVariable Long id) {
        return equipmentService.getReadings(id);
    }
}

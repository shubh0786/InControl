package com.incontrol.controller;

import com.incontrol.model.Site;
import com.incontrol.model.Supplier;
import com.incontrol.model.User;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.SupplierService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class SupplierController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final SupplierService supplierService;
    private final SiteService siteService;

    @Autowired
    public SupplierController(UserService userService,
                              NotificationService notificationService,
                              SupplierService supplierService,
                              SiteService siteService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.supplierService = supplierService;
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

    @GetMapping("/suppliers")
    public String listSuppliers(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<Supplier> suppliers = site != null ? supplierService.findBySite(site.getId()) : List.of();
        model.addAttribute("suppliers", suppliers);
        model.addAttribute("site", site);
        return "suppliers/list";
    }

    @GetMapping("/suppliers/new")
    public String newSupplierForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        Supplier supplier = new Supplier();
        supplier.setSite(site);
        model.addAttribute("supplier", supplier);
        model.addAttribute("site", site);
        return "suppliers/form";
    }

    @PostMapping("/suppliers")
    public String saveSupplier(Principal principal, @ModelAttribute Supplier supplier, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            supplier.setSite(site);
            supplierService.save(supplier);
            redirectAttributes.addFlashAttribute("success", "Supplier saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/suppliers";
    }

    @GetMapping("/suppliers/{id}/edit")
    public String editSupplierForm(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return supplierService.findById(id)
                .map(supplier -> {
                    model.addAttribute("supplier", supplier);
                    model.addAttribute("site", supplier.getSite());
                    return "suppliers/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Supplier not found");
                    return "redirect:/suppliers";
                });
    }

    @PostMapping("/suppliers/{id}")
    public String updateSupplier(Principal principal, @PathVariable Long id, @ModelAttribute Supplier supplierForm, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        return supplierService.findById(id)
                .map(existing -> {
                    existing.setName(supplierForm.getName());
                    existing.setContactPerson(supplierForm.getContactPerson());
                    existing.setEmail(supplierForm.getEmail());
                    existing.setPhone(supplierForm.getPhone());
                    existing.setAddress(supplierForm.getAddress());
                    existing.setCategory(supplierForm.getCategory());
                    existing.setNotes(supplierForm.getNotes());
                    existing.setCertifications(supplierForm.getCertifications());
                    existing.setActive(supplierForm.isActive());
                    supplierService.save(existing);
                    redirectAttributes.addFlashAttribute("success", "Supplier updated successfully");
                    return "redirect:/suppliers";
                })
                .orElse("redirect:/suppliers");
    }

    @PostMapping("/suppliers/{id}/delete")
    public String deleteSupplier(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        supplierService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Supplier deleted");
        return "redirect:/suppliers";
    }
}

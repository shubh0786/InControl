package com.incontrol.controller;

import com.incontrol.model.Organization;
import com.incontrol.model.Role;
import com.incontrol.model.Site;
import com.incontrol.model.User;
import com.incontrol.repository.OrganizationRepository;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class AdminController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final SiteService siteService;
    private final OrganizationRepository organizationRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public AdminController(UserService userService,
                           NotificationService notificationService,
                           SiteService siteService,
                           OrganizationRepository organizationRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.siteService = siteService;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private void addCommonModelAttributes(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("organization", user.getOrganization());
            model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        }
    }

    @GetMapping("/admin/users")
    public String listUsers(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Long orgId = user.getOrganization() != null ? user.getOrganization().getId() : null;
        List<User> users = orgId != null ? userService.findByOrganization(orgId) : List.of();
        model.addAttribute("users", users);
        return "admin/users";
    }

    @GetMapping("/admin/users/new")
    public String newUserForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        User newUser = new User();
        newUser.setOrganization(user.getOrganization());
        List<Site> sites = user.getOrganization() != null ? siteService.findByOrganization(user.getOrganization().getId()) : List.of();
        model.addAttribute("userForm", newUser);
        model.addAttribute("sites", sites);
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @PostMapping("/admin/users")
    public String createUser(Principal principal,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam String firstName,
                             @RequestParam String lastName,
                             @RequestParam Role role,
                             @RequestParam(required = false) Long siteId,
                             RedirectAttributes redirectAttributes) {
        User adminUser = userService.getCurrentUser(principal);
        if (adminUser == null) return "redirect:/login";

        if (userService.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Email already exists");
            return "redirect:/admin/users/new";
        }

        Organization org = adminUser.getOrganization();
        Site site = siteId != null ? siteService.findById(siteId).orElse(null) : null;
        User newUser = userService.createStaffUser(email, password, firstName, lastName, role, org, site);
        redirectAttributes.addFlashAttribute("success", "User created: " + newUser.getEmail());
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/users/{id}/edit")
    public String editUserForm(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return userService.findById(id)
                .map(editUser -> {
                    List<Site> sites = user.getOrganization() != null ? siteService.findByOrganization(user.getOrganization().getId()) : List.of();
                    model.addAttribute("userForm", editUser);
                    model.addAttribute("sites", sites);
                    model.addAttribute("roles", Role.values());
                    return "admin/user-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "User not found");
                    return "redirect:/admin/users";
                });
    }

    @PostMapping("/admin/users/{id}")
    public String updateUser(Principal principal,
                             @PathVariable Long id,
                             @RequestParam String firstName,
                             @RequestParam String lastName,
                             @RequestParam String email,
                             @RequestParam Role role,
                             @RequestParam(required = false) Long siteId,
                             @RequestParam(required = false) String password,
                             RedirectAttributes redirectAttributes) {
        User adminUser = userService.getCurrentUser(principal);
        if (adminUser == null) return "redirect:/login";

        return userService.findById(id)
                .map(existing -> {
                    existing.setFirstName(firstName);
                    existing.setLastName(lastName);
                    existing.setEmail(email);
                    existing.setRole(role);
                    if (password != null && !password.isBlank()) {
                        existing.setPassword(passwordEncoder.encode(password));
                    }
                    Site site = siteId != null ? siteService.findById(siteId).orElse(null) : null;
                    existing.setSite(site);
                    userService.saveUser(existing);
                    redirectAttributes.addFlashAttribute("success", "User updated");
                    return "redirect:/admin/users";
                })
                .orElse("redirect:/admin/users");
    }

    @GetMapping("/admin/sites")
    public String listSites(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Long orgId = user.getOrganization() != null ? user.getOrganization().getId() : null;
        List<Site> sites = orgId != null ? siteService.findByOrganization(orgId) : List.of();
        model.addAttribute("sites", sites);
        return "admin/sites";
    }

    @GetMapping("/admin/sites/new")
    public String newSiteForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = new Site();
        site.setOrganization(user.getOrganization());
        model.addAttribute("siteForm", site);
        return "admin/site-form";
    }

    @PostMapping("/admin/sites")
    public String createSite(Principal principal, @ModelAttribute Site siteForm, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        if (user.getOrganization() != null) {
            siteForm.setOrganization(user.getOrganization());
            siteService.save(siteForm);
            redirectAttributes.addFlashAttribute("success", "Site created");
        }
        return "redirect:/admin/sites";
    }

    @GetMapping("/admin/sites/{id}/edit")
    public String editSiteForm(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        return siteService.findById(id)
                .map(site -> {
                    model.addAttribute("siteForm", site);
                    return "admin/site-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Site not found");
                    return "redirect:/admin/sites";
                });
    }

    @PostMapping("/admin/sites/{id}")
    public String updateSite(Principal principal, @PathVariable Long id, @ModelAttribute Site siteForm, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        return siteService.findById(id)
                .map(existing -> {
                    existing.setName(siteForm.getName());
                    existing.setAddress(siteForm.getAddress());
                    existing.setPhone(siteForm.getPhone());
                    existing.setType(siteForm.getType());
                    existing.setActive(siteForm.isActive());
                    siteService.save(existing);
                    redirectAttributes.addFlashAttribute("success", "Site updated");
                    return "redirect:/admin/sites";
                })
                .orElse("redirect:/admin/sites");
    }

    @GetMapping("/admin/settings")
    public String orgSettings(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Organization org = user.getOrganization();
        model.addAttribute("organization", org);
        return "admin/settings";
    }

    @PostMapping("/admin/settings")
    public String updateOrgSettings(Principal principal,
                                   @RequestParam String name,
                                   @RequestParam(required = false) String industry,
                                   @RequestParam(required = false) String phone,
                                   @RequestParam(required = false) String email,
                                   @RequestParam(required = false) String address,
                                   RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Organization org = user.getOrganization();
        if (org != null) {
            org.setName(name);
            org.setIndustry(industry);
            org.setPhone(phone);
            org.setEmail(email);
            org.setAddress(address);
            organizationRepository.save(org);
            redirectAttributes.addFlashAttribute("success", "Settings updated");
        }
        return "redirect:/admin/settings";
    }
}

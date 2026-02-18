package com.incontrol.controller;

import com.incontrol.dto.RegisterForm;
import com.incontrol.model.User;
import com.incontrol.service.NotificationService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.security.Principal;

@Controller
public class AuthController {

    private final UserService userService;
    private final NotificationService notificationService;

    @Autowired
    public AuthController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        if (userService.findByEmail(form.getEmail()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Email already registered");
            return "redirect:/register";
        }
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.registerForm", "Passwords do not match");
            return "register";
        }
        String orgName = form.getOrganizationName() != null ? form.getOrganizationName() : "";
        String industry = form.getIndustry() != null ? form.getIndustry() : "";
        userService.registerUser(form.getEmail(), form.getPassword(), form.getFirstName(), form.getLastName(), orgName, industry);
        redirectAttributes.addFlashAttribute("success", "Registration successful. Please log in.");
        return "redirect:/login?registered";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("organization", user.getOrganization());
        model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            Principal principal,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam(required = false) String phone,
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) {
            return "redirect:/login";
        }
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setEmail(email);
        userService.saveUser(user);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
        return "redirect:/profile?updated";
    }

    @PostMapping("/profile/pin")
    public String updatePin(
            Principal principal,
            @RequestParam String pin,
            RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) {
            return "redirect:/login";
        }
        if (pin == null || pin.length() != 4 || !pin.matches("\\d{4}")) {
            redirectAttributes.addFlashAttribute("error", "PIN must be 4 digits");
            return "redirect:/profile";
        }
        userService.updatePin(user.getId(), pin);
        redirectAttributes.addFlashAttribute("success", "PIN updated successfully");
        return "redirect:/profile?pinUpdated";
    }
}

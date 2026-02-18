package com.incontrol.controller;

import com.incontrol.model.Message;
import com.incontrol.model.User;
import com.incontrol.service.MessageService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class MessageController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final MessageService messageService;

    @Autowired
    public MessageController(UserService userService,
                             NotificationService notificationService,
                             MessageService messageService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.messageService = messageService;
    }

    private void addCommonModelAttributes(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("organization", user.getOrganization());
            model.addAttribute("unreadNotificationCount", notificationService.countUnread(user.getId()));
        }
    }

    @GetMapping("/messages")
    public String inbox(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        List<Message> messages = messageService.getInbox(user.getId());
        model.addAttribute("messages", messages);
        return "messages/inbox";
    }

    @GetMapping("/messages/new")
    public String composeForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);
        model.addAttribute("broadcast", false);
        model.addAttribute("message", new Message());
        Long orgId = user.getOrganization() != null ? user.getOrganization().getId() : null;
        List<User> users = orgId != null ? userService.findByOrganization(orgId) : List.of();
        model.addAttribute("users", users);
        return "messages/compose";
    }

    @GetMapping("/messages/compose")
    public String composeAlias(Principal principal, Model model) {
        return composeForm(principal, model);
    }

    @GetMapping("/messages/broadcast")
    public String broadcastForm(Principal principal, Model model, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        if (user.getRole() != com.incontrol.model.Role.ADMIN) {
            redirectAttributes.addFlashAttribute("error", "Only admins can broadcast messages");
            return "redirect:/messages";
        }
        addCommonModelAttributes(principal, model);
        model.addAttribute("broadcast", true);
        model.addAttribute("message", new Message());
        return "messages/compose";
    }

    @PostMapping("/messages")
    public String sendMessage(Principal principal,
                              @RequestParam Long recipientId,
                              @RequestParam String subject,
                              @RequestParam String content,
                              RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        User recipient = userService.findById(recipientId).orElse(null);
        if (recipient == null) {
            redirectAttributes.addFlashAttribute("error", "Recipient not found");
            return "redirect:/messages/new";
        }

        Message message = new Message();
        message.setSubject(subject);
        message.setContent(content);
        message.setMessageType(Message.MessageType.DIRECT);
        message.setSender(user);
        message.setRecipient(recipient);
        messageService.send(message);
        redirectAttributes.addFlashAttribute("success", "Message sent");
        return "redirect:/messages";
    }

    @PostMapping("/messages/broadcast")
    public String broadcast(Principal principal,
                           @RequestParam String subject,
                           @RequestParam String content,
                           RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        if (user.getOrganization() == null) {
            redirectAttributes.addFlashAttribute("error", "No organization");
            return "redirect:/messages";
        }

        messageService.broadcast(subject, content, user, user.getOrganization());
        redirectAttributes.addFlashAttribute("success", "Announcement sent");
        return "redirect:/messages";
    }

    @PostMapping("/messages/{id}/read")
    public String markAsRead(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        messageService.markAsRead(id);
        return "redirect:/messages";
    }

    @GetMapping("/api/notifications/unread")
    @ResponseBody
    public List<com.incontrol.model.Notification> getUnreadNotifications(Principal principal) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return List.of();
        return notificationService.getUnread(user.getId());
    }
}

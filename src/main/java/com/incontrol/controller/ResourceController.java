package com.incontrol.controller;

import com.incontrol.model.Resource;
import com.incontrol.model.Site;
import com.incontrol.model.User;
import com.incontrol.service.NotificationService;
import com.incontrol.service.ResourceService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class ResourceController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final ResourceService resourceService;
    private final SiteService siteService;

    private static final String UPLOAD_DIR = "uploads";

    @Autowired
    public ResourceController(UserService userService,
                              NotificationService notificationService,
                              ResourceService resourceService,
                              SiteService siteService) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.resourceService = resourceService;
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

    @GetMapping("/resources")
    public String listResources(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<Resource> resources = site != null ? resourceService.findBySite(site.getId()) : List.of();
        model.addAttribute("resources", resources);
        model.addAttribute("site", site);
        return "suppliers/resources";
    }

    @GetMapping("/resources/new")
    public String newResourceForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        Resource resource = new Resource();
        resource.setSite(site);
        model.addAttribute("resource", resource);
        model.addAttribute("site", site);
        return "suppliers/resource-form";
    }

    @PostMapping("/resources")
    public String saveResource(Principal principal,
                              @RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) String category,
                              @RequestParam("file") MultipartFile file,
                              RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site == null) {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
            return "redirect:/resources";
        }

        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "File is required");
            return "redirect:/resources/new";
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String originalFilename = file.getOriginalFilename();
            String storedFilename = UUID.randomUUID().toString() + "_" + (originalFilename != null ? originalFilename : "file");
            Path filePath = uploadPath.resolve(storedFilename);
            file.transferTo(filePath.toFile());

            Resource resource = new Resource();
            resource.setName(name);
            resource.setDescription(description);
            resource.setCategory(category);
            resource.setSite(site);
            resource.setUploadedBy(user);
            resource.setFileName(originalFilename);
            resource.setFilePath(filePath.toString());
            resource.setContentType(file.getContentType());
            resource.setFileSize(file.getSize());

            resourceService.save(resource);
            redirectAttributes.addFlashAttribute("success", "Resource uploaded successfully");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save file: " + e.getMessage());
        }
        return "redirect:/resources";
    }

    @GetMapping("/resources/{id}/download")
    public ResponseEntity<?> downloadResource(Principal principal, @PathVariable Long id) {
        if (userService.getCurrentUser(principal) == null) {
            return ResponseEntity.status(401).build();
        }
        java.util.Optional<Resource> optRes = resourceService.findById(id);
        if (!optRes.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Resource res = optRes.get();
        Path path = Paths.get(res.getFilePath());
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        FileSystemResource fileResource = new FileSystemResource(path.toFile());
        String contentType = res.getContentType() != null ? res.getContentType() : "application/octet-stream";
        String fileName = res.getFileName() != null ? res.getFileName() : "download";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(fileResource);
    }

    @PostMapping("/resources/{id}/delete")
    public String deleteResource(Principal principal, @PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";
        resourceService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Resource deleted");
        return "redirect:/resources";
    }
}

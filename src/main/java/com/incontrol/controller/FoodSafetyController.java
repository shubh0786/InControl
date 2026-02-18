package com.incontrol.controller;

import com.incontrol.model.*;
import com.incontrol.repository.UserRepository;
import com.incontrol.service.FoodSafetyService;
import com.incontrol.service.NotificationService;
import com.incontrol.service.SiteService;
import com.incontrol.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/food-safety")
public class FoodSafetyController {

    private final UserService userService;
    private final NotificationService notificationService;
    private final SiteService siteService;
    private final FoodSafetyService foodSafetyService;
    private final UserRepository userRepository;

    @Autowired
    public FoodSafetyController(UserService userService,
                                NotificationService notificationService,
                                SiteService siteService,
                                FoodSafetyService foodSafetyService,
                                UserRepository userRepository) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.siteService = siteService;
        this.foodSafetyService = foodSafetyService;
        this.userRepository = userRepository;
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

    // PROVING
    @GetMapping("/proving")
    public String listProvingRecords(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<ProvingRecord> provingRecords = site != null ? foodSafetyService.findProvingRecordsBySite(site.getId()) : List.of();
        model.addAttribute("provingRecords", provingRecords);
        model.addAttribute("site", site);
        return "food-safety/proving-list";
    }

    @GetMapping("/proving/new")
    public String newProvingForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        ProvingRecord provingRecord = new ProvingRecord();
        provingRecord.setSite(site);
        model.addAttribute("provingRecord", provingRecord);
        model.addAttribute("site", site);
        return "food-safety/proving-form";
    }

    @PostMapping("/proving")
    public String saveProvingRecord(Principal principal, @ModelAttribute ProvingRecord provingRecord,
                                   RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            provingRecord.setSite(site);
            provingRecord.setRecordedBy(user);
            foodSafetyService.saveProvingRecord(provingRecord);
            redirectAttributes.addFlashAttribute("success", "Proving record saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/proving";
    }

    // COOLING
    @GetMapping("/cooling")
    public String listCoolingLogs(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<CoolingLog> coolingLogs = site != null ? foodSafetyService.findCoolingLogsBySite(site.getId()) : List.of();
        model.addAttribute("coolingLogs", coolingLogs);
        model.addAttribute("site", site);
        return "food-safety/cooling-list";
    }

    @GetMapping("/cooling/new")
    public String newCoolingForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        CoolingLog coolingLog = new CoolingLog();
        coolingLog.setSite(site);
        model.addAttribute("coolingLog", coolingLog);
        model.addAttribute("site", site);
        return "food-safety/cooling-form";
    }

    @PostMapping("/cooling")
    public String saveCoolingLog(Principal principal, @ModelAttribute CoolingLog coolingLog,
                                RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            coolingLog.setSite(site);
            coolingLog.setRecordedBy(user);
            coolingLog.setPassed(foodSafetyService.validateCooling(coolingLog));
            foodSafetyService.saveCoolingLog(coolingLog);
            redirectAttributes.addFlashAttribute("success", "Cooling log saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/cooling";
    }

    // RECEIVED GOODS
    @GetMapping("/received-goods")
    public String listReceivedGoods(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<ReceivedGoods> receivedGoodsList = site != null ? foodSafetyService.findReceivedGoodsBySite(site.getId()) : List.of();
        model.addAttribute("receivedGoodsList", receivedGoodsList);
        model.addAttribute("site", site);
        return "food-safety/received-goods-list";
    }

    @GetMapping("/received-goods/new")
    public String newReceivedGoodsForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        ReceivedGoods receivedGoods = new ReceivedGoods();
        receivedGoods.setSite(site);
        model.addAttribute("receivedGoods", receivedGoods);
        model.addAttribute("site", site);
        return "food-safety/received-goods-form";
    }

    @PostMapping("/received-goods")
    public String saveReceivedGoods(Principal principal, @ModelAttribute ReceivedGoods receivedGoods,
                                  RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            receivedGoods.setSite(site);
            receivedGoods.setRecordedBy(user);
            foodSafetyService.saveReceivedGoods(receivedGoods);
            redirectAttributes.addFlashAttribute("success", "Received goods record saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/received-goods";
    }

    // SICKNESS
    @GetMapping("/sickness")
    public String listSicknessLogs(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<SicknessLog> sicknessLogs = site != null ? foodSafetyService.findSicknessLogsBySite(site.getId()) : List.of();
        model.addAttribute("sicknessLogs", sicknessLogs);
        model.addAttribute("site", site);
        return "food-safety/sickness-list";
    }

    @GetMapping("/sickness/new")
    public String newSicknessForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<User> staffMembers = user.getOrganization() != null
                ? userRepository.findByOrganizationId(user.getOrganization().getId())
                : List.of();
        SicknessLog sicknessLog = new SicknessLog();
        sicknessLog.setSite(site);
        model.addAttribute("sicknessLog", sicknessLog);
        model.addAttribute("staffMembers", staffMembers);
        model.addAttribute("site", site);
        return "food-safety/sickness-form";
    }

    @PostMapping("/sickness")
    public String saveSicknessLog(Principal principal, @ModelAttribute SicknessLog sicknessLog,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            sicknessLog.setSite(site);
            sicknessLog.setRecordedBy(user);
            foodSafetyService.saveSicknessLog(sicknessLog);
            redirectAttributes.addFlashAttribute("success", "Sickness log saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/sickness";
    }

    // COMPLAINTS
    @GetMapping("/complaints")
    public String listComplaints(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<CustomerComplaint> complaints = site != null ? foodSafetyService.findCustomerComplaintsBySite(site.getId()) : List.of();
        model.addAttribute("complaints", complaints);
        model.addAttribute("site", site);
        return "food-safety/complaints-list";
    }

    @GetMapping("/complaints/new")
    public String newComplaintForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        CustomerComplaint complaint = new CustomerComplaint();
        complaint.setSite(site);
        model.addAttribute("complaint", complaint);
        model.addAttribute("site", site);
        return "food-safety/complaints-form";
    }

    @PostMapping("/complaints")
    public String saveComplaint(Principal principal, @ModelAttribute CustomerComplaint complaint,
                               RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            complaint.setSite(site);
            complaint.setRecordedBy(user);
            foodSafetyService.saveCustomerComplaint(complaint);
            redirectAttributes.addFlashAttribute("success", "Customer complaint saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/complaints";
    }

    @PostMapping("/complaints/{id}/resolve")
    public String resolveComplaint(Principal principal, @PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        foodSafetyService.findCustomerComplaintById(id).ifPresent(complaint -> {
            complaint.setResolved(true);
            complaint.setResolvedDate(LocalDate.now());
            foodSafetyService.saveCustomerComplaint(complaint);
            redirectAttributes.addFlashAttribute("success", "Complaint marked as resolved");
        });
        return "redirect:/food-safety/complaints";
    }

    // DIARY
    @GetMapping("/diary")
    public String listDiaryNotes(Principal principal, @RequestParam(required = false) String category,
                                Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        List<DiaryNote> diaryNotes;
        if (site != null) {
            diaryNotes = category != null && !category.isEmpty()
                    ? foodSafetyService.findDiaryNotesBySiteAndCategory(site.getId(), category)
                    : foodSafetyService.findDiaryNotesBySite(site.getId());
        } else {
            diaryNotes = List.of();
        }
        model.addAttribute("diaryNotes", diaryNotes);
        model.addAttribute("site", site);
        model.addAttribute("categoryFilter", category);
        return "food-safety/diary-list";
    }

    @GetMapping("/diary/new")
    public String newDiaryForm(Principal principal, Model model) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";
        addCommonModelAttributes(principal, model);

        Site site = getCurrentSite(user);
        DiaryNote diaryNote = new DiaryNote();
        diaryNote.setSite(site);
        model.addAttribute("diaryNote", diaryNote);
        model.addAttribute("site", site);
        return "food-safety/diary-form";
    }

    @PostMapping("/diary")
    public String saveDiaryNote(Principal principal, @ModelAttribute DiaryNote diaryNote,
                               RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(principal);
        if (user == null) return "redirect:/login";

        Site site = getCurrentSite(user);
        if (site != null) {
            diaryNote.setSite(site);
            diaryNote.setRecordedBy(user);
            foodSafetyService.saveDiaryNote(diaryNote);
            redirectAttributes.addFlashAttribute("success", "Diary note saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "No site assigned");
        }
        return "redirect:/food-safety/diary";
    }

    @PostMapping("/diary/{id}/delete")
    public String deleteDiaryNote(Principal principal, @PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        if (userService.getCurrentUser(principal) == null) return "redirect:/login";

        foodSafetyService.deleteDiaryNote(id);
        redirectAttributes.addFlashAttribute("success", "Diary note deleted");
        return "redirect:/food-safety/diary";
    }
}

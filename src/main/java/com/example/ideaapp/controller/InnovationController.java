package com.example.ideaapp.controller;

import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.IdeaStatus;
import com.example.ideaapp.model.Role;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.IdeaService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/innovation")
public class InnovationController {

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElse(null);
        if (user != null) {
            model.addAttribute("userName", user.getName());
            String initials = user.getName() != null && !user.getName().isEmpty()
                    ? user.getName().substring(0, 1).toUpperCase() : "U";
            model.addAttribute("userInitials", initials);
            model.addAttribute("userRoleDisplay", user.getRole().name());
        } else {
            model.addAttribute("userName", "User");
            model.addAttribute("userInitials", "U");
            model.addAttribute("userRoleDisplay", "N/A");
        }
        
        // Page metadata
        model.addAttribute("pageTitle", "Innovation Dashboard - ICICI Bank");
        model.addAttribute("headerTitle", "Innovation Dashboard");
        model.addAttribute("headerSubtitle", "Analytics & Performance Metrics");
        
        // KPI data - properly calculate all metrics
        long total = ideaService.countAll();
        long approvedByManager = ideaService.countByStatus(IdeaStatus.APPROVED_BY_MANAGER);
        long underReview = ideaService.countByStatus(IdeaStatus.UNDER_REVIEW_BY_INNOVATION);
        long approvedForImpl = ideaService.countByStatus(IdeaStatus.APPROVED_FOR_IMPLEMENTATION);
        long implemented = ideaService.countByStatus(IdeaStatus.IMPLEMENTED);
        long inProgress = ideaService.countByStatus(IdeaStatus.IN_PROGRESS);
        long needsRework = ideaService.countByStatus(IdeaStatus.NEEDS_REWORK);
        long rejected = ideaService.countByStatus(IdeaStatus.REJECTED_BY_MANAGER);
        
        // Calculate totals for dashboard display
        long totalApproved = approvedByManager + underReview + approvedForImpl + inProgress + implemented;
        long totalImplemented = implemented;
        
        model.addAttribute("total", total);
        model.addAttribute("approved", totalApproved);
        model.addAttribute("implemented", totalImplemented);
        model.addAttribute("rejected", rejected);
        model.addAttribute("needsRework", needsRework);
        model.addAttribute("inProgress", inProgress);
        model.addAttribute("ideas", ideaService.getApprovedIdeas());
        
        return "innovation_dashboard";
    }

    @GetMapping("/ideas/{id}")
    public String viewIdea(@PathVariable("id") Long id, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElse(null);
        if (user != null) {
            model.addAttribute("userName", user.getName());
            String initials = user.getName() != null && !user.getName().isEmpty()
                    ? user.getName().substring(0, 1).toUpperCase() : "U";
            model.addAttribute("userInitials", initials);
            model.addAttribute("userRoleDisplay", user.getRole().name());
        } else {
            model.addAttribute("userName", "User");
            model.addAttribute("userInitials", "U");
            model.addAttribute("userRoleDisplay", "N/A");
        }
        
        Idea idea = ideaService.findById(id).orElse(null);
        List<User> innovationUsers = userService.findByRole(Role.INNOVATION);
        model.addAttribute("idea", idea);
        model.addAttribute("innovationUsers", innovationUsers);
        model.addAttribute("history", ideaService.getHistoryForIdea(idea));
        model.addAttribute("statuses", Arrays.asList(
                IdeaStatus.UNDER_REVIEW_BY_INNOVATION,
                IdeaStatus.NEEDS_REWORK,
                IdeaStatus.APPROVED_FOR_IMPLEMENTATION,
                IdeaStatus.IN_PROGRESS,
                IdeaStatus.IMPLEMENTED,
                IdeaStatus.ARCHIVED
        ));
        return "innovation_view_idea";
    }

    @PostMapping("/ideas/{id}/update")
    public String updateIdea(@PathVariable("id") Long id,
                             @RequestParam("innovationLeadId") Long leadId,
                             @RequestParam("status") IdeaStatus status,
                             @RequestParam(value = "comment", required = false) String comment,
                             Authentication auth) {
        Idea idea = ideaService.findById(id).orElse(null);
        User actor = userService.findByEmail(auth.getName()).orElse(null);
        if (leadId != null) {
            User lead = userService.findById(leadId).orElse(null);
            if (lead != null) {
                idea.setInnovationLead(lead);
                actor = lead;
            }
        }
        ideaService.updateStatusByInnovation(idea, actor, status, comment);
        return "redirect:/innovation/dashboard";
    }
}

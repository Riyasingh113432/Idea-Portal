package com.example.ideaapp.controller;

import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.IdeaService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/manager")
public class ManagerController extends BaseController {

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private UserService userService;

    @GetMapping("/ideas")
    public String pendingIdeas(Authentication auth, Model model) {
        User manager = userService.findByEmail(auth.getName()).orElse(null);
        model.addAttribute("ideas", ideaService.getPendingIdeasForManager(manager));
        model.addAttribute("user", manager);
        model.addAttribute("pageTitle", "Manager Queue - ICICI Bank");
        model.addAttribute("headerTitle", "Manager Queue");
        model.addAttribute("headerSubtitle", "Ideas awaiting your approval");
        return "manager_pending_ideas";
    }

    @GetMapping("/ideas/{id}")
    public String viewIdea(@PathVariable("id") Long id, Authentication auth, Model model) {
        User manager = userService.findByEmail(auth.getName()).orElse(null);
        if (manager != null) {
            model.addAttribute("userName", manager.getName());
            String initials = manager.getName() != null && !manager.getName().isEmpty()
                    ? manager.getName().substring(0, 1).toUpperCase() : "U";
            model.addAttribute("userInitials", initials);
            model.addAttribute("userRoleDisplay", manager.getRole().name());
        } else {
            model.addAttribute("userName", "User");
            model.addAttribute("userInitials", "U");
            model.addAttribute("userRoleDisplay", "N/A");
        }
        Idea idea = ideaService.findById(id).orElse(null);
        model.addAttribute("idea", idea);
        model.addAttribute("history", ideaService.getHistoryForIdea(idea));
        model.addAttribute("pageTitle", "Review Idea - ICICI Bank");
        model.addAttribute("headerTitle", "Review Idea");
        model.addAttribute("headerSubtitle", "Manager Approval Required");
        return "manager_view_idea";
    }

    @PostMapping("/ideas/{id}/approve")
    public String approve(@PathVariable("id") Long id,
                          @RequestParam(value = "comment", required = false) String comment,
                          Authentication auth) {
        User manager = userService.findByEmail(auth.getName()).orElse(null);
        Idea idea = ideaService.findById(id).orElse(null);
        ideaService.managerApprove(idea, manager, comment);
        return "redirect:/manager/ideas?approved";
    }

    @PostMapping("/ideas/{id}/reject")
    public String reject(@PathVariable("id") Long id,
                         @RequestParam(value = "comment", required = false) String comment,
                         Authentication auth, Model model) {
        if (comment == null || comment.trim().isEmpty()) {
            User manager = userService.findByEmail(auth.getName()).orElse(null);
            Idea idea = ideaService.findById(id).orElse(null);
            model.addAttribute("idea", idea);
            model.addAttribute("history", ideaService.getHistoryForIdea(idea));
            model.addAttribute("error", "Comment is mandatory when rejecting an idea.");
            model.addAttribute("userName", manager != null ? manager.getName() : "User");
            model.addAttribute("userInitials", manager != null && manager.getName() != null && !manager.getName().isEmpty() ? manager.getName().substring(0, 1).toUpperCase() : "U");
            model.addAttribute("userRoleDisplay", manager != null ? manager.getRole().name() : "N/A");
            model.addAttribute("pageTitle", "Review Idea - ICICI Bank");
            model.addAttribute("headerTitle", "Review Idea");
            model.addAttribute("headerSubtitle", "Manager Approval Required");
            return "manager_view_idea";
        }
        User manager = userService.findByEmail(auth.getName()).orElse(null);
        Idea idea = ideaService.findById(id).orElse(null);
        ideaService.managerReject(idea, manager, comment);
        return "redirect:/manager/ideas?rejected";
    }
}

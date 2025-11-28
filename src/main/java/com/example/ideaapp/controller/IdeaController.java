package com.example.ideaapp.controller;

import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.Role;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.CategoryService;
import com.example.ideaapp.service.IdeaService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/ideas")
public class IdeaController {

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/new")
    public String newIdeaForm(Authentication auth, Model model) {
        User currentUser = userService.findByEmail(auth.getName()).orElse(null);
        if (currentUser != null) {
            model.addAttribute("userName", currentUser.getName());
            String initials = currentUser.getName() != null && !currentUser.getName().isEmpty()
                    ? currentUser.getName().substring(0, 1).toUpperCase() : "U";
            model.addAttribute("userInitials", initials);
            model.addAttribute("userRoleDisplay", currentUser.getRole().name());
            
            // Auto-assign manager based on user's department
            User departmentManager = null;
            if (currentUser.getDepartment() != null) {
                departmentManager = userService.findManagerByDepartment(currentUser.getDepartment());
            }
            model.addAttribute("assignedManager", departmentManager);
        } else {
            model.addAttribute("userName", "User");
            model.addAttribute("userInitials", "U");
            model.addAttribute("userRoleDisplay", "N/A");
            model.addAttribute("assignedManager", null);
        }
        
        model.addAttribute("idea", new Idea());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("pageTitle", "Submit New Idea - ICICI Bank");
        model.addAttribute("headerTitle", "Submit New Idea");
        model.addAttribute("headerSubtitle", "Share your innovative ideas");
        return "idea_form";
    }

    @PostMapping("/saveDraft")
    public String saveDraft(@Valid @ModelAttribute("idea") Idea idea,
                            BindingResult bindingResult,
                            Authentication auth,
                            @RequestParam(value = "files", required = false) List<MultipartFile> files,
                            Model model) throws IOException {
        User user = userService.findByEmail(auth.getName()).orElse(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            User departmentManager = null;
            if (user != null && user.getDepartment() != null) {
                departmentManager = userService.findManagerByDepartment(user.getDepartment());
            }
            model.addAttribute("assignedManager", departmentManager);
            model.addAttribute("pageTitle", "Submit New Idea - ICICI Bank");
            model.addAttribute("headerTitle", "Submit New Idea");
            model.addAttribute("headerSubtitle", "Share your innovative ideas");
            return "idea_form";
        }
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

        Idea saved = ideaService.createDraft(idea, user);
        ideaService.handleAttachments(saved, files);
        return "redirect:/ideas/my?successDraft";
    }

    @PostMapping("/submit")
    public String submitIdea(@Valid @ModelAttribute("idea") Idea idea,
                             BindingResult bindingResult,
                             Authentication auth,
                             @RequestParam(value = "files", required = false) List<MultipartFile> files,
                             Model model) throws IOException {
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

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            User departmentManager = null;
            if (user != null && user.getDepartment() != null) {
                departmentManager = userService.findManagerByDepartment(user.getDepartment());
            }
            model.addAttribute("assignedManager", departmentManager);
            model.addAttribute("pageTitle", "Submit New Idea - ICICI Bank");
            model.addAttribute("headerTitle", "Submit New Idea");
            model.addAttribute("headerSubtitle", "Share your innovative ideas");
            return "idea_form";
        }

        try {
            // Auto-assign manager from user's department
            User departmentManager = null;
            if (user != null && user.getDepartment() != null) {
                departmentManager = userService.findManagerByDepartment(user.getDepartment());
            }
            
            if (departmentManager == null) {
                model.addAttribute("error", "No manager assigned to your department. Please contact HR.");
                model.addAttribute("categories", categoryService.getAllCategories());
                model.addAttribute("assignedManager", null);
                model.addAttribute("pageTitle", "Submit New Idea - ICICI Bank");
                model.addAttribute("headerTitle", "Submit New Idea");
                model.addAttribute("headerSubtitle", "Share your innovative ideas");
                return "idea_form";
            }
            
            idea.setManager(departmentManager);
            Idea saved = ideaService.submitIdea(idea, user);
            ideaService.handleAttachments(saved, files);
            return "redirect:/ideas/my?successSubmit";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to submit idea: " + e.getMessage());
            model.addAttribute("categories", categoryService.getAllCategories());
            User departmentManager = null;
            if (user != null && user.getDepartment() != null) {
                departmentManager = userService.findManagerByDepartment(user.getDepartment());
            }
            model.addAttribute("assignedManager", departmentManager);
            model.addAttribute("pageTitle", "Submit New Idea - ICICI Bank");
            model.addAttribute("headerTitle", "Submit New Idea");
            model.addAttribute("headerSubtitle", "Share your innovative ideas");
            return "idea_form";
        }
    }

    @GetMapping("/my")
    public String myIdeas(Authentication auth, Model model) {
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

        model.addAttribute("ideas", ideaService.getIdeasForSubmitter(user));
        model.addAttribute("user", user);
        model.addAttribute("pageTitle", "My Ideas - ICICI Bank");
        model.addAttribute("headerTitle", "My Ideas");
        model.addAttribute("headerSubtitle", "Track your submitted ideas");
        return "idea_list";
    }
}

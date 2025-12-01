package com.example.ideaapp.controller;

import com.example.ideaapp.model.User;
import com.example.ideaapp.service.NotificationService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

public abstract class BaseController {

    @Autowired
    protected UserService userService;

    @Autowired
    protected NotificationService notificationService;

    @ModelAttribute
    public void addCommonAttributes(Authentication auth, Model model) {
        if (auth != null) {
            User user = userService.findByEmail(auth.getName()).orElse(null);
            if (user != null) {
                model.addAttribute("userName", user.getName());
                String initials = user.getName() != null && !user.getName().isEmpty()
                        ? user.getName().substring(0, 1).toUpperCase() : "U";
                model.addAttribute("userInitials", initials);
                model.addAttribute("userRoleDisplay", user.getRole().name());
                model.addAttribute("userDepartment", user.getDepartment());
                model.addAttribute("userEmail", user.getEmail());
                
                // Check for unread notifications
                boolean hasUnreadNotifications = notificationService.hasUnreadNotifications(user);
                model.addAttribute("hasUnreadNotifications", hasUnreadNotifications);
            } else {
                setDefaultUserAttributes(model);
            }
        } else {
            setDefaultUserAttributes(model);
        }
    }

    private void setDefaultUserAttributes(Model model) {
        model.addAttribute("userName", "User");
        model.addAttribute("userInitials", "U");
        model.addAttribute("userRoleDisplay", "N/A");
        model.addAttribute("userDepartment", "Not specified");
        model.addAttribute("userEmail", "Not specified");
        model.addAttribute("hasUnreadNotifications", false);
    }
}
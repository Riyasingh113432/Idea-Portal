package com.example.ideaapp.controller;

import com.example.ideaapp.model.User;
import com.example.ideaapp.service.NotificationService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notifications")
public class NotificationController extends BaseController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String notifications(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElse(null);
        model.addAttribute("notifications", notificationService.getNotificationsFor(user));
        model.addAttribute("pageTitle", "Notifications - ICICI Bank");
        model.addAttribute("headerTitle", "Notifications");
        model.addAttribute("headerSubtitle", "Updates and alerts");
        return "notifications";
    }
}

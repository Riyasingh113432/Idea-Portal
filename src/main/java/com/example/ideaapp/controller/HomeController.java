package com.example.ideaapp.controller;

import com.example.ideaapp.model.Role;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getRole() == Role.TEAM_MEMBER) {
            return "redirect:/ideas/my";
        } else if (user.getRole() == Role.MANAGER) {
            return "redirect:/manager/ideas";
        } else if (user.getRole() == Role.INNOVATION) {
            return "redirect:/innovation/dashboard";
        }
        return "redirect:/login";
    }
}

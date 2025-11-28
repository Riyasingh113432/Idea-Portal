package com.example.ideaapp.controller;

import com.example.ideaapp.model.RegistrationForm;
import com.example.ideaapp.model.Role;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import javax.validation.Valid;

@Controller
public class RegistrationController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new RegistrationForm());
        model.addAttribute("departments", getDepartments());
        model.addAttribute("roles", Role.values());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") RegistrationForm form,
                               BindingResult bindingResult,
                               Model model) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.user", "Passwords do not match");
        }

        if (userService.findByEmail(form.getEmail()).isPresent()) {
            bindingResult.rejectValue("email", "error.user", "Email is already registered");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", getDepartments());
            model.addAttribute("roles", Role.values());
            return "register";
        }

        User user = new User();
        user.setName(form.getName());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(form.getRole());
        user.setDepartment(form.getDepartment());
        // Manager will be selected during idea submission, not registration

        userService.save(user);

        model.addAttribute("registrationSuccess", true);
        return "login";
    }
    

    
    private String[] getDepartments() {
        return new String[]{"Sales", "Technology", "HR", "Analytics", "Innovation Team"};
    }
}

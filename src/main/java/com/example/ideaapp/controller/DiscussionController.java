package com.example.ideaapp.controller;

import com.example.ideaapp.model.DiscussionMessage;
import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.User;
import com.example.ideaapp.service.DiscussionService;
import com.example.ideaapp.service.IdeaService;
import com.example.ideaapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

import java.util.List;

@Controller
@RequestMapping("/discussion")
public class DiscussionController {

    @Autowired
    private DiscussionService discussionService;

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private UserService userService;

    @GetMapping("/idea/{id}")
    public String viewDiscussion(@PathVariable("id") Long id, Authentication auth, Model model) {
        User currentUser = userService.findByEmail(auth.getName()).orElse(null);
        Idea idea = ideaService.findById(id).orElse(null);
        
        if (currentUser != null && idea != null) {
            boolean isSubmitter = idea.getSubmitter().getId().equals(currentUser.getId());
            boolean isInnovationTeam = "INNOVATION".equals(currentUser.getRole().name());
            boolean isApprovingManager = idea.getManager() != null && 
                                         idea.getManager().getId().equals(currentUser.getId());
            
            if (!(isSubmitter || isInnovationTeam || isApprovingManager)) {
                return "error/403";
            }
            
            model.addAttribute("userName", currentUser.getName());
            String initials = currentUser.getName() != null && !currentUser.getName().isEmpty()
                    ? currentUser.getName().substring(0, 1).toUpperCase() : "U";
            model.addAttribute("userInitials", initials);
            model.addAttribute("userRoleDisplay", currentUser.getRole().name());
            model.addAttribute("canSendMessage", isSubmitter || isInnovationTeam);
        } else {
            model.addAttribute("userName", "User");
            model.addAttribute("userInitials", "U");
            model.addAttribute("userRoleDisplay", "N/A");
            model.addAttribute("canSendMessage", false);
        }
        
        List<DiscussionMessage> messages = discussionService.getMessagesForIdea(idea);
        model.addAttribute("idea", idea);
        model.addAttribute("messages", messages);
        return "discussion";
    }

    @PostMapping("/idea/{id}/add")
    public String addMessage(@PathVariable("id") Long id,
                             @RequestParam("content") String content,
                             @RequestParam(value = "meetingNotes", required = false) String meetingNotes,
                             @RequestParam(value = "meetingTime", required = false) String meetingTimeValue,
                             @RequestParam(value = "files", required = false) List<MultipartFile> files,
                             Authentication auth) throws IOException {
        Idea idea = ideaService.findById(id).orElse(null);
        User author = userService.findByEmail(auth.getName()).orElse(null);
        
        // Only allow submitter and innovation team to send messages
        if (author != null && idea != null) {
            boolean isSubmitter = idea.getSubmitter().getId().equals(author.getId());
            boolean isInnovationTeam = "INNOVATION".equals(author.getRole().name());
            
            if (isSubmitter || isInnovationTeam) {
                discussionService.addMessage(idea, author, content, meetingNotes, meetingTimeValue);
                if (files != null && !files.isEmpty()) {
                    ideaService.handleAttachments(idea, files);
                }
            }
        }
        return "redirect:/discussion/idea/" + id;
    }
}

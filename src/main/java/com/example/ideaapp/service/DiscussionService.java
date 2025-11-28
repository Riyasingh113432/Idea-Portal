package com.example.ideaapp.service;

import com.example.ideaapp.model.DiscussionMessage;
import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.User;
import com.example.ideaapp.repository.DiscussionMessageRepository;
import com.example.ideaapp.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DiscussionService {

    @Autowired
    private DiscussionMessageRepository discussionMessageRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    public List<DiscussionMessage> getMessagesForIdea(Idea idea) {
        return discussionMessageRepository.findByIdeaOrderByCreatedAtAsc(idea);
    }

    public DiscussionMessage addMessage(Idea idea, User author, String content, String meetingNotes, String meetingTimeValue) {
        DiscussionMessage m = new DiscussionMessage();
        m.setIdea(idea);
        m.setAuthor(author);
        m.setContent(content);
        m.setMeetingNotes(meetingNotes);

        if (meetingTimeValue != null && meetingTimeValue.trim().length() > 0) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                LocalDateTime mt = LocalDateTime.parse(meetingTimeValue, formatter);
                m.setMeetingTime(mt);
            } catch (Exception ex) {
                // ignore parse errors
            }
        }
        String mentions = extractMentions(content);
        m.setMentions(mentions);
        DiscussionMessage saved = discussionMessageRepository.save(m);
        notifyMentionedUsers(saved);
        return saved;
    }

    private void notifyMentionedUsers(DiscussionMessage message) {
        String mentions = message.getMentions();
        if (mentions == null || mentions.trim().length() == 0) {
            return;
        }
        String[] tokens = mentions.split(",");
        java.util.List<User> allUsers = userRepository.findAll();
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i].trim().toLowerCase();
            if (token.length() == 0) continue;
            for (User u : allUsers) {
                if (u.getName() == null) continue;
                String normalized = u.getName().toLowerCase().replace(" ", "");
                if (normalized.startsWith(token)) {
                    String msg = "You were mentioned in a discussion for idea '" + message.getIdea().getTitle() + "'";
                    notificationService.notify(u, msg);
                    break;
                }
            }
        }
    }

    private String extractMentions(String content) {
        if (content == null) {
            return null;
        }
        Pattern p = Pattern.compile("@(\\w+)");
        Matcher matcher = p.matcher(content);
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        while (matcher.find()) {
            if (!first) {
                sb.append(",");
            }
            sb.append(matcher.group(1));
            first = false;
        }
        return sb.toString();
    }
}

package com.example.ideaapp.service;

import com.example.ideaapp.model.*;
import com.example.ideaapp.repository.AttachmentRepository;
import com.example.ideaapp.repository.IdeaRepository;
import com.example.ideaapp.repository.IdeaStatusHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class IdeaService {

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private IdeaStatusHistoryRepository historyRepository;

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public Idea createDraft(Idea idea, User submitter) {
        idea.setSubmitter(submitter);
        idea.setStatus(IdeaStatus.DRAFT);
        
        // Assign manager based on idea category
        User manager = findManagerForIdea(idea);
        if (manager != null) {
            idea.setManager(manager);
        }
        
        return ideaRepository.save(idea);
    }

    public Idea submitIdea(Idea idea, User submitter) {
        idea.setSubmitter(submitter);
        idea.setStatus(IdeaStatus.SUBMITTED_TO_MANAGER);
        
        // Only assign manager if not already set (from form selection)
        if (idea.getManager() == null) {
            User manager = findManagerForIdea(idea);
            if (manager != null) {
                idea.setManager(manager);
            } else {
                throw new RuntimeException("No manager selected and no default manager found");
            }
        }
        
        Idea saved = ideaRepository.save(idea);
        addStatusHistory(saved, null, IdeaStatus.SUBMITTED_TO_MANAGER, submitter, "Submitted to manager");
        if (saved.getManager() != null) {
            notificationService.notify(saved.getManager(), "New idea submitted: " + saved.getTitle());
        }
        return saved;
    }
    
    private User findManagerForIdea(Idea idea) {
        User submitter = idea.getSubmitter();
        if (submitter == null) {
            return null;
        }
        
        // First try to use submitter's direct manager
        if (submitter.getManager() != null) {
            return submitter.getManager();
        }
        
        // Fallback: find any manager in the same department
        String department = submitter.getDepartment();
        if (department != null) {
            return userService.findManagerByDepartment(department);
        }
        
        // Last resort: find any available manager
        List<User> managers = userService.findByRole(Role.MANAGER);
        return managers.isEmpty() ? null : managers.get(0);
    }

    public List<Idea> getIdeasForSubmitter(User submitter) {
        return ideaRepository.findBySubmitter(submitter);
    }

    public List<Idea> getPendingIdeasForManager(User manager) {
        return ideaRepository.findByManagerAndStatus(manager, IdeaStatus.SUBMITTED_TO_MANAGER);
    }

    public List<Idea> getApprovedIdeas() {
        return ideaRepository.findByStatus(IdeaStatus.APPROVED_BY_MANAGER);
    }

    public List<Idea> getIdeasByStatus(IdeaStatus status) {
        return ideaRepository.findByStatus(status);
    }

    public Optional<Idea> findById(Long id) {
        return ideaRepository.findById(id);
    }

    public Idea managerApprove(Idea idea, User manager, String comment) {
        IdeaStatus old = idea.getStatus();
        idea.setStatus(IdeaStatus.APPROVED_BY_MANAGER);
        Idea saved = ideaRepository.save(idea);
        addStatusHistory(saved, old, IdeaStatus.APPROVED_BY_MANAGER, manager, comment);
        notificationService.notify(saved.getSubmitter(), "Your idea '" + saved.getTitle() + "' was approved by manager.");
        return saved;
    }

    public Idea managerReject(Idea idea, User manager, String comment) {
        IdeaStatus old = idea.getStatus();
        idea.setStatus(IdeaStatus.REJECTED_BY_MANAGER);
        Idea saved = ideaRepository.save(idea);
        addStatusHistory(saved, old, IdeaStatus.REJECTED_BY_MANAGER, manager, comment);
        notificationService.notify(saved.getSubmitter(), "Your idea '" + saved.getTitle() + "' was rejected by manager.");
        return saved;
    }

    public Idea updateStatusByInnovation(Idea idea, User actor, IdeaStatus newStatus, String comment) {
        IdeaStatus old = idea.getStatus();
        idea.setStatus(newStatus);
        Idea saved = ideaRepository.save(idea);
        addStatusHistory(saved, old, newStatus, actor, comment);
        notificationService.notify(saved.getSubmitter(), "Status of your idea '" + saved.getTitle() + "' changed to " + newStatus);
        return saved;
    }

    private void addStatusHistory(Idea idea, IdeaStatus oldStatus, IdeaStatus newStatus, User actor, String comment) {
        IdeaStatusHistory h = new IdeaStatusHistory();
        h.setIdea(idea);
        h.setOldStatus(oldStatus);
        h.setNewStatus(newStatus);
        h.setChangedBy(actor);
        h.setComment(comment);
        historyRepository.save(h);
    }

    public void handleAttachments(Idea idea, List<MultipartFile> files) throws IOException {
        if (files == null) {
            return;
        }
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                String filePath = new File(dir, System.currentTimeMillis() + "_" + file.getOriginalFilename()).getPath();
                file.transferTo(new File(filePath));
                Attachment att = new Attachment();
                att.setIdea(idea);
                att.setFileName(file.getOriginalFilename());
                att.setFileType(file.getContentType());
                att.setFilePath(filePath);
                attachmentRepository.save(att);
            }
        }
    }


public java.util.List<IdeaStatusHistory> getHistoryForIdea(Idea idea) {
    return historyRepository.findByIdeaOrderByChangedAtAsc(idea);
}

public long countByStatus(IdeaStatus status) {
        return ideaRepository.countByStatus(status);
    }

    public long countAll() {
        return ideaRepository.count();
    }
}

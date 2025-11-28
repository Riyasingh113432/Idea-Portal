package com.example.ideaapp.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class IdeaStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "idea_id")
    private Idea idea;

    @Enumerated(EnumType.STRING)
    private IdeaStatus oldStatus;

    @Enumerated(EnumType.STRING)
    private IdeaStatus newStatus;

    @ManyToOne
    @JoinColumn(name = "changed_by_id")
    private User changedBy;

    private LocalDateTime changedAt;

    private String comment;

    @PrePersist
    public void onCreate() {
        changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Idea getIdea() {
        return idea;
    }

    public void setIdea(Idea idea) {
        this.idea = idea;
    }

    public IdeaStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(IdeaStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public IdeaStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(IdeaStatus newStatus) {
        this.newStatus = newStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}

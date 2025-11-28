package com.example.ideaapp.repository;

import com.example.ideaapp.model.Idea;
import com.example.ideaapp.model.IdeaStatus;
import com.example.ideaapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IdeaRepository extends JpaRepository<Idea, Long> {
    List<Idea> findBySubmitter(User submitter);
    List<Idea> findByManagerAndStatus(User manager, IdeaStatus status);
    List<Idea> findByStatus(IdeaStatus status);
    long countByStatus(IdeaStatus status);
}

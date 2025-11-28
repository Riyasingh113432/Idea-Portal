package com.example.ideaapp.repository;

import com.example.ideaapp.model.DiscussionMessage;
import com.example.ideaapp.model.Idea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscussionMessageRepository extends JpaRepository<DiscussionMessage, Long> {
    List<DiscussionMessage> findByIdeaOrderByCreatedAtAsc(Idea idea);
}

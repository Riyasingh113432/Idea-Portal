package com.example.ideaapp.repository;

import com.example.ideaapp.model.IdeaStatusHistory;
import com.example.ideaapp.model.Idea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IdeaStatusHistoryRepository extends JpaRepository<IdeaStatusHistory, Long> {
    List<IdeaStatusHistory> findByIdeaOrderByChangedAtAsc(Idea idea);
}

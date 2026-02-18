package com.incontrol.repository;

import com.incontrol.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByTrainingModuleIdOrderBySortOrderAsc(Long trainingModuleId);
}

package com.incontrol.service;

import com.incontrol.model.QuizQuestion;
import com.incontrol.model.TrainingModule;
import com.incontrol.model.TrainingRecord;
import com.incontrol.model.User;
import com.incontrol.repository.QuizQuestionRepository;
import com.incontrol.repository.TrainingModuleRepository;
import com.incontrol.repository.TrainingRecordRepository;
import com.incontrol.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class TrainingService {

    private final TrainingModuleRepository trainingModuleRepository;
    private final TrainingRecordRepository trainingRecordRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final UserRepository userRepository;

    @Autowired
    public TrainingService(TrainingModuleRepository trainingModuleRepository,
                          TrainingRecordRepository trainingRecordRepository,
                          QuizQuestionRepository quizQuestionRepository,
                          UserRepository userRepository) {
        this.trainingModuleRepository = trainingModuleRepository;
        this.trainingRecordRepository = trainingRecordRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.userRepository = userRepository;
    }

    public Optional<TrainingModule> findModuleById(Long id) {
        return trainingModuleRepository.findById(id);
    }

    public List<TrainingModule> findModulesByOrg(Long orgId) {
        return trainingModuleRepository.findByOrganizationId(orgId);
    }

    public TrainingModule saveModule(TrainingModule module) {
        return trainingModuleRepository.save(module);
    }

    public void deleteModule(Long id) {
        trainingModuleRepository.deleteById(id);
    }

    public TrainingRecord assignTraining(TrainingModule module, User user) {
        TrainingRecord record = new TrainingRecord();
        record.setTrainingModule(module);
        record.setUser(user);
        record.setTrainingName(module.getTitle());
        record.setDescription(module.getDescription());
        record.setCategory(module.getCategory());
        record.setPassingScore(module.getPassingScore());
        record.setStatus(TrainingRecord.Status.NOT_STARTED);
        return trainingRecordRepository.save(record);
    }

    public TrainingRecord submitQuiz(Long moduleId, Long userId, Map<Long, String> answers) {
        TrainingModule module = trainingModuleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Training module not found: " + moduleId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        List<QuizQuestion> questions = quizQuestionRepository.findByTrainingModuleIdOrderBySortOrderAsc(moduleId);
        int correct = 0;
        for (QuizQuestion q : questions) {
            String userAnswer = answers.get(q.getId());
            if (userAnswer != null && userAnswer.trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                correct++;
            }
        }
        int score = questions.isEmpty() ? 0 : (correct * 100) / questions.size();

        List<TrainingRecord> existingRecords = trainingRecordRepository.findByTrainingModuleIdAndUserId(moduleId, userId);
        TrainingRecord record;
        if (existingRecords.isEmpty()) {
            record = new TrainingRecord();
            record.setTrainingModule(module);
            record.setUser(user);
            record.setTrainingName(module.getTitle());
            record.setDescription(module.getDescription());
            record.setCategory(module.getCategory());
            record.setPassingScore(module.getPassingScore());
        } else {
            record = existingRecords.get(0);
        }

        record.setScore(score);
        record.setStatus(score >= module.getPassingScore() ? TrainingRecord.Status.COMPLETED : TrainingRecord.Status.IN_PROGRESS);
        if (record.getStatus() == TrainingRecord.Status.COMPLETED) {
            record.setCompletedAt(LocalDateTime.now());
        }

        return trainingRecordRepository.save(record);
    }

    public List<TrainingRecord> getRecordsByUser(Long userId) {
        return trainingRecordRepository.findByUserId(userId);
    }

    public double getCompletionRate(Long orgId) {
        long total = trainingRecordRepository.countByTrainingModule_OrganizationId(orgId);
        if (total == 0) {
            return 100.0;
        }
        long completed = trainingRecordRepository.countByTrainingModule_OrganizationIdAndStatus(
                orgId, TrainingRecord.Status.COMPLETED);
        return (completed * 100.0) / total;
    }
}

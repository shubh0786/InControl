package com.incontrol.repository;

import com.incontrol.model.TrainingRecord;
import com.incontrol.model.TrainingRecord.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingRecordRepository extends JpaRepository<TrainingRecord, Long> {

    List<TrainingRecord> findByUserId(Long userId);
    List<TrainingRecord> findByUserIdAndStatus(Long userId, Status status);
    List<TrainingRecord> findByTrainingModuleIdAndUserId(Long trainingModuleId, Long userId);
    long countByUserIdAndStatus(Long userId, Status status);
    long countByTrainingModule_OrganizationId(Long orgId);
    long countByTrainingModule_OrganizationIdAndStatus(Long orgId, Status status);
}

package com.incontrol.repository;

import com.incontrol.model.TrainingModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingModuleRepository extends JpaRepository<TrainingModule, Long> {

    List<TrainingModule> findByOrganizationId(Long organizationId);
    List<TrainingModule> findByOrganizationIdAndActive(Long organizationId, boolean active);
}

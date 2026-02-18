package com.incontrol.repository;

import com.incontrol.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findBySiteId(Long siteId);
    List<Equipment> findBySiteIdAndMonitoringEnabled(Long siteId, boolean monitoringEnabled);
    List<Equipment> findBySiteIdAndActive(Long siteId, boolean active);
}

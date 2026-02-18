package com.incontrol.repository;

import com.incontrol.model.TemperatureReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TemperatureReadingRepository extends JpaRepository<TemperatureReading, Long> {

    List<TemperatureReading> findByEquipmentIdOrderByRecordedAtDesc(Long equipmentId);
    List<TemperatureReading> findByEquipmentIdAndRecordedAtBetween(Long equipmentId, LocalDateTime start, LocalDateTime end);
    List<TemperatureReading> findByAlert(boolean alert);
    long countByEquipmentIdAndAlert(Long equipmentId, boolean alert);
    long countByEquipmentIdAndAlertAndRecordedAtAfter(Long equipmentId, boolean alert, LocalDateTime after);
}

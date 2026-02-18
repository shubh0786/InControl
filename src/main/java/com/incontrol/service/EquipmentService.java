package com.incontrol.service;

import com.incontrol.model.Equipment;
import com.incontrol.model.TemperatureReading;
import com.incontrol.model.User;
import com.incontrol.repository.EquipmentRepository;
import com.incontrol.repository.TemperatureReadingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final TemperatureReadingRepository temperatureReadingRepository;

    @Autowired
    public EquipmentService(EquipmentRepository equipmentRepository,
                            TemperatureReadingRepository temperatureReadingRepository) {
        this.equipmentRepository = equipmentRepository;
        this.temperatureReadingRepository = temperatureReadingRepository;
    }

    public Optional<Equipment> findById(Long id) {
        return equipmentRepository.findById(id);
    }

    public List<Equipment> findBySite(Long siteId) {
        return equipmentRepository.findBySiteId(siteId);
    }

    public List<Equipment> findActiveBySite(Long siteId) {
        return equipmentRepository.findBySiteIdAndActive(siteId, true);
    }

    public Equipment save(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public void delete(Long id) {
        equipmentRepository.deleteById(id);
    }

    public TemperatureReading recordTemperature(Long equipmentId, Double temperature, User recordedBy, String notes) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found: " + equipmentId));

        TemperatureReading reading = new TemperatureReading(temperature, equipment, recordedBy);
        reading.setNotes(notes);

        return temperatureReadingRepository.save(reading);
    }

    public List<TemperatureReading> getReadings(Long equipmentId) {
        return temperatureReadingRepository.findByEquipmentIdOrderByRecordedAtDesc(equipmentId);
    }

    public List<TemperatureReading> getReadingsInRange(Long equipmentId, LocalDateTime from, LocalDateTime to) {
        return temperatureReadingRepository.findByEquipmentIdAndRecordedAtBetween(equipmentId, from, to);
    }

    public long getAlertCount(Long equipmentId) {
        return temperatureReadingRepository.countByEquipmentIdAndAlert(equipmentId, true);
    }

    public List<Equipment> getEquipmentWithAlerts(Long siteId) {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        List<Equipment> siteEquipment = equipmentRepository.findBySiteId(siteId);
        List<Equipment> equipmentWithAlerts = new ArrayList<>();

        for (Equipment equipment : siteEquipment) {
            long alertCount = temperatureReadingRepository.countByEquipmentIdAndAlertAndRecordedAtAfter(
                    equipment.getId(), true, twentyFourHoursAgo);
            if (alertCount > 0) {
                equipmentWithAlerts.add(equipment);
            }
        }

        return equipmentWithAlerts;
    }
}

package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "temperature_readings")
public class TemperatureReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double temperature;

    private boolean inRange;
    private boolean alert;
    private String notes;
    private String source;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private User recordedBy;

    private LocalDateTime recordedAt = LocalDateTime.now();

    public TemperatureReading() {}

    public TemperatureReading(Double temperature, Equipment equipment, User recordedBy) {
        this.temperature = temperature;
        this.equipment = equipment;
        this.recordedBy = recordedBy;
        this.source = "MANUAL";
        if (equipment.getMinTemp() != null && equipment.getMaxTemp() != null) {
            this.inRange = temperature >= equipment.getMinTemp() && temperature <= equipment.getMaxTemp();
            this.alert = !this.inRange;
        } else {
            this.inRange = true;
            this.alert = false;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public boolean isInRange() { return inRange; }
    public void setInRange(boolean inRange) { this.inRange = inRange; }
    public boolean isAlert() { return alert; }
    public void setAlert(boolean alert) { this.alert = alert; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Equipment getEquipment() { return equipment; }
    public void setEquipment(Equipment equipment) { this.equipment = equipment; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}

package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cooling_logs")
public class CoolingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String foodItem;

    private String cookingMethod;

    private String coolingMethod;

    private Double startTemp;

    private Double tempAfter2Hours;

    private Double tempAfter4Hours;

    private LocalDateTime startTime;

    private LocalDateTime twoHourCheckTime;

    private LocalDateTime fourHourCheckTime;

    private boolean passed;

    @Column(length = 1000)
    private String notes;

    @Column(length = 1000)
    private String correctionTaken;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private User recordedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private Site site;

    private LocalDateTime recordedAt = LocalDateTime.now();

    public CoolingLog() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(String foodItem) {
        this.foodItem = foodItem;
    }

    public String getCookingMethod() {
        return cookingMethod;
    }

    public void setCookingMethod(String cookingMethod) {
        this.cookingMethod = cookingMethod;
    }

    public String getCoolingMethod() {
        return coolingMethod;
    }

    public void setCoolingMethod(String coolingMethod) {
        this.coolingMethod = coolingMethod;
    }

    public Double getStartTemp() {
        return startTemp;
    }

    public void setStartTemp(Double startTemp) {
        this.startTemp = startTemp;
    }

    public Double getTempAfter2Hours() {
        return tempAfter2Hours;
    }

    public void setTempAfter2Hours(Double tempAfter2Hours) {
        this.tempAfter2Hours = tempAfter2Hours;
    }

    public Double getTempAfter4Hours() {
        return tempAfter4Hours;
    }

    public void setTempAfter4Hours(Double tempAfter4Hours) {
        this.tempAfter4Hours = tempAfter4Hours;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getTwoHourCheckTime() {
        return twoHourCheckTime;
    }

    public void setTwoHourCheckTime(LocalDateTime twoHourCheckTime) {
        this.twoHourCheckTime = twoHourCheckTime;
    }

    public LocalDateTime getFourHourCheckTime() {
        return fourHourCheckTime;
    }

    public void setFourHourCheckTime(LocalDateTime fourHourCheckTime) {
        this.fourHourCheckTime = fourHourCheckTime;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCorrectionTaken() {
        return correctionTaken;
    }

    public void setCorrectionTaken(String correctionTaken) {
        this.correctionTaken = correctionTaken;
    }

    public User getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(User recordedBy) {
        this.recordedBy = recordedBy;
    }

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}

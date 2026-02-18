package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "received_goods")
public class ReceivedGoods {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String supplierName;

    private String driverName;

    private LocalDate deliveryDate;

    @Column(nullable = false)
    private String productDescription;

    private Double temperature;

    private boolean temperatureAcceptable;

    private boolean packagingIntact;

    private boolean labelsCorrect;

    private boolean useByDateOk;

    private String overallCondition;

    private boolean accepted;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(length = 1000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private User recordedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private Site site;

    private LocalDateTime recordedAt = LocalDateTime.now();

    public ReceivedGoods() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public boolean isTemperatureAcceptable() {
        return temperatureAcceptable;
    }

    public void setTemperatureAcceptable(boolean temperatureAcceptable) {
        this.temperatureAcceptable = temperatureAcceptable;
    }

    public boolean isPackagingIntact() {
        return packagingIntact;
    }

    public void setPackagingIntact(boolean packagingIntact) {
        this.packagingIntact = packagingIntact;
    }

    public boolean isLabelsCorrect() {
        return labelsCorrect;
    }

    public void setLabelsCorrect(boolean labelsCorrect) {
        this.labelsCorrect = labelsCorrect;
    }

    public boolean isUseByDateOk() {
        return useByDateOk;
    }

    public void setUseByDateOk(boolean useByDateOk) {
        this.useByDateOk = useByDateOk;
    }

    public String getOverallCondition() {
        return overallCondition;
    }

    public void setOverallCondition(String overallCondition) {
        this.overallCondition = overallCondition;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

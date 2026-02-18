package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "form_submissions")
public class FormSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_template_id", nullable = false)
    private FormTemplate formTemplate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_id")
    private User submittedBy;

    private String pinUsed;

    @OneToMany(mappedBy = "formSubmission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FieldValue> fieldValues = new ArrayList<>();

    @OneToMany(mappedBy = "formSubmission", cascade = CascadeType.ALL)
    private List<Photo> photos = new ArrayList<>();

    private LocalDateTime submittedAt = LocalDateTime.now();

    public FormSubmission() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FormTemplate getFormTemplate() { return formTemplate; }
    public void setFormTemplate(FormTemplate formTemplate) { this.formTemplate = formTemplate; }
    public User getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(User submittedBy) { this.submittedBy = submittedBy; }
    public String getPinUsed() { return pinUsed; }
    public void setPinUsed(String pinUsed) { this.pinUsed = pinUsed; }
    public List<FieldValue> getFieldValues() { return fieldValues; }
    public void setFieldValues(List<FieldValue> fieldValues) { this.fieldValues = fieldValues; }
    public List<Photo> getPhotos() { return photos; }
    public void setPhotos(List<Photo> photos) { this.photos = photos; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}

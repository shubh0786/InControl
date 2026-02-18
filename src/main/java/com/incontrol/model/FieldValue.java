package com.incontrol.model;

import javax.persistence.*;

@Entity
@Table(name = "field_values")
public class FieldValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_submission_id", nullable = false)
    private FormSubmission formSubmission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_field_id", nullable = false)
    private FormField formField;

    @Column(name = "field_value", length = 2000)
    private String value;

    public FieldValue() {}

    public FieldValue(FormSubmission formSubmission, FormField formField, String value) {
        this.formSubmission = formSubmission;
        this.formField = formField;
        this.value = value;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FormSubmission getFormSubmission() { return formSubmission; }
    public void setFormSubmission(FormSubmission formSubmission) { this.formSubmission = formSubmission; }
    public FormField getFormField() { return formField; }
    public void setFormField(FormField formField) { this.formField = formField; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}

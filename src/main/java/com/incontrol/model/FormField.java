package com.incontrol.model;

import javax.persistence.*;

@Entity
@Table(name = "form_fields")
public class FormField {

    public enum FieldType {
        TEXT, TEXTAREA, NUMBER, TEMPERATURE, CHECKBOX, DROPDOWN,
        RADIO, DATE, TIME, PHOTO, SIGNATURE, SECTION_HEADER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldType fieldType;

    private boolean required = false;
    private int sortOrder;

    @Column(length = 500)
    private String placeholder;

    @Column(length = 1000)
    private String options;

    @Column(length = 500)
    private String snippet;

    private Double minValue;
    private Double maxValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_template_id", nullable = false)
    private FormTemplate formTemplate;

    public FormField() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public FieldType getFieldType() { return fieldType; }
    public void setFieldType(FieldType fieldType) { this.fieldType = fieldType; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String placeholder) { this.placeholder = placeholder; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public String getSnippet() { return snippet; }
    public void setSnippet(String snippet) { this.snippet = snippet; }
    public Double getMinValue() { return minValue; }
    public void setMinValue(Double minValue) { this.minValue = minValue; }
    public Double getMaxValue() { return maxValue; }
    public void setMaxValue(Double maxValue) { this.maxValue = maxValue; }
    public FormTemplate getFormTemplate() { return formTemplate; }
    public void setFormTemplate(FormTemplate formTemplate) { this.formTemplate = formTemplate; }
}

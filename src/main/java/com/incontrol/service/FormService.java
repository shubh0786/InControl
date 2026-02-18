package com.incontrol.service;

import com.incontrol.model.FieldValue;
import com.incontrol.model.FormField;
import com.incontrol.model.FormSubmission;
import com.incontrol.model.FormTemplate;
import com.incontrol.model.User;
import com.incontrol.repository.FieldValueRepository;
import com.incontrol.repository.FormFieldRepository;
import com.incontrol.repository.FormSubmissionRepository;
import com.incontrol.repository.FormTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class FormService {

    private final FormTemplateRepository formTemplateRepository;
    private final FormFieldRepository formFieldRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final FieldValueRepository fieldValueRepository;

    @Autowired
    public FormService(FormTemplateRepository formTemplateRepository,
                       FormFieldRepository formFieldRepository,
                       FormSubmissionRepository formSubmissionRepository,
                       FieldValueRepository fieldValueRepository) {
        this.formTemplateRepository = formTemplateRepository;
        this.formFieldRepository = formFieldRepository;
        this.formSubmissionRepository = formSubmissionRepository;
        this.fieldValueRepository = fieldValueRepository;
    }

    public Optional<FormTemplate> findTemplateById(Long id) {
        return formTemplateRepository.findById(id);
    }

    public List<FormTemplate> findTemplatesBySite(Long siteId) {
        return formTemplateRepository.findBySiteId(siteId);
    }

    public FormTemplate saveTemplate(FormTemplate template) {
        return formTemplateRepository.save(template);
    }

    public void deleteTemplate(Long id) {
        formTemplateRepository.deleteById(id);
    }

    public FormSubmission submitForm(Long templateId, User submittedBy, String pin, Map<Long, String> fieldValues) {
        FormTemplate template = formTemplateRepository.findById(templateId)
                .orElseThrow(() -> new IllegalArgumentException("Form template not found: " + templateId));

        FormSubmission submission = new FormSubmission();
        submission.setFormTemplate(template);
        submission.setSubmittedBy(submittedBy);
        submission.setPinUsed(pin);

        submission = formSubmissionRepository.save(submission);

        for (Map.Entry<Long, String> entry : fieldValues.entrySet()) {
            FormField field = formFieldRepository.findById(entry.getKey())
                    .orElse(null);
            if (field != null) {
                FieldValue fv = new FieldValue(submission, field, entry.getValue());
                fieldValueRepository.save(fv);
            }
        }

        return submission;
    }

    public List<FormSubmission> findSubmissionsByTemplate(Long templateId) {
        return formSubmissionRepository.findByFormTemplateId(templateId);
    }

    public List<FormSubmission> findSubmissionsByUser(Long userId) {
        return formSubmissionRepository.findBySubmittedById(userId);
    }

    public long countSubmissions(Long templateId) {
        return formSubmissionRepository.countByFormTemplateId(templateId);
    }

    public Optional<FormSubmission> findSubmissionById(Long id) {
        return formSubmissionRepository.findById(id);
    }
}

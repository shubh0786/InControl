package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "training_modules")
public class TrainingModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 10000)
    private String content;

    private String category;
    private Integer passingScore = 70;
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @OneToMany(mappedBy = "trainingModule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<QuizQuestion> questions = new ArrayList<>();

    @OneToMany(mappedBy = "trainingModule")
    private List<TrainingRecord> records = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    public TrainingModule() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getPassingScore() { return passingScore; }
    public void setPassingScore(Integer passingScore) { this.passingScore = passingScore; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Organization getOrganization() { return organization; }
    public void setOrganization(Organization organization) { this.organization = organization; }
    public List<QuizQuestion> getQuestions() { return questions; }
    public void setQuestions(List<QuizQuestion> questions) { this.questions = questions; }
    public List<TrainingRecord> getRecords() { return records; }
    public void setRecords(List<TrainingRecord> records) { this.records = records; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Transient
    public Integer getQuestionCount() {
        return questions != null ? questions.size() : 0;
    }

    @Transient
    public Integer getCompletionRate() {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        long completedCount = records.stream()
                .filter(record -> record.getStatus() == TrainingRecord.Status.COMPLETED)
                .count();
        return (int) ((completedCount * 100) / records.size());
    }
}

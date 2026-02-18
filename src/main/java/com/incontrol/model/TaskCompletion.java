package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_completions")
public class TaskCompletion {

    public enum Status { PENDING, COMPLETED, OVERDUE, MISSED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scheduled_task_id", nullable = false)
    private ScheduledTask scheduledTask;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by_id")
    private User completedBy;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @Column(length = 1000)
    private String notes;

    private String pinUsed;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public TaskCompletion() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ScheduledTask getScheduledTask() { return scheduledTask; }
    public void setScheduledTask(ScheduledTask scheduledTask) { this.scheduledTask = scheduledTask; }
    public User getCompletedBy() { return completedBy; }
    public void setCompletedBy(User completedBy) { this.completedBy = completedBy; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getPinUsed() { return pinUsed; }
    public void setPinUsed(String pinUsed) { this.pinUsed = pinUsed; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

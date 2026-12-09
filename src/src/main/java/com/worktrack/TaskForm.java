package com.worktrack;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** The values typed into the task page. A plain class, so the page can read every field safely. */
public class TaskForm {
    @NotBlank @Size(max = 150)
    private String title;
    @Size(max = 4000)
    private String details;
    @NotNull
    private Long assigneeId;
    @NotNull
    private Status status;
    @NotNull
    private Priority priority;
    @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate due;

    public TaskForm() { }

    public TaskForm(String title, String details, Long assigneeId, Status status, Priority priority, LocalDate due) {
        this.title = title;
        this.details = details;
        this.assigneeId = assigneeId;
        this.status = status;
        this.priority = priority;
        this.due = due;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public LocalDate getDue() { return due; }
    public void setDue(LocalDate due) { this.due = due; }
}
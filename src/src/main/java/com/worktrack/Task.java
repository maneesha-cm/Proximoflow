package com.worktrack;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(length = 4000)
    private String details;
    @ManyToOne(optional = false)
    private User assignee;
    /** Which company this task belongs to. */
    @ManyToOne
    private Company company;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Status status;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Priority priority;
    @Column(nullable = false)
    private LocalDate due;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDetails() { return details; }
    public User getAssignee() { return assignee; }
    public Company getCompany() { return company; }
    public Status getStatus() { return status; }
    public Priority getPriority() { return priority; }
    public LocalDate getDue() { return due; }
    public void setStatus(Status status) { this.status = status; }
    public void setCompany(Company company) { this.company = company; }

    public void update(String title, String details, User assignee, Status status, Priority priority, LocalDate due) {
        this.title = title;
        this.details = details;
        this.assignee = assignee;
        this.status = status;
        this.priority = priority;
        this.due = due;
    }

    public boolean isOverdue() {
        return status != Status.DONE && due.isBefore(LocalDate.now());
    }
}
package com.worktrack;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** One person's check-in and check-out for one day. */
@Entity
@Table(name = "attendance", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "work_day"}))
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User user;
    @ManyToOne(optional = false)
    private Company company;
    @Column(name = "work_day", nullable = false)
    private LocalDate day;
    private LocalTime checkIn;
    private LocalTime checkOut;

    protected Attendance() { }

    public Attendance(User user, Company company, LocalDate day) {
        this.user = user;
        this.company = company;
        this.day = day;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Company getCompany() { return company; }
    public LocalDate getDay() { return day; }
    public LocalTime getCheckIn() { return checkIn; }
    public LocalTime getCheckOut() { return checkOut; }
    public void setCheckIn(LocalTime checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(LocalTime checkOut) { this.checkOut = checkOut; }

    /** Hours and minutes worked, such as "7h 30m". Empty until both times are known. */
    public String getWorkedText() {
        if (checkIn == null || checkOut == null || checkOut.isBefore(checkIn)) return "";
        Duration d = Duration.between(checkIn, checkOut);
        return d.toHours() + "h " + d.toMinutesPart() + "m";
    }
}
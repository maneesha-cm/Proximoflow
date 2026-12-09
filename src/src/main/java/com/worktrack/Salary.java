package com.worktrack;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** One person's pay for one month. */
@Entity
@Table(name = "salary", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "period"}))
public class Salary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User user;
    @ManyToOne(optional = false)
    private Company company;
    /** The month, written like 2026-12. */
    @Column(nullable = false, length = 7)
    private String period;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basic = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal bonus = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal deductions = BigDecimal.ZERO;
    private boolean paid;
    @Column(length = 200)
    private String note;

    protected Salary() { }

    public Salary(User user, Company company, String period) {
        this.user = user;
        this.company = company;
        this.period = period;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Company getCompany() { return company; }
    public String getPeriod() { return period; }
    public BigDecimal getBasic() { return basic; }
    public BigDecimal getBonus() { return bonus; }
    public BigDecimal getDeductions() { return deductions; }
    public boolean isPaid() { return paid; }
    public String getNote() { return note; }

    public BigDecimal getNet() { return basic.add(bonus).subtract(deductions); }

    public void update(BigDecimal basic, BigDecimal bonus, BigDecimal deductions, boolean paid, String note) {
        this.basic = basic;
        this.bonus = bonus;
        this.deductions = deductions;
        this.paid = paid;
        this.note = note;
    }
}
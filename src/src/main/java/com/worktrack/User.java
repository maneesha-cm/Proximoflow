package com.worktrack;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    private boolean active = true;
    /** The company this person works for. Empty for admins, who can open every company. */
    @ManyToOne
    private Company company;

    protected User() { }

    public User(String username, String name, String password, Role role) {
        this(username, name, password, role, null);
    }

    public User(String username, String name, String password, Role role, Company company) {
        this.username = username;
        this.name = name;
        this.password = password;
        this.role = role;
        this.company = company;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public Company getCompany() { return company; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(Role role) { this.role = role; }
    public void setActive(boolean active) { this.active = active; }
    public void setCompany(Company company) { this.company = company; }

    public String getInitials() {
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }
}
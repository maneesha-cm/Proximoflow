package com.worktrack;

import jakarta.persistence.*;

/** A customer or lead that one company keeps in its contacts list. */
@Entity
public class Contact {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Company company;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(length = 100)
    private String organisation;
    @Column(length = 30)
    private String phone;
    @Column(length = 120)
    private String email;
    @Column(length = 2000)
    private String notes;
    /** The team member who looks after this deal. */
    @ManyToOne
    private User owner;
    @Enumerated(EnumType.STRING) @Column(length = 20)
    private LeadSource source;
    @Enumerated(EnumType.STRING) @Column(length = 20)
    private ContactStage stage = ContactStage.NEW;

    protected Contact() { }

    public Contact(Company company) { this.company = company; }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public String getName() { return name; }
    public String getOrganisation() { return organisation; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getNotes() { return notes; }
    public User getOwner() { return owner; }
    public LeadSource getSource() { return source; }
    public ContactStage getStage() { return stage == null ? ContactStage.NEW : stage; }

    public void update(String name, String organisation, String phone, String email, String notes,
                       User owner, LeadSource source, ContactStage stage) {
        this.name = name;
        this.organisation = organisation;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.owner = owner;
        this.source = source;
        this.stage = stage;
    }
}
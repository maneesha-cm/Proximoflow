package com.worktrack;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The values typed into the contact page. */
public class ContactForm {
    @NotBlank @Size(max = 100)
    private String name;
    @Size(max = 100)
    private String organisation;
    @Size(max = 30)
    private String phone;
    @Email @Size(max = 120)
    private String email;
    @Size(max = 2000)
    private String notes;
    private Long ownerId;
    private LeadSource source;
    @NotNull
    private ContactStage stage = ContactStage.NEW;

    public ContactForm() { }

    public ContactForm(String name, String organisation, String phone, String email, String notes,
                       Long ownerId, LeadSource source, ContactStage stage) {
        this.name = name;
        this.organisation = organisation;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.ownerId = ownerId;
        this.source = source;
        this.stage = stage;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOrganisation() { return organisation; }
    public void setOrganisation(String organisation) { this.organisation = organisation; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public LeadSource getSource() { return source; }
    public void setSource(LeadSource source) { this.source = source; }
    public ContactStage getStage() { return stage; }
    public void setStage(ContactStage stage) { this.stage = stage; }
}
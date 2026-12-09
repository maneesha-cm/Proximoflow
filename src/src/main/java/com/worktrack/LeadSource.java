package com.worktrack;

/** Where a contact first came from. */
public enum LeadSource {
    WEBSITE("Website"), REFERRAL("Referral"), SOCIAL_MEDIA("Social media"), WHATSAPP("WhatsApp"),
    PHONE_CALL("Phone call"), EVENT("Event"), OTHER("Other");

    private final String label;

    LeadSource(String label) { this.label = label; }

    public String getLabel() { return label; }
}
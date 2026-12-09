package com.worktrack;

/** How far a deal has come. */
public enum ContactStage {
    NEW("New"), CONTACTED("Contacted"), MEETING("Meeting"), PROPOSAL("Proposal"), WON("Won"), LOST("Lost");

    private final String label;

    ContactStage(String label) { this.label = label; }

    public String getLabel() { return label; }
}
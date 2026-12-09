package com.worktrack;

public enum Status {
    TO_DO("To Do"), IN_PROGRESS("In Progress"), TESTING("Testing"), DONE("Done");

    private final String label;
    Status(String label) { this.label = label; }
    public String getLabel() { return label; }
}
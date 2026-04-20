package com.example.icleanwhere.model;

public class Personnel {
    private String name;
    private String location;
    private String shift;
    private String extension;
    private String description;
    private String status; // "Available" or "Busy"

    public Personnel() {} // needed for Jackson

    public Personnel(String name, String location, String shift, String extension, String description, String status) {
        this.name = name;
        this.location = location;
        this.shift = shift;
        this.extension = extension;
        this.description = description;
        this.status = (status != null) ? status : "Available";
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
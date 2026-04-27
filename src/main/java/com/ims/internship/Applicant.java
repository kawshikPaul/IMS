package com.ims.internship;

public class Applicant {
    private int id;
    private String name;
    private String university;
    private String subject;
    private String cgpa;
    private String skills;
    private String status;

    public Applicant(int id, String name, String university, String subject,
                     String cgpa, String skills, String status) {
        this.id = id;
        this.name = name;
        this.university = university;
        this.subject = subject;
        this.cgpa = cgpa;
        this.skills = skills;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getUniversity() { return university; }
    public String getSubject() { return subject; }
    public String getCgpa() { return cgpa; }
    public String getSkills() { return skills; }
    public String getStatus() { return status; }
}
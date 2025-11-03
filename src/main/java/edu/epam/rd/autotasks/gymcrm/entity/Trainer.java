package edu.epam.rd.autotasks.gymcrm.entity;

public class Trainer extends User{
    private String specialization;

    public Trainer(Long userId, String firstName, String lastName, String username, String password, String specialization) {
        // User base fields
        super(userId, firstName, lastName, username, password, true);

        // Trainer fields
        this.specialization = specialization;
    }

    public Trainer(){

    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}

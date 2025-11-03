package edu.epam.rd.autotasks.gymcrm.entity;

public class Trainer extends User{
    private String specialization;

    public Trainer(String specialization) {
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

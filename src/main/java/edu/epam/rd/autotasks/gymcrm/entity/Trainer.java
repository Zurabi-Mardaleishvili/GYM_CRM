package edu.epam.rd.autotasks.gymcrm.entity;

public class Trainer{
    private String specialization;
    User user;

    public Trainer(User user,String specialization) {
        this.specialization = specialization;
        this.user=user;
    }

    public Trainer(){

    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

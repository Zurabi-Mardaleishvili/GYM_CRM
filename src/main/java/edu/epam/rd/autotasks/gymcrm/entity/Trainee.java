package edu.epam.rd.autotasks.gymcrm.entity;


public class Trainee{
    private String dateOfBirth;
    private String address;
    User user;

    public Trainee(User user, String dateOfBirth, String address) {
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.user=user;
    }

    public Trainee() {

    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

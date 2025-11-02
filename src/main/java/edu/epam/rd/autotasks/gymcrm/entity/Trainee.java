package edu.epam.rd.autotasks.gymcrm.entity;


public class Trainee extends User{
    private String dateOfBirth;
    private String address;

    public Trainee(Long userId, String firstName, String lastName, String username, String password, boolean isActive, String dateOfBirth, String address) {
        super(userId, firstName, lastName, username, password, isActive);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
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
}

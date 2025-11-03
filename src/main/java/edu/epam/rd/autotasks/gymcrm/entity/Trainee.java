package edu.epam.rd.autotasks.gymcrm.entity;


public class Trainee extends User{
    private String dateOfBirth;
    private String address;

    public Trainee(Long userId, String firstName, String lastName, String username, String password, String dateOfBirth, String address) {
        // User base fields
        super(userId, firstName, lastName, username, password, true);

        // Trainee fields
        this.dateOfBirth = dateOfBirth;
        this.address = address;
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
}

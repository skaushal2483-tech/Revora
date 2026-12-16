package revora.model;

import revora.enums.MechanicSpecialization;

public class Mechanic {

    private String mechanicId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String password;
    private MechanicSpecialization specialization;
    private boolean active;

    public Mechanic(String mechanicId, String firstName, String lastName,
            String email, String phoneNumber, String password,
            MechanicSpecialization specialization) {

        this.mechanicId = mechanicId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.specialization = specialization;
        this.active = true;
    }

    public String getMechanicId() {
        return mechanicId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public MechanicSpecialization getSpecialization() {
        return specialization;
    }

    public boolean isActive() {
        return active;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setSpecialization(MechanicSpecialization specialization) {
        this.specialization = specialization;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
package com.poo.refaccionaria.models;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "users")
public class UserModel {

    @Id
    @UuidGenerator
    @Column(nullable = false, length = 36, updatable = false)
    private String id;

    @Column(nullable = false , length = 20)
    private String name;

    @Column(nullable = false, length = 20)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "active")
    private Boolean active = Boolean.TRUE;

    public UserModel() {
    }

    public UserModel(String id, String name, String lastName, String email, String password) {
        this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActive() {
        return !Boolean.FALSE.equals(active);
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getFullName() {
        String n = name == null ? "" : name;
        String ln = lastName == null ? "" : lastName;
        return (n + " " + ln).trim();
    }
}

package com.poo.refaccionaria.models;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "admin")
public class AdminModel {
    @Id
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private UserModel user;

    public AdminModel() {
    }

    public AdminModel(UserModel user) {
        this.user = user;
    }

    public UserModel getUser() {
        return user;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }

}

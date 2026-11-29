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

}

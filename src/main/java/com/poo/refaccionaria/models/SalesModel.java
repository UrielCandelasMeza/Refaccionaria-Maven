package com.poo.refaccionaria.models;


import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "sales")
public class SalesModel {

    @Id
    @UuidGenerator
    @Column(nullable = false, length = 36, updatable = false)
    private String id;

    @Column(nullable = false, updatable = false)
    private Instant dateTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationModel location;

    public SalesModel() {
    }

    public SalesModel(String id, Instant dateTime, LocationModel location) {
        this.id = id;
        this.dateTime = dateTime;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Instant getDateTime() {
        return dateTime;
    }

    public void setDateTime(Instant dateTime) {
        this.dateTime = dateTime;
    }

    public LocationModel getLocation() {
        return location;
    }

    public void setLocation(LocationModel location) {
        this.location = location;
    }
}

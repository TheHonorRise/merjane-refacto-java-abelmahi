package com.nimbleways.springboilerplate.entities;

import lombok.*;

import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "lead_time")
    private Integer leadTime;

    @Column(name = "available")
    private Integer available;

    @Column(name = "type")
    private String type;

    @Column(name = "name")
    private String name;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;

    @Transient
    public boolean hasStock() {
        return getAvailable() > 0;
    }

    @Transient
    public boolean isWithinCurrentSeason() {
        return LocalDate.now().isAfter(getSeasonStartDate()) && LocalDate.now().isBefore(getSeasonEndDate());
    }

    @Transient
    public boolean hasExpired() {
        return getExpiryDate().isBefore(LocalDate.now());
    }
}

package com.example.appliances.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "appliances")
@Getter
@Setter
@NoArgsConstructor
public class Appliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String brand;
    private String model;

    @Column(nullable = false)
    private LocalDate purchaseDate;

    private int warrantyMonths;

    @OneToMany(mappedBy = "appliance", cascade = CascadeType.REMOVE)
    @JsonIgnore
    private List<Note> notes;

    public LocalDate getWarrantyEnd() {
        return purchaseDate.plusMonths(warrantyMonths);
    }

    public boolean isUnderWarranty() {
        return !LocalDate.now().isAfter(getWarrantyEnd());
    }
}

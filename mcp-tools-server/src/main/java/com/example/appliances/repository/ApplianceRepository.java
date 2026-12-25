package com.example.appliances.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.appliances.entities.Appliance;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {
}

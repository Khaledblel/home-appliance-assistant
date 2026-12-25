package com.example.appliances.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.appliances.entities.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByApplianceIdOrderByNoteDateDesc(Long applianceId);
}

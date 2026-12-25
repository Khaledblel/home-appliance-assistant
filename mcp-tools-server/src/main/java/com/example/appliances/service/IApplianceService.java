package com.example.appliances.service;

import java.util.List;

import com.example.appliances.entities.Appliance;
import com.example.appliances.entities.Note;

public interface IApplianceService {

    Appliance saveAppliance(Appliance appliance);
    Appliance getApplianceById(Long id);
    List<Appliance> getAllAppliances();
    Appliance updateAppliance(Long id, Appliance appliance);
    void deleteAppliance(Long id);

    List<Note> getNotes(Long applianceId);
    Note addNote(Long applianceId, Note note);
    void deleteNote(Long id);
}

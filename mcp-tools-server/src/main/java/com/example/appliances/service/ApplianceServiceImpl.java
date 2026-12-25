package com.example.appliances.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.appliances.entities.Appliance;
import com.example.appliances.entities.Note;
import com.example.appliances.repository.ApplianceRepository;
import com.example.appliances.repository.NoteRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ApplianceServiceImpl implements IApplianceService {

    private final ApplianceRepository applianceRepository;
    private final NoteRepository noteRepository;

    @Override
    public Appliance saveAppliance(Appliance appliance) {
        return applianceRepository.save(appliance);
    }

    @Override
    public Appliance getApplianceById(Long id) {
        return applianceRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appliance not found with id: " + id));
    }

    @Override
    public List<Appliance> getAllAppliances() {
        return applianceRepository.findAll();
    }

    @Override
    public Appliance updateAppliance(Long id, Appliance appliance) {
        Appliance existing = getApplianceById(id);
        existing.setType(appliance.getType());
        existing.setBrand(appliance.getBrand());
        existing.setModel(appliance.getModel());
        existing.setPurchaseDate(appliance.getPurchaseDate());
        existing.setWarrantyMonths(appliance.getWarrantyMonths());
        return applianceRepository.save(existing);
    }

    @Override
    public void deleteAppliance(Long id) {
        applianceRepository.deleteById(id);
    }

    @Override
    public List<Note> getNotes(Long applianceId) {
        return noteRepository.findByApplianceIdOrderByNoteDateDesc(applianceId);
    }

    @Override
    public Note addNote(Long applianceId, Note note) {
        note.setAppliance(getApplianceById(applianceId));
        return noteRepository.save(note);
    }

    @Override
    public void deleteNote(Long id) {
        noteRepository.deleteById(id);
    }
}

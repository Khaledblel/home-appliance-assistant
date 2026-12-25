package com.example.appliances.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.appliances.entities.Appliance;
import com.example.appliances.entities.Note;
import com.example.appliances.service.IApplianceService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class ApplianceController {

    private final IApplianceService applianceService;

    @GetMapping("/appliances")
    public List<Appliance> getAllAppliances() {
        return applianceService.getAllAppliances();
    }

    @PostMapping("/appliances")
    public Appliance saveAppliance(@RequestBody Appliance appliance) {
        return applianceService.saveAppliance(appliance);
    }

    @PutMapping("/appliances/{id}")
    public Appliance updateAppliance(@PathVariable Long id, @RequestBody Appliance appliance) {
        return applianceService.updateAppliance(id, appliance);
    }

    @DeleteMapping("/appliances/{id}")
    public void deleteAppliance(@PathVariable Long id) {
        applianceService.deleteAppliance(id);
    }

    @GetMapping("/appliances/{id}/notes")
    public List<Note> getNotes(@PathVariable Long id) {
        return applianceService.getNotes(id);
    }

    @PostMapping("/appliances/{id}/notes")
    public Note addNote(@PathVariable Long id, @RequestBody Note note) {
        return applianceService.addNote(id, note);
    }

    @DeleteMapping("/notes/{id}")
    public void deleteNote(@PathVariable Long id) {
        applianceService.deleteNote(id);
    }
}

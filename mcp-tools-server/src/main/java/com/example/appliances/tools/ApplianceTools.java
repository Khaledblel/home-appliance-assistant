package com.example.appliances.tools;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.example.appliances.entities.Appliance;
import com.example.appliances.entities.Note;
import com.example.appliances.repository.ApplianceRepository;
import com.example.appliances.repository.NoteRepository;

@Component
public class ApplianceTools {

    private final ApplianceRepository applianceRepository;
    private final NoteRepository noteRepository;

    public ApplianceTools(ApplianceRepository applianceRepository, NoteRepository noteRepository) {
        this.applianceRepository = applianceRepository;
        this.noteRepository = noteRepository;
    }

    @McpTool(name = "listAppliances", description = """
            Lists the user's registered appliances: id, type, brand, model, purchase date, end of warranty and
            whether the warranty is still valid. Use it for any question about the user's appliances, a purchase
            or a warranty, and to find an appliance's id before calling readNotes or searchManuals.
            It does not contain the manuals. Do not use it for a greeting.
            """)
    public List<Appliance> listAppliances() {
        System.out.println("listAppliances");
        return applianceRepository.findAll();
    }

    @McpTool(name = "readNotes", description = """
            Reads the user's own notes about one appliance: maintenance done, past faults, repairs.
            Use it when the question is about what the user did or wrote down.
            Do not use it for a procedure or an error code: the answer is in the manual.
            """)
    public List<Note> readNotes(
            @McpToolParam(description = "Id of the appliance, given by listAppliances", required = true) Long applianceId) {
        System.out.println("readNotes : " + applianceId);
        return noteRepository.findByApplianceIdOrderByNoteDateDesc(applianceId);
    }
}

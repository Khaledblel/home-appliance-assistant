package com.example.knowledge.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.knowledge.rag.RagIngestionService;
import com.example.knowledge.rag.RagIngestionService.Manual;

@RestController
@RequestMapping("/manuals")
public class ManualController {

    private final RagIngestionService ragIngestionService;

    public ManualController(RagIngestionService ragIngestionService) {
        this.ragIngestionService = ragIngestionService;
    }

    @GetMapping
    public List<Manual> listManuals() throws IOException {
        return ragIngestionService.listManuals();
    }

    @PostMapping("/{applianceId}")
    public void ingestManual(@PathVariable Long applianceId, @RequestParam String appliance,
                             @RequestParam MultipartFile file) throws IOException {
        ragIngestionService.ingestManual(applianceId, appliance, file);
    }

    @GetMapping(value = "/{applianceId}/{file}", produces = MediaType.APPLICATION_PDF_VALUE)
    public Resource openManual(@PathVariable Long applianceId, @PathVariable String file) {
        return ragIngestionService.openManual(applianceId, file);
    }

    @DeleteMapping("/{applianceId}/{file}")
    public void deleteManual(@PathVariable Long applianceId, @PathVariable String file) throws IOException {
        ragIngestionService.deleteManual(applianceId, file);
    }

    @DeleteMapping("/{applianceId}")
    public void deleteManuals(@PathVariable Long applianceId) throws IOException {
        ragIngestionService.deleteManuals(applianceId);
    }
}

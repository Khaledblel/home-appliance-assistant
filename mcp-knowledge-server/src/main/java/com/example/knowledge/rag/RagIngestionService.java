package com.example.knowledge.rag;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RagIngestionService {

    public record Manual(Long applianceId, String file) {
    }

    private final SimpleVectorStore vectorStore;
    private final File saved;
    private final Path manuals;
    private final int chunkSize;
    private final int chunkOverlap;

    public RagIngestionService(SimpleVectorStore vectorStore,
                               @Value("${rag.folder}/vector-store.json") File saved,
                               @Value("${rag.folder}/manuals") Path manuals,
                               @Value("${rag.chunk-size}") int chunkSize,
                               @Value("${rag.chunk-overlap}") int chunkOverlap) {
        this.vectorStore = vectorStore;
        this.saved = saved;
        this.manuals = manuals;
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;
    }

    public void ingestManual(Long applianceId, String appliance, MultipartFile upload) throws IOException {
        String file = cleanName(upload.getOriginalFilename());

        // 1. EXTRACT: read the PDF, one Document per page
        List<Document> documents = readPages(applianceId, appliance, file, upload.getBytes());

        // 2. TRANSFORM: split the pages into chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(chunkSize)
            .withChunkOverlap(chunkOverlap)
            .build();
        List<Document> chunks = splitter.apply(documents);
        System.out.println("Chunks generated : " + chunks.size() + " (" + file + ")");

        // 3. LOAD: store the chunks, in place of the old ones if the manual was already there
        vectorStore.delete("applianceId == %d && file_name == '%s'".formatted(applianceId, file));
        vectorStore.add(chunks);
        saveStore();

        // Keep the PDF, so the UI can open it
        Files.createDirectories(path(applianceId, file).getParent());
        Files.write(path(applianceId, file), upload.getBytes());
    }

    public List<Manual> listManuals() throws IOException {
        if (!Files.exists(manuals)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(manuals)) {
            return paths.filter(Files::isRegularFile)
                .map(path -> new Manual(Long.valueOf(path.getParent().getFileName().toString()), path.getFileName().toString()))
                .toList();
        }
    }

    public Resource openManual(Long applianceId, String file) {
        Resource pdf = new FileSystemResource(path(applianceId, file));
        if (!pdf.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Manual not found: " + file);
        }
        return pdf;
    }

    public void deleteManual(Long applianceId, String file) throws IOException {
        vectorStore.delete("applianceId == %d && file_name == '%s'".formatted(applianceId, file));
        saveStore();
        Files.deleteIfExists(path(applianceId, file));
    }

    public void deleteManuals(Long applianceId) throws IOException {
        vectorStore.delete("applianceId == " + applianceId);
        saveStore();
        FileSystemUtils.deleteRecursively(manuals.resolve(applianceId.toString()));
    }

    private List<Document> readPages(Long applianceId, String appliance, String file, byte[] pdf) throws IOException {
        List<Document> documents = new ArrayList<>();
        int characters = 0;
        try (PDDocument document = Loader.loadPDF(pdf)) {
            PDFTextStripper stripper = new PDFTextStripper();
            for (int page = 1; page <= document.getNumberOfPages(); page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String text = stripper.getText(document).strip();
                characters += text.length();
                if (!text.isEmpty()) {
                    documents.add(new Document(text, Map.of("applianceId", applianceId, "appliance", appliance,
                            "file_name", file, "page_number", page)));
                }
            }
            if (characters < 200 * document.getNumberOfPages()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        file + " has too little text. It is probably a scan.");
            }
        }
        return documents;
    }

    private void saveStore() {
        vectorStore.save(saved);
    }

    private String cleanName(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private Path path(Long applianceId, String file) {
        return manuals.resolve(applianceId.toString()).resolve(file);
    }
}

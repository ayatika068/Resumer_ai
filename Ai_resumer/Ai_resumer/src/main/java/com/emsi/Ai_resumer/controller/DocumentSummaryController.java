package com.emsi.Ai_resumer.controller;

import com.emsi.Ai_resumer.entity.DocumentSummary;
import com.emsi.Ai_resumer.service.DocumentSummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentSummaryController {

    private final DocumentSummaryService documentSummaryService;

    public DocumentSummaryController(DocumentSummaryService documentSummaryService) {
        this.documentSummaryService = documentSummaryService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadAndSummarize(@RequestParam("file") MultipartFile file) {
        try {
            DocumentSummary summary = documentSummaryService.processAndSummarizeDocument(file);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du traitement : " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentSummary>> getAllSummaries() {
        return ResponseEntity.ok(documentSummaryService.getAllSummaries());
    }
}

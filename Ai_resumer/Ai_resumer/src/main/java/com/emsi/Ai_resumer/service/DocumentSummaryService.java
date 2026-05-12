package com.emsi.Ai_resumer.service;

import com.emsi.Ai_resumer.entity.DocumentSummary;
import com.emsi.Ai_resumer.repository.DocumentSummaryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentSummaryService {

    private final DocumentSummaryRepository repository;
    private final ChatClient chatClient;

    public DocumentSummaryService(DocumentSummaryRepository repository, ChatClient.Builder chatClientBuilder) {
        this.repository = repository;
        this.chatClient = chatClientBuilder.build();
    }

    public DocumentSummary processAndSummarizeDocument(MultipartFile file) throws IOException {
        // 1.
        //
        //Extraction Tika
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
        TikaDocumentReader tikaReader = new TikaDocumentReader(resource);
        List<Document> documents = tikaReader.get();
        String extractedContent = documents.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n"));

        //  Résumé IA
        String aiSummary;
        try {
            String prompt = "Fais un résumé clair et concis du texte suivant :\n\n" + extractedContent;
            aiSummary = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            System.err.println("Erreur avec l'API OpenAI (Clé manquante ou invalide). Utilisation d'un résumé simulé.");
            aiSummary = "Ceci est un résumé généré localement pour tester l'interface car aucune clé API valide n'a été configurée.\n\nVoici le début du document :\n" +
                        (extractedContent.length() > 200 ? extractedContent.substring(0, 200) + "..." : extractedContent);
        }

        // Enregistrement en base de données
        DocumentSummary documentSummary = new DocumentSummary();
        documentSummary.setOriginalFileName(file.getOriginalFilename());
        documentSummary.setExtractedContent(extractedContent);
        documentSummary.setAiSummary(aiSummary);

        return repository.save(documentSummary);
    }

    public List<DocumentSummary> getAllSummaries() {
        return repository.findAll();
    }
}

package com.enterprise.governance.document;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class DocumentService {
    private final Path storageRoot;
    private final Tika tika = new Tika();

    public DocumentService(@Value("${app.storage.root:./data/uploads}") String root) {
        this.storageRoot = Path.of(root).toAbsolutePath().normalize();
    }

    public StoredDocument storeAndExtract(MultipartFile file) {
        try {
            Files.createDirectories(storageRoot);
            String safe = file.getOriginalFilename() == null ? "brd" : file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = storageRoot.resolve(UUID.randomUUID() + "-" + safe);
            file.transferTo(target);
            try (InputStream in = Files.newInputStream(target)) {
                String text = tika.parseToString(in);
                if (text == null || text.isBlank())
                    throw new IllegalArgumentException("No extractable text found in uploaded BRD");
                return new StoredDocument(target.toString(), safe, text);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to store or parse BRD", e);
        }
    }

    public record StoredDocument(String path, String originalName, String text) {
    }
}

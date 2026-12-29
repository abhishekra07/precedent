package com.codelabs.precedent.ingestion;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final KnowledgeLoader loader;
    private final DocumentChunker chunker;
    private final IndexCatalog catalog;
    private final VectorStore vectorStore;
    private final AtomicBoolean running = new AtomicBoolean();

    IngestionService(KnowledgeLoader loader, DocumentChunker chunker, IndexCatalog catalog, VectorStore vectorStore) {
        this.loader = loader;
        this.chunker = chunker;
        this.catalog = catalog;
        this.vectorStore = vectorStore;
    }

    public IngestionReport ingest() {
        if (!running.compareAndSet(false, true)) {
            throw new IngestionInProgressException();
        }
        try {
            return synchronise();
        } finally {
            running.set(false);
        }
    }

    private IngestionReport synchronise() {
        List<KnowledgeDocument> documents = loader.load();
        if (documents.isEmpty()) {
            throw new IllegalStateException("No documents found, index left untouched");
        }
        Set<String> ids = documents.stream().map(KnowledgeDocument::id).collect(Collectors.toSet());
        if (ids.size() != documents.size()) {
            throw new IllegalStateException("Duplicate doc_id in knowledge directory");
        }

        var indexed = catalog.indexedHashes();
        var filter = new FilterExpressionBuilder();
        int added = 0;
        int updated = 0;
        int unchanged = 0;
        int removed = 0;
        int chunksWritten = 0;

        for (KnowledgeDocument document : documents) {
            Set<String> existing = indexed.get(document.id());
            if (Set.of(document.hash()).equals(existing)) {
                unchanged++;
                continue;
            }
            List<Document> chunks = chunker.chunk(document);
            vectorStore.add(chunks);
            if (existing == null) {
                added++;
            } else {
                vectorStore.delete(filter.and(
                        filter.eq("doc_id", document.id()),
                        filter.ne("doc_hash", document.hash())).build());
                updated++;
            }
            chunksWritten += chunks.size();
            log.info("Indexed {} ({} chunks)", document.source(), chunks.size());
        }

        for (String id : indexed.keySet()) {
            if (!ids.contains(id)) {
                vectorStore.delete(filter.eq("doc_id", id).build());
                removed++;
                log.info("Removed {}", id);
            }
        }

        var report = new IngestionReport(added, updated, unchanged, removed, chunksWritten);
        log.info("Ingestion complete: {}", report);
        return report;
    }
}

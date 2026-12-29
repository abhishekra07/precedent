package com.codelabs.precedent.ingestion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.WithPayloadSelectorFactory;
import io.qdrant.client.grpc.Points.ScrollPoints;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class IndexCatalog {

    private final QdrantClient client;
    private final String collection;

    IndexCatalog(QdrantClient client,
            @Value("${spring.ai.vectorstore.qdrant.collection-name}") String collection) {
        this.client = client;
        this.collection = collection;
    }

    Map<String, Set<String>> indexedHashes() {
        Map<String, Set<String>> hashes = new HashMap<>();
        var request = ScrollPoints.newBuilder()
                .setCollectionName(collection)
                .setLimit(256)
                .setWithPayload(WithPayloadSelectorFactory.enable(true));
        try {
            while (true) {
                var response = client.scrollAsync(request.build()).get();
                response.getResultList().forEach(point -> hashes
                        .computeIfAbsent(point.getPayloadMap().get("doc_id").getStringValue(), id -> new HashSet<>())
                        .add(point.getPayloadMap().get("doc_hash").getStringValue()));
                if (!response.hasNextPageOffset()) {
                    return hashes;
                }
                request.setOffset(response.getNextPageOffset());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading the index", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Cannot read the index", e);
        }
    }
}

package com.codelabs.precedent.retrieval;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class DenseRetriever implements Retriever {

    private final VectorStore vectorStore;
    private final int topK;

    DenseRetriever(VectorStore vectorStore, @Value("${precedent.retrieval.top-k}") int topK) {
        this.vectorStore = vectorStore;
        this.topK = topK;
    }

    @Override
    public List<Document> retrieve(String query) {
        return vectorStore.similaritySearch(SearchRequest.builder()
                .query(query)
                .topK(topK)
                .filterExpression(new FilterExpressionBuilder().ne("status", "deprecated").build())
                .build());
    }
}

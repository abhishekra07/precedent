package com.codelabs.precedent.retrieval;

import java.util.List;

import org.springframework.ai.document.Document;

public interface Retriever {

    List<Document> retrieve(String query);
}

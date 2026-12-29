package com.codelabs.precedent.ingestion;

import java.util.Map;

record KnowledgeDocument(String id, String hash, String source, String body, Map<String, Object> metadata) {
}

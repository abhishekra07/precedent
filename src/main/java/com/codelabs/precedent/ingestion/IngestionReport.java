package com.codelabs.precedent.ingestion;

public record IngestionReport(int added, int updated, int unchanged, int removed, int chunksWritten) {
}

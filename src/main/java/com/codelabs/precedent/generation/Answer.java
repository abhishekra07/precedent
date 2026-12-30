package com.codelabs.precedent.generation;

import java.util.List;

public record Answer(boolean answered, String answer, List<Source> sources) {

    public record Source(String docId, String source, String section, Double score) {
    }
}

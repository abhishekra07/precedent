package com.codelabs.precedent.ingestion;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

@Component
class DocumentChunker {

    private final TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(400).build();

    List<Document> chunk(KnowledgeDocument document) {
        var config = MarkdownDocumentReaderConfig.builder()
                .withIncludeCodeBlock(true)
                .withAdditionalMetadata(document.metadata())
                .build();
        var resource = new ByteArrayResource(document.body().getBytes(StandardCharsets.UTF_8));
        List<Document> chunks = splitter.apply(new MarkdownDocumentReader(resource, config).get());

        List<Document> result = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            String key = document.id() + ":" + document.hash() + ":" + i;
            result.add(Document.builder()
                    .id(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString())
                    .text(chunks.get(i).getText())
                    .metadata(chunks.get(i).getMetadata())
                    .build());
        }
        return result;
    }
}

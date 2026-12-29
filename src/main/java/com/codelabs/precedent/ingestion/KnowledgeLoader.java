package com.codelabs.precedent.ingestion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

@Component
class KnowledgeLoader {

    private static final String PIPELINE_VERSION = "v1:markdown:400:text-embedding-3-small";
    private static final Pattern FRONT_MATTER = Pattern.compile("\\A---\\R(.*?)\\R---\\R(.*)\\z", Pattern.DOTALL);
    private static final List<String> REQUIRED = List.of("doc_id", "type", "service", "status", "updated_at");

    private final Path root;
    private final SecretMasker masker;

    KnowledgeLoader(@Value("${precedent.knowledge-dir}") Path root, SecretMasker masker) {
        this.root = root;
        this.masker = masker;
    }

    List<KnowledgeDocument> load() {
        try (var paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".md"))
                    .filter(path -> !path.getFileName().toString().startsWith("_"))
                    .sorted()
                    .map(this::parse)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read knowledge directory " + root.toAbsolutePath(), e);
        }
    }

    private KnowledgeDocument parse(Path path) {
        String raw = read(path);
        Matcher matcher = FRONT_MATTER.matcher(raw);
        if (!matcher.matches()) {
            throw new IllegalStateException("Missing front matter: " + path);
        }
        Map<String, Object> header = new Yaml(new SafeConstructor(new LoaderOptions())).load(matcher.group(1));
        Map<String, Object> metadata = new HashMap<>();
        for (String key : REQUIRED) {
            Object value = header.get(key);
            if (value == null) {
                throw new IllegalStateException("Missing '" + key + "' in " + path);
            }
            metadata.put(key, value.toString());
        }
        String source = root.relativize(path).toString().replace('\\', '/');
        String hash = sha256(PIPELINE_VERSION + raw);
        metadata.put("source", source);
        metadata.put("doc_hash", hash);
        return new KnowledgeDocument((String) metadata.get("doc_id"), hash, source,
                masker.mask(matcher.group(2)), metadata);
    }

    private String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    private String sha256(String value) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

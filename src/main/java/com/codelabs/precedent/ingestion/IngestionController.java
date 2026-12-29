package com.codelabs.precedent.ingestion;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/ingestion")
class IngestionController {

    private final IngestionService service;

    IngestionController(IngestionService service) {
        this.service = service;
    }

    @PostMapping
    IngestionReport ingest() {
        return service.ingest();
    }
}

package com.codelabs.precedent.api;

import com.codelabs.precedent.generation.Answer;
import com.codelabs.precedent.generation.AnswerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class AskController {

    private static final int MAX_LENGTH = 2000;

    private record AskRequest(String question) {
    }

    private final AnswerService service;

    AskController(AnswerService service) {
        this.service = service;
    }

    @PostMapping("/api/ask")
    Answer ask(@RequestBody AskRequest request) {
        String question = request.question();
        if (question == null || question.isBlank() || question.length() > MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question must be 1 to 2000 characters");
        }
        return service.ask(question.strip());
    }
}

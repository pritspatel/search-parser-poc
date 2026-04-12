package com.example.searchparser.api;

import com.example.searchparser.model.ParseRequest;
import com.example.searchparser.model.ParseResult;
import com.example.searchparser.service.QueryParserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ParseController {

    private final QueryParserService parserService;

    public ParseController(QueryParserService parserService) {
        this.parserService = parserService;
    }

    @PostMapping("/parse")
    public ResponseEntity<ParseResult> parse(@Valid @RequestBody ParseRequest request) {
        return ResponseEntity.ok(parserService.parse(request));
    }
}

package com.eventstorming.export.adapter.rest;

import com.eventstorming.export.adapter.persistence.SpringDataExportRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/boards")
public class ExportController {

    private final SpringDataExportRepository exports;

    public ExportController(SpringDataExportRepository exports) {
        this.exports = exports;
    }

    @GetMapping(value = "/{id}/export", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getExport(@PathVariable String id) {
        return exports.findById(id)
                .map(e -> ResponseEntity.ok(e.getMermaid()))
                .orElse(ResponseEntity.notFound().build());
    }
}

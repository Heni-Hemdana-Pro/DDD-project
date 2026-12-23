package com.eventstorming.export.adapter.rest;

import com.eventstorming.export.adapter.persistence.SpringDataExportRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/boards")
@Tag(name = "Exports", description = "Retrieve generated board diagrams.")
public class ExportController {

    private final SpringDataExportRepository exports;

    public ExportController(SpringDataExportRepository exports) {
        this.exports = exports;
    }

    @GetMapping(value = "/{id}/export", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Get a board's Mermaid export")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mermaid diagram returned."),
            @ApiResponse(responseCode = "404", description = "Export not found for the board.")
    })
    public ResponseEntity<String> getExport(@PathVariable String id) {
        return exports.findById(id)
                .map(e -> ResponseEntity.ok(e.getMermaid()))
                .orElse(ResponseEntity.notFound().build());
    }
}

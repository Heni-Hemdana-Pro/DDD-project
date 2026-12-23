package com.eventstorming.modeling.adapter.rest;

import com.eventstorming.modeling.adapter.persistence.SpringDataLinkViewRepository;
import com.eventstorming.modeling.adapter.persistence.SpringDataNoteViewRepository;
import com.eventstorming.modeling.domain.ModelLinter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/boards")
@Tag(name = "Model validation", description = "Lint board models and inspect validation findings.")
public class LintController {

    private final SpringDataNoteViewRepository noteRepo;
    private final SpringDataLinkViewRepository linkRepo;
    private final ModelLinter linter;

    public LintController(SpringDataNoteViewRepository noteRepo,
                          SpringDataLinkViewRepository linkRepo,
                          ModelLinter linter) {
        this.noteRepo = noteRepo;
        this.linkRepo = linkRepo;
        this.linter = linter;
    }

    @GetMapping("/{id}/lint")
    @Operation(summary = "Lint a board model")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Validation result returned.")
    })
    public Map<String, Object> lint(@PathVariable String id) {
        List<ModelLinter.Note> notes = noteRepo.findByBoardId(id).stream()
                .map(n -> new ModelLinter.Note(n.getId(), n.getKind(), n.getText())).toList();
        List<ModelLinter.Link> links = linkRepo.findByBoardId(id).stream()
                .map(l -> new ModelLinter.Link(l.getFromNoteId(), l.getToNoteId())).toList();
        List<String> findings = linter.lint(notes, links);
        return Map.of("boardId", id, "valid", findings.isEmpty(), "findings", findings);
    }
}

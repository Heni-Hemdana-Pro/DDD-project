package com.eventstorming.export.adapter.renderer;

import com.eventstorming.contracts.BoardSnapshot;
import com.eventstorming.export.application.DiagramRenderer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// Adaptateur de rendu Mermaid protégé par Resilience4j (invisible pour domain/application)
@Component
public class MermaidRenderer implements DiagramRenderer {

    private final boolean fail;

    public MermaidRenderer(@Value("${renderer.fail:false}") boolean fail) {
        this.fail = fail;
    }

    @Override
    @CircuitBreaker(name = "mermaidRenderer", fallbackMethod = "unavailable")
    @Retry(name = "mermaidRenderer")
    public String render(BoardSnapshot snapshot) {
        if (fail) {
            throw new IllegalStateException("Mermaid renderer failure simulated (renderer.fail=true)");
        }
        StringBuilder sb = new StringBuilder("flowchart LR\n");
        for (BoardSnapshot.NoteData note : snapshot.notes()) {
            sb.append("  ").append(note.id()).append("[\"")
                    .append(note.kind()).append(": ").append(note.text()).append("\"]\n");
        }
        for (BoardSnapshot.LinkData link : snapshot.links()) {
            sb.append("  ").append(link.fromNoteId()).append(" --> ").append(link.toNoteId()).append("\n");
        }
        return sb.toString();
    }

    @SuppressWarnings("unused")
    private String unavailable(BoardSnapshot snapshot, Throwable cause) {
        throw new DiagramRenderer.RendererUnavailable("Renderer unavailable: " + cause.getMessage());
    }
}

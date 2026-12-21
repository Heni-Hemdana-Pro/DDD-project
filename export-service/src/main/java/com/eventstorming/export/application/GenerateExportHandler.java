package com.eventstorming.export.application;

import com.eventstorming.contracts.BoardSnapshot;
import com.eventstorming.export.domain.ExportedDiagram;

public class GenerateExportHandler {

    private final DiagramRenderer renderer;

    public GenerateExportHandler(DiagramRenderer renderer) {
        this.renderer = renderer;
    }

    public ExportResult handle(BoardSnapshot snapshot) {
        try {
            String mermaid = renderer.render(snapshot);
            return new ExportResult.Success(new ExportedDiagram(snapshot.boardId(), mermaid));
        } catch (DiagramRenderer.RendererUnavailable e) {
            return new ExportResult.Failure(snapshot.boardId(), e.getMessage());
        }
    }

    public sealed interface ExportResult {
        record Success(ExportedDiagram diagram) implements ExportResult {}
        record Failure(String boardId, String reason) implements ExportResult {}
    }
}

package com.eventstorming.contracts;

import java.util.List;

// Commandes et réponses du saga FinalizeBoard
public record SagaMessages() {

    public record ValidateModel(String sagaId, String boardId) {}
    public record ModelValidated(String sagaId, String boardId) {}
    public record ModelRejected(String sagaId, String boardId, List<String> findings) {}

    public record GenerateExport(String sagaId, BoardSnapshot snapshot) {}
    public record ExportGenerated(String sagaId, String boardId) {}
    public record ExportFailed(String sagaId, String boardId, String reason) {}
}

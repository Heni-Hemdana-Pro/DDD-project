package com.eventstorming.contracts;

import java.util.List;

// Snapshot complet du board transmis à Export dans GenerateExport
public record BoardSnapshot(
        String boardId,
        String name,
        List<NoteData> notes,
        List<LinkData> links
) {
    public record NoteData(String id, String kind, String text) {}
    public record LinkData(String fromNoteId, String toNoteId) {}
}

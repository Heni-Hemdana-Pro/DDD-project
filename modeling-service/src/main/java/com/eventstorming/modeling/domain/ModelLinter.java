package com.eventstorming.modeling.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ModelLinter {

    public record Note(String id, String kind, String text) {}
    public record Link(String fromNoteId, String toNoteId) {}

    public List<String> lint(List<Note> notes, List<Link> links) {
        List<String> findings = new ArrayList<>();
        findings.addAll(checkEventPastTense(notes));
        findings.addAll(checkCommandHasEvent(notes, links));
        return findings;
    }

    private List<String> checkEventPastTense(List<Note> notes) {
        List<String> findings = new ArrayList<>();
        for (Note note : notes) {
            if ("EVENT".equals(note.kind()) && !isPastTense(note.text())) {
                findings.add("EventPastTense: '" + note.text() + "' should be in past tense");
            }
        }
        return findings;
    }

    private boolean isPastTense(String text) {
        String lower = text.trim().toLowerCase();
        return lower.endsWith("é") || lower.endsWith("és")
                || lower.endsWith("ée") || lower.endsWith("ées")
                || lower.endsWith("ed");
    }

    private List<String> checkCommandHasEvent(List<Note> notes, List<Link> links) {
        Set<String> eventIds = notes.stream()
                .filter(n -> "EVENT".equals(n.kind()))
                .map(Note::id)
                .collect(Collectors.toSet());
        List<String> findings = new ArrayList<>();
        for (Note note : notes) {
            if ("COMMAND".equals(note.kind()) && !linksToEvent(note.id(), links, eventIds)) {
                findings.add("CommandHasEvent: '" + note.text() + "' must lead to at least one EVENT");
            }
        }
        return findings;
    }

    private boolean linksToEvent(String commandId, List<Link> links, Set<String> eventIds) {
        return links.stream()
                .anyMatch(l -> l.fromNoteId().equals(commandId) && eventIds.contains(l.toNoteId()));
    }
}

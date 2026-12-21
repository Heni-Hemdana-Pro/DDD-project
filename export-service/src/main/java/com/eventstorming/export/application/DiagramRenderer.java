package com.eventstorming.export.application;

import com.eventstorming.contracts.BoardSnapshot;

public interface DiagramRenderer {

    String render(BoardSnapshot snapshot);

    class RendererUnavailable extends RuntimeException {
        public RendererUnavailable(String message) {
            super(message);
        }
    }
}

package org.example.wemadang.overlay.dto;

import org.example.wemadang.game.domain.GameCategory;
import org.example.wemadang.game.domain.GameSort;

public record OverlayState(OverlayMessageType type,
                           GameCategory category,
                           GameSort sort,
                           String keyword,
                           Integer page,
                           Long gameId) {
}

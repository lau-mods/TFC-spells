package net.claustra01.tfcspells.loot;

import java.util.List;

public record EquipmentKind(List<String> unfinishedShapes, List<String> finishedShapes) {
    public boolean hasUnfinishedShapes() {
        return !unfinishedShapes.isEmpty();
    }
}

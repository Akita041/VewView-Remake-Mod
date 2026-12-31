package lk.vexview.client.inventory;

import lk.vexview.core.protocol.v3.dto.inventory.InventoryExtra;

/**
 * Holds the current server-pushed inventory extra payload.
 */
public final class InventoryExtraManager {
    private static InventoryExtra current;

    private InventoryExtraManager() {
    }

    public static synchronized boolean apply(InventoryExtra next) {
        if (next == null) {
            return false;
        }
        if (current != null) {
            if (!current.viewInstanceId().equals(next.viewInstanceId())) {
                return false;
            }
            if (next.updateSeq() <= current.updateSeq()) {
                return false;
            }
        }
        current = next;
        return true;
    }

    public static synchronized void clear() {
        current = null;
    }
}

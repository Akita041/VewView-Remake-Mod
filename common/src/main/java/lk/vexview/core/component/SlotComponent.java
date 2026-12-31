package lk.vexview.core.component;

import lk.vexview.core.protocol.v3.dto.inventory.ItemData;

public class SlotComponent extends AbstractComponent {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private int slotIndex = -1;
    private boolean dragIn;
    private boolean dragOut;
    private String itemId;
    private byte[] itemBytes;
    private ItemData itemData;
    private boolean takeBackOnClose;

    public SlotComponent() {
    }

    public SlotComponent(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override public final String getId() { return this.id; }
    @Override public final int getX() { return this.x; }
    @Override public final int getY() { return this.y; }
    @Override public final int getWidth() { return this.width; }
    @Override public final int getHeight() { return this.height; }
    
    @Override public final String getTypeTag() { return "slot"; }

    public final void setId(String id) { this.id = id; }
    public final void setX(int x) { this.x = x; }
    public final void setY(int y) { this.y = y; }
    public final int getSlotIndex() { return this.slotIndex; }
    public final void setSlotIndex(int slotIndex) {
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slot index must be non-negative");
        }
        this.slotIndex = slotIndex;
    }
    public final void setDragIn(boolean dragIn) { this.dragIn = dragIn; }
    public final void setDragOut(boolean dragOut) { this.dragOut = dragOut; }
    public final String getItemId() { return this.itemId; }
    public final void setItemId(String itemId) { this.itemId = itemId; this.itemBytes = null; this.itemData = null; }
    public final void setItemBytes(byte[] itemBytes) { this.itemBytes = itemBytes == null ? null : itemBytes.clone(); this.itemData = null; }
    public final ItemData getItemData() { return this.itemData; }
    public final void setItemData(ItemData itemData) { this.itemData = itemData; this.itemId = itemData == null ? null : itemData.itemId(); this.itemBytes = null; }
    public final void setTakeBackOnClose(boolean takeBackOnClose) { this.takeBackOnClose = takeBackOnClose; }
}

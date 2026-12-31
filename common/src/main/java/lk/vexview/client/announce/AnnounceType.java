package lk.vexview.client.announce;

public final class AnnounceType {
    private final String message;
    private Type type;
    private final long createdAt;
    private int remaining;
    private final int total;

    private AnnounceType(String message, Type type, int total) {
        this.message = message;
        this.type = type;
        this.createdAt = System.currentTimeMillis();
        this.remaining = total;
        this.total = total;
    }

    public AnnounceType(String message, String level, int total) {
        this(message, parse(level), total);
    }

    public String message() {
        return this.message;
    }

    public Type type() {
        return this.type;
    }

    public int remaining() {
        return this.remaining;
    }

    public int total() {
        return this.total;
    }

    public void tick() {
        if (this.remaining > 0) {
            this.remaining--;
        }
    }

    public boolean isExpired() {
        return this.remaining <= 0;
    }

    public enum Type { INFO, WARN, ERROR }

    private static Type parse(String level) {
        if (level == null) {
            return Type.INFO;
        }
        try {
            return Type.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Type.INFO;
        }
    }
}

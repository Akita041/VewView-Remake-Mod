package lk.vexview.core.protocol.v3.dto.inventory;

import java.text.Normalizer;

final class InventoryStrings {
    private InventoryStrings() {
    }

    static String validate(String value) {
        if (value == null) {
            throw new IllegalArgumentException("inventory string must not be null");
        }
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    throw new IllegalArgumentException("unpaired high surrogate");
                }
                i++;
                continue;
            }
            if (Character.isLowSurrogate(character)) {
                throw new IllegalArgumentException("unpaired low surrogate");
            }
        }
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }
}

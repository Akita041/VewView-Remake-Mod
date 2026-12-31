package lk.vexview.client.gui.renderer;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.client.chat.ChatOverlayLog;
import lk.vexview.client.gui.style.UiStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Draws recent chat lines on top of a full-screen VexGui so AuthMe feedback is never hidden.
 * In split layout the area is the right-hand login panel: width follows the form, and
 * fill-height mode stretches the panel down to just above the form title.
 */
public final class ChatOverlayRenderer {
    private ChatOverlayRenderer() {
    }

    public static void render(GuiGraphics graphics, int areaX, int areaY, int areaWidth, int areaHeight,
                              UiStyle.Chat chat) {
        UiStyle.Chat style = chat == null ? UiStyle.Chat.LEGACY : chat;
        if (!style.enabled || areaWidth <= 0 || areaHeight <= 0) {
            return;
        }
        List<ChatOverlayLog.Entry> entries = ChatOverlayLog.recent(style.maxMessages, style.maxAgeSeconds * 1000L);
        if (entries.isEmpty()) {
            return;
        }
        var font = Minecraft.getInstance().font;
        int availableWidth = Math.max(40, areaWidth - style.offsetX * 2);
        int boxMaxWidth = Math.max(40, Math.min(style.width, availableWidth));
        int textMaxWidth = Math.max(20, boxMaxWidth - style.padding * 2);
        boolean hasTitle = style.title != null && !style.title.isBlank();
        int titleBlockHeight = hasTitle ? 15 : 0;

        List<List<FormattedCharSequence>> messages = new ArrayList<>();
        for (ChatOverlayLog.Entry entry : entries) {
            messages.add(font.split(entry.content(), textMaxWidth));
        }

        int boxHeight;
        int top;
        int heightLineLimit;
        if (style.fillHeight) {
            int topMargin = Math.max(0, style.topMargin);
            int bottomGap = Math.max(0, style.offsetY);
            boxHeight = areaHeight - topMargin - bottomGap;
            if (boxHeight <= 0) {
                return;
            }
            top = areaY + topMargin;
            int textHeight = Math.max(0, boxHeight - style.padding * 2 - titleBlockHeight);
            heightLineLimit = Math.max(1, textHeight / Math.max(1, style.lineHeight));
        } else {
            boxHeight = 0;
            top = 0;
            heightLineLimit = style.maxLines;
        }
        int lineLimit = Math.max(1, Math.min(style.maxLines, heightLineLimit));

        // Keep whole messages from newest to oldest, so a taller panel shows more history
        // without cutting an older message in half at the top edge.
        List<List<FormattedCharSequence>> chosen = new ArrayList<>();
        int usedLines = 0;
        for (int i = messages.size() - 1; i >= 0 && chosen.size() < style.maxMessages; i--) {
            List<FormattedCharSequence> message = messages.get(i);
            if (message.isEmpty()) {
                continue;
            }
            if (usedLines + message.size() <= lineLimit) {
                chosen.add(message);
                usedLines += message.size();
            } else {
                if (chosen.isEmpty()) {
                    int take = Math.min(lineLimit, message.size());
                    chosen.add(new ArrayList<>(message.subList(message.size() - take, message.size())));
                }
                break;
            }
        }
        if (chosen.isEmpty()) {
            return;
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (int i = chosen.size() - 1; i >= 0; i--) {
            lines.addAll(chosen.get(i));
        }
        if (!style.fillHeight) {
            boxHeight = style.padding * 2 + titleBlockHeight + lines.size() * style.lineHeight;
        }

        int boxWidth = boxMaxWidth;
        String position = style.position == null ? "top-left" : style.position;
        int left;
        switch (position) {
            case "top-right", "bottom-right" -> left = areaX + areaWidth - style.offsetX - boxWidth;
            case "top-center", "bottom-center" -> left = areaX + (areaWidth - boxWidth) / 2;
            default -> left = areaX + style.offsetX;
        }
        if (!style.fillHeight) {
            top = position.startsWith("bottom")
                    ? areaY + areaHeight - style.offsetY - boxHeight
                    : areaY + style.offsetY;
        }
        left = Math.max(areaX, Math.min(left, areaX + Math.max(0, areaWidth - boxWidth)));
        top = Math.max(areaY, Math.min(top, areaY + Math.max(0, areaHeight - boxHeight)));
        UiShape.panel(graphics, left, top, boxWidth, boxHeight, style.radius, style.border, style.background,
                style.shadow, style.bevel, 1);
        int x = left + style.padding;
        int y = top + style.padding;
        if (hasTitle) {
            Component title = Component.literal(style.title);
            if (style.titleBold) {
                title = title.copy().withStyle(net.minecraft.ChatFormatting.BOLD);
            }
            graphics.drawString(font, title, x, y, style.titleColor, style.textShadow);
            graphics.fill(x, y + 11, left + boxWidth - style.padding, y + 12, style.border);
            y += titleBlockHeight;
        }
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, x, y, 0xFFFFFFFF, style.textShadow);
            y += style.lineHeight;
        }
    }
}

package lk.vexview.client.gui.renderer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/**
 * Minecraft 1.21.1 没有名为 "gradient" 的原生文本样式，但自 1.16 起支持每个字符使用任意 RGB 颜色。
 * 本类把 &lt;gradient:#RRGGBB:#RRGGBB[:#RRGGBB...]&gt;文本&lt;/gradient&gt;
 * 转换为原版 TextColor 文本组件，由 1.21.1 原版字体渲染器直接绘制。
 *
 * <p>支持多个颜色停靠点、多个独立的渐变片段，以及渐变片段内外的 § 传统格式码。
 * 渐变标签不能嵌套。</p>
 */
public final class GradientText {
    private static final String OPEN_TAG = "<gradient:";
    private static final String CLOSE_TAG = "</gradient>";

    private GradientText() {
    }

    /** 输入中是否含有渐变起始标签。标签格式不合法时不会抛出异常，按普通文本处理。 */
    public static boolean hasGradient(String input) {
        return input != null && indexOfIgnoreCase(input, OPEN_TAG, 0) >= 0;
    }

    public static int width(Font font, String input) {
        if (input == null || input.isEmpty()) {
            return 0;
        }
        return hasGradient(input) ? font.width(component(input)) : font.width(input);
    }

    public static void draw(GuiGraphics graphics, Font font, String input, int x, int y, int color) {
        draw(graphics, font, input, x, y, color, true);
    }

    public static void draw(GuiGraphics graphics, Font font, String input, int x, int y, int color, boolean shadow) {
        if (input == null || input.isEmpty()) {
            return;
        }
        if (hasGradient(input)) {
            // 显式 TextColor 会覆盖绘制参数里的颜色，因此阴影也交给原版按字符颜色计算。
            graphics.drawString(font, component(input), x, y, color, shadow);
        } else {
            graphics.drawString(font, input, x, y, color, shadow);
        }
    }

    /** 不含 § 格式码和渐变标签的纯文本，用于给带阴影的文本绘制偏移阴影。 */
    public static String plain(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return component(input).getString();
    }

    /**
     * 把渐变标签和 § 传统格式码转换为 1.21.1 原生文本组件。
     * 普通文本保留默认颜色（由 drawString 的 color 参数决定），渐变字符使用显式 RGB。
     */
    public static Component component(String input) {
        MutableComponent root = Component.empty();
        if (input == null || input.isEmpty()) {
            return root;
        }
        Style style = Style.EMPTY;
        StringBuilder plain = new StringBuilder();
        int i = 0;
        while (i < input.length()) {
            if (startsWithTag(input, i, OPEN_TAG)) {
                int headerEnd = input.indexOf('>', i + OPEN_TAG.length());
                int close = headerEnd < 0 ? -1 : indexOfIgnoreCase(input, CLOSE_TAG, headerEnd + 1);
                if (headerEnd >= 0 && close >= 0) {
                    List<Integer> colors = parseColors(input.substring(i + OPEN_TAG.length(), headerEnd));
                    if (!colors.isEmpty()) {
                        flush(root, plain, style);
                        appendGradient(root, input.substring(headerEnd + 1, close), colors, style);
                        i = close + CLOSE_TAG.length();
                        continue;
                    }
                }
            }

            char current = input.charAt(i);
            if (current == '§' && i + 1 < input.length()) {
                flush(root, plain, style);
                FormattingResult formatting = consumeFormatting(input, i, style);
                style = formatting.style();
                i = formatting.next();
                continue;
            }
            if (current == '§') {
                // 末尾孤立的 §：原版 String 渲染会忽略它。
                flush(root, plain, style);
                i++;
                continue;
            }
            plain.append(current);
            i++;
        }
        flush(root, plain, style);
        return root;
    }

    private static void appendGradient(MutableComponent root, String content, List<Integer> colors, Style base) {
        int visible = countVisible(content);
        int visibleIndex = 0;
        Style local = base;
        int i = 0;
        while (i < content.length()) {
            char current = content.charAt(i);
            if (current == '§' && i + 1 < content.length()) {
                FormattingResult formatting = consumeFormatting(content, i, local);
                local = formatting.style();
                i = formatting.next();
                continue;
            }
            if (current == '§') {
                i++;
                continue;
            }
            int codePoint = content.codePointAt(i);
            String glyph = new String(Character.toChars(codePoint));
            int rgb = interpolate(colors, visibleIndex, visible);
            root.append(Component.literal(glyph).withStyle(local.withColor(TextColor.fromRgb(rgb))));
            if (codePoint != '\n' && codePoint != '\r') {
                visibleIndex++;
            }
            i += Character.charCount(codePoint);
        }
    }

    private static int countVisible(String content) {
        int count = 0;
        int i = 0;
        while (i < content.length()) {
            char current = content.charAt(i);
            if (current == '§' && i + 1 < content.length()) {
                i = consumeFormatting(content, i, Style.EMPTY).next();
                continue;
            }
            if (current == '§') {
                i++;
                continue;
            }
            int cp = content.codePointAt(i);
            i += Character.charCount(cp);
            if (cp != '\n' && cp != '\r') {
                count++;
            }
        }
        return count;
    }

    private static FormattingResult consumeFormatting(String input, int start, Style style) {
        int hexEnd = hexSequenceEnd(input, start);
        if (hexEnd > start) {
            return new FormattingResult(hexEnd, style.withColor(TextColor.fromRgb(parseHexSequence(input, start))));
        }
        ChatFormatting format = ChatFormatting.getByCode(input.charAt(start + 1));
        Style next = format != null ? style.applyLegacyFormat(format) : style;
        return new FormattingResult(start + 2, next);
    }

    private static int interpolate(List<Integer> colors, int index, int visible) {
        if (colors.size() == 1 || visible <= 1) {
            return colors.get(0);
        }
        double fraction = (double) Math.min(index, visible - 1) / (double) (visible - 1);
        double scaled = fraction * (colors.size() - 1);
        int segment = Math.min(colors.size() - 2, (int) Math.floor(scaled));
        return blend(colors.get(segment), colors.get(segment + 1), scaled - segment);
    }

    private static int blend(int from, int to, double fraction) {
        int r1 = (from >> 16) & 0xFF, g1 = (from >> 8) & 0xFF, b1 = from & 0xFF;
        int r2 = (to >> 16) & 0xFF, g2 = (to >> 8) & 0xFF, b2 = to & 0xFF;
        int red = clamp((int) Math.round(r1 + (r2 - r1) * fraction));
        int green = clamp((int) Math.round(g1 + (g2 - g1) * fraction));
        int blue = clamp((int) Math.round(b1 + (b2 - b1) * fraction));
        return (red << 16) | (green << 8) | blue;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static List<Integer> parseColors(String spec) {
        List<Integer> colors = new ArrayList<>();
        for (String part : spec.split(":")) {
            String value = part.trim();
            if (value.startsWith("#")) {
                value = value.substring(1);
            } else if (value.startsWith("0x") || value.startsWith("0X")) {
                value = value.substring(2);
            }
            if (!value.matches("[0-9A-Fa-f]{6}")) {
                continue;
            }
            try {
                colors.add(Integer.parseInt(value, 16) & 0xFFFFFF);
            } catch (NumberFormatException ignored) {
            }
        }
        return colors;
    }

    /** §x§R§R§G§G§B§B 序列的结束位置（不包含）；不是合法序列返回 -1。 */
    private static int hexSequenceEnd(String input, int start) {
        if (start + 14 > input.length()
                || (input.charAt(start + 1) != 'x' && input.charAt(start + 1) != 'X')) {
            return -1;
        }
        int position = start + 2;
        for (int digitIndex = 0; digitIndex < 6; digitIndex++, position += 2) {
            if (input.charAt(position) != '§' || hexValue(input.charAt(position + 1)) < 0) {
                return -1;
            }
        }
        return position;
    }

    private static int parseHexSequence(String input, int start) {
        int rgb = 0;
        for (int digitIndex = 0; digitIndex < 6; digitIndex++) {
            rgb = (rgb << 4) | hexValue(input.charAt(start + 2 + digitIndex * 2 + 1));
        }
        return rgb;
    }

    private static int hexValue(char character) {
        if (character >= '0' && character <= '9') {
            return character - '0';
        }
        if (character >= 'a' && character <= 'f') {
            return character - 'a' + 10;
        }
        if (character >= 'A' && character <= 'F') {
            return character - 'A' + 10;
        }
        return -1;
    }

    private static boolean startsWithTag(String input, int index, String tag) {
        return index + tag.length() <= input.length() && input.regionMatches(true, index, tag, 0, tag.length());
    }

    private static int indexOfIgnoreCase(String input, String needle, int from) {
        int last = input.length() - needle.length();
        for (int i = Math.max(0, from); i <= last; i++) {
            if (input.regionMatches(true, i, needle, 0, needle.length())) {
                return i;
            }
        }
        return -1;
    }

    private static void flush(MutableComponent root, StringBuilder plain, Style style) {
        if (plain.length() > 0) {
            root.append(Component.literal(plain.toString()).withStyle(style));
            plain.setLength(0);
        }
    }

    private record FormattingResult(int next, Style style) {
    }
}

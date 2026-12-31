package lk.vexview.builders;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class MinecraftFontSizeCalculation {
    private MinecraftFontSizeCalculation() {
    }

    public static float getWidth(char character) {
        if (character == ' ') {
            return 4.0f;
        }
        if (character >= '⺀') {
            return 9.0f;
        }
        return 6.0f;
    }

    public static void calculatedSize(AtomicInteger maxWidth, AtomicInteger totalHeight, List<String> lines) {
        int lineCount = 0;
        int widestLine = 0;
        if (lines != null) {
            Iterator<String> iterator = lines.iterator();
            while (iterator.hasNext()) {
                String text = iterator.next();
                for (String line : InputFieldBuilder.split(text)) {
                    ++lineCount;
                    float lineWidth = 0.0f;
                    for (int index = 0; index < line.length(); ++index) {
                        char character = line.charAt(index);
                        if (character == '§' && index + 1 < line.length()) {
                            ++index;
                            continue;
                        }
                        lineWidth += MinecraftFontSizeCalculation.getWidth(character);
                    }
                    widestLine = Math.max(widestLine, (int)lineWidth);
                }
            }
        }
        maxWidth.set(Math.max(maxWidth.get(), widestLine));
        totalHeight.set(Math.max(totalHeight.get(), (int)((float)lineCount * 9.5f)));
    }
}

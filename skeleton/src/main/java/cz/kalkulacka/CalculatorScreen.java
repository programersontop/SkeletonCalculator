
package cz.kalkulacka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CalculatorScreen extends Screen {
    private String input = "";
    private String result = "";
    private final Screen parent;

    private static final int PANEL_WIDTH = 270;
    private static final int PANEL_HEIGHT = 340;

    public CalculatorScreen() {
        this(null);
    }

    public CalculatorScreen(Screen parent) {
        super(Text.literal("Calculator"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width - PANEL_WIDTH - 24;
        int y = 30;

        String[][] labels = {
            {"7", "8", "9", "÷"},
            {"4", "5", "6", "×"},
            {"1", "2", "3", "−"},
            {"(", "0", ")", "+"},
            {"C", "DEL", ".", "="}
        };

        String[][] values = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"(", "0", ")", "+"},
            {"C", "DEL", ".", "="}
        };

        int buttonWidth = 58;
        int buttonHeight = 32;
        int gap = 7;
        int startX = x + 12;
        int startY = y + 112;

        for (int row = 0; row < labels.length; row++) {
            for (int col = 0; col < labels[row].length; col++) {
                String label = labels[row][col];
                String value = values[row][col];

                int bx = startX + col * (buttonWidth + gap);
                int by = startY + row * (buttonHeight + gap);

                addDrawableChild(
                    ButtonWidget.builder(Text.literal(label), b -> press(value))
                        .dimensions(bx, by, buttonWidth, buttonHeight)
                        .build()
                );
            }
        }

        addDrawableChild(
            ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(x + 12, y + 308, 246, 22)
                .build()
        );
    }

    private void press(String key) {
        switch (key) {
            case "C" -> {
                input = "";
                result = "";
            }
            case "DEL" -> {
                if (!input.isEmpty()) {
                    input = input.substring(0, input.length() - 1);
                }
                result = "";
            }
            case "=" -> calculate();
            default -> {
                if (input.length() < 80) {
                    input += key;
                }
                result = "";
            }
        }
    }

    private void calculate() {
        try {
            result = Calculator.calculate(input);
        } catch (IllegalArgumentException ex) {
            result = "Invalid expression";
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = width - PANEL_WIDTH - 24;
        int y = 30;

        // Dark panel and turquoise border
        context.fill(x - 1, y - 1, x + PANEL_WIDTH + 1,
            y + PANEL_HEIGHT + 1, 0xFF35D6D0);
        context.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT,
            0xF5101724);

        // Header
        context.fill(x, y, x + PANEL_WIDTH, y + 42, 0xFF202E40);
        context.drawText(textRenderer, "CALCULATOR",
            x + 14, y + 15, 0xFF55E6DF, false);

        // Display
        context.fill(x + 12, y + 53, x + PANEL_WIDTH - 12,
            y + 101, 0xFF080E18);

        String shownInput = input.isEmpty() ? "0" : input;
        while (shownInput.length() > 1 &&
            textRenderer.getWidth(shownInput) > 225) {
            shownInput = shownInput.substring(1);
        }

        context.drawText(textRenderer, shownInput,
            x + 20, y + 65, 0xFFFFFFFF, false);

        context.drawText(textRenderer, result,
            x + 20, y + 83, 0xFF55E6DF, false);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

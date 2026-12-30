
package cz.kalkulacka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CalculatorScreen extends Screen {
    private String input = "";
    private String result = "";
    private final Screen parent;

    private static final int W = 210;
    private static final int H = 310;

    public CalculatorScreen() {
        this(null);
    }

    public CalculatorScreen(Screen parent) {
        super(Text.literal("Calculator"));
        this.parent = parent;
    }

    private int panelX() {
        return width - W - 12;
    }

    private int panelY() {
        return 12;
    }

    @Override
    protected void init() {
        int x = panelX() + 12;
        int y = panelY() + 132;

        String[][] keys = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "(", "+"}
        };

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                String key = keys[row][col];

                addDrawableChild(ButtonWidget.builder(
                    Text.literal(key),
                    b -> append(key)
                ).dimensions(x + col * 46, y + row * 26, 42, 22).build());
            }
        }

        addDrawableChild(ButtonWidget.builder(
            Text.literal(")"), b -> append(")")
        ).dimensions(x, y + 106, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("DEL"), b -> {
                if (!input.isEmpty()) {
                    input = input.substring(0, input.length() - 1);
                }
                result = "";
            }
        ).dimensions(x + 46, y + 106, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLEAR"), b -> {
                input = "";
                result = "";
            }
        ).dimensions(x + 92, y + 106, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("="), b -> calculate()
        ).dimensions(x + 138, y + 106, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLOSE"), b -> close()
        ).dimensions(x, y + 136, 180, 22).build());
    }

    private void append(String key) {
        if (input.length() < 80) {
            input += key;
        }
        result = "";
    }

    private void calculate() {
        try {
            result = Calculator.calculate(input);
        } catch (IllegalArgumentException ex) {
            result = "Invalid expression";
        }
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

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = panelX();
        int y = panelY();

        // Outer shadow
        context.fill(x + 5, y + 5, x + W + 5, y + H + 5, 0x80000000);

        // Main background
        context.fill(x, y, x + W, y + H, 0xF00D1420);

        // Accent border
        context.fill(x, y, x + W, y + 3, 0xFF42E6B4);
        context.fill(x, y, x + 3, y + H, 0xFF42E6B4);
        context.fill(x + W - 3, y, x + W, y + H, 0xFF244C48);
        context.fill(x, y + H - 3, x + W, y + H, 0xFF244C48);

        // Header
        context.fill(x + 4, y + 4, x + W - 4, y + 43, 0xFF142632);
        context.fill(x + 12, y + 13, x + 15, y + 34, 0xFF42E6B4);

        context.drawTextWithShadow(
            textRenderer, "CALCULATOR",
            x + 23, y + 13, 0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer, "MINECRAFT EDITION",
            x + 23, y + 27, 0xFF78A9A5
        );

        // Display
        context.fill(x + 10, y + 53, x + W - 10, y + 119, 0xFF071019);
        context.fill(x + 10, y + 53, x + W - 10, y + 55, 0xFF42E6B4);

        context.drawTextWithShadow(
            textRenderer, "EXPRESSION",
            x + 17, y + 62, 0xFF78A9A5
        );

        String visibleInput = input.isEmpty() ? "0" : input;
        while (visibleInput.length() > 1 &&
            textRenderer.getWidth(visibleInput) > 168) {
            visibleInput = visibleInput.substring(1);
        }

        context.drawTextWithShadow(
            textRenderer, visibleInput,
            x + 17, y + 77, 0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer, "RESULT",
            x + 17, y + 99, 0xFF78A9A5
        );

        String visibleResult = result.isEmpty() ? "0" : result;
        while (visibleResult.length() > 1 &&
            textRenderer.getWidth(visibleResult) > 168) {
            visibleResult = visibleResult.substring(1);
        }

        int resultX = x + W - 17 - textRenderer.getWidth(visibleResult);

        context.drawTextWithShadow(
            textRenderer, visibleResult,
            resultX, y + 99, 0xFF42E6B4
        );

        // Button section background
        context.fill(x + 8, y + 126, x + W - 8, y + 268, 0x401D3440);

        // Footer
        context.fill(x + 10, y + 276, x + W - 10, y + 277, 0xFF29434A);

        context.drawTextWithShadow(
            textRenderer, "JAVA EDITION",
            x + 12, y + 285, 0xFF78949B
        );

        String creator = "Created by Doslovamatty";
        context.drawTextWithShadow(
            textRenderer, creator,
            x + W - 12 - textRenderer.getWidth(creator),
            y + 296, 0xFF42E6B4
        );

        super.render(context, mouseX, mouseY, delta);
    }
}


package cz.kalkulacka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CalculatorScreen extends Screen {
    private String input = "";
    private String result = "";
    private final Screen parent;

    private static final int W = 184;
    private static final int H = 246;

    public CalculatorScreen() {
        this(null);
    }

    public CalculatorScreen(Screen parent) {
        super(Text.literal("Skeleton Calculator"));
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
        int x = panelX() + 10;
        int y = panelY() + 78;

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
                ).dimensions(x + col * 40, y + row * 25, 37, 22).build());
            }
        }

        addDrawableChild(ButtonWidget.builder(
            Text.literal(")"), b -> append(")")
        ).dimensions(x, y + 100, 37, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("DEL"), b -> {
                if (!input.isEmpty()) {
                    input = input.substring(0, input.length() - 1);
                }
                result = "";
            }
        ).dimensions(x + 40, y + 100, 37, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLEAR"), b -> {
                input = "";
                result = "";
            }
        ).dimensions(x + 80, y + 100, 37, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("="), b -> calculate()
        ).dimensions(x + 120, y + 100, 37, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLOSE"), b -> close()
        ).dimensions(x, y + 130, 157, 22).build());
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

        // Shadow
        context.fill(x + 4, y + 4, x + W + 4, y + H + 4, 0x90000000);

        // Main panel
        context.fill(x, y, x + W, y + H, 0xF00D1720);

        // Neon frame
        context.fill(x, y, x + W, y + 3, 0xFF35D6A0);
        context.fill(x, y, x + 3, y + H, 0xFF35D6A0);
        context.fill(x + W - 3, y, x + W, y + H, 0xFF244C48);
        context.fill(x, y + H - 3, x + W, y + H, 0xFF244C48);

        // Header
        context.fill(x + 4, y + 4, x + W - 4, y + 30, 0xFF142A30);

        context.drawTextWithShadow(
            textRenderer, "SKELETON CALC",
            x + 10, y + 12, 0xFF65F0BB
        );

        context.drawTextWithShadow(
            textRenderer, "MINECRAFT EDITION",
            x + 10, y + 37, 0xFF8AABB0
        );

        // Display
        context.fill(x + 9, y + 52, x + W - 9, y + 72, 0xFF071018);

        context.drawTextWithShadow(
            textRenderer, "INPUT",
            x + 13, y + 58, 0xFF65F0BB
        );

        String visible = input.isEmpty() ? "0" : input;
        while (visible.length() > 1 &&
            textRenderer.getWidth(visible) > 155) {
            visible = visible.substring(1);
        }

        context.drawTextWithShadow(
            textRenderer, visible,
            x + 12, y + 162, 0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer,
            "RESULT: " + (result.isEmpty() ? "---" : result),
            x + 10, y + 190, 0xFF65F0BB
        );

        context.drawTextWithShadow(
            textRenderer, "JAVA EDITION  |  1.21.11",
            x + 10, y + 222, 0xFF78949B
        );

        super.render(context, mouseX, mouseY, delta);
    }
}


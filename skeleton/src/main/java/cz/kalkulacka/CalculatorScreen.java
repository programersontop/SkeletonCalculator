
package cz.kalkulacka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CalculatorScreen extends Screen {
    private String input = "";
    private String result = "";
    private String lastCalculation = "";
    private final Screen parent;

    private static final int W = 136;
    private static final int H = 196;

    public CalculatorScreen() {
        this(null);
    }

    public CalculatorScreen(Screen parent) {
        super(Text.literal("Calculator"));
        this.parent = parent;
    }

    private int panelX() {
        return Math.max(6, width - W - 4);
    }

    private int panelY() {
        return 4;
    }

    @Override
    protected void init() {
        int x = panelX() + 9;
        int y = panelY() + 66;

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
                ).dimensions(
                    x + col * 30, y + row * 17, 27, 15
                ).build());
            }
        }

        addDrawableChild(ButtonWidget.builder(
            Text.literal(")"), b -> append(")")
        ).dimensions(x, y + 70, 27, 15).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("DEL"), b -> {
                deleteLast();
            }
        ).dimensions(x + 30, y + 70, 27, 15).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLEAR"), b -> {
                input = "";
                result = "";
            }
        ).dimensions(x + 60, y + 70, 30, 15).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("="), b -> calculate()
        ).dimensions(x + 90, y + 70, 27, 15).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLOSE"), b -> close()
        ).dimensions(x, y + 88, 117, 15).build());
    }

    private void append(String key) {
        if (input.length() < 80) {
            input += key;
        }
        result = "";
    }

    private void deleteLast() {
        if (!input.isEmpty()) {
            input = input.substring(0, input.length() - 1);
        }
        result = "";
    }

    private void calculate() {
        try {
            result = Calculator.calculate(input);
            lastCalculation = input + " = " + result;
        } catch (IllegalArgumentException ex) {
            result = "Error";
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (keyCode >= GLFW.GLFW_KEY_0 && keyCode <= GLFW.GLFW_KEY_9) {
            append(String.valueOf((char) keyCode));
            return true;
        }
        if (keyCode >= GLFW.GLFW_KEY_KP_0 && keyCode <= GLFW.GLFW_KEY_KP_9) {
            append(String.valueOf((char) ('0' + keyCode - GLFW.GLFW_KEY_KP_0)));
            return true;
        }

        switch (keyCode) {
            case GLFW.GLFW_KEY_KP_ADD -> append("+");
            case GLFW.GLFW_KEY_KP_SUBTRACT -> append("-");
            case GLFW.GLFW_KEY_KP_MULTIPLY -> append("*");
            case GLFW.GLFW_KEY_KP_DIVIDE -> append("/");
            case GLFW.GLFW_KEY_KP_DECIMAL, GLFW.GLFW_KEY_PERIOD -> append(".");
            case GLFW.GLFW_KEY_EQUAL -> append("+");
            case GLFW.GLFW_KEY_MINUS -> append("-");
            case GLFW.GLFW_KEY_SLASH -> append("/");
            case GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_DELETE -> deleteLast();
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> calculate();
            case GLFW.GLFW_KEY_ESCAPE -> close();
            case GLFW.GLFW_KEY_LEFT_BRACKET -> append("(");
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> append(")");
            default -> {
                return super.keyPressed(input);
            }
        }
        return true;
    }

    private String formattedExpression() {
        return input
            .replace("+", " + ")
            .replace("-", " - ")
            .replace("*", " × ")
            .replace("/", " ÷ ");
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


    private void drawNeonButton(DrawContext context, String label,
                                int x, int y, int buttonWidth, int buttonHeight,
                                int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX < x + buttonWidth
            && mouseY >= y && mouseY < y + buttonHeight;

        boolean operator = label.equals("/") || label.equals("*")
            || label.equals("-") || label.equals("+") || label.equals("=")
            || label.equals("DEL") || label.equals("CLEAR");
        int background = hovered ? 0xFF355D83
            : operator ? 0xFF253D68 : 0xFF182B48;
        int border = hovered ? 0xFFFFD88A
            : operator ? 0xFF8CB8E5 : 0xFF8EDBFF;
        int text = hovered ? 0xFFFFFFFF
            : operator ? 0xFFFFDC9A : 0xFFE4F5FF;

        context.fill(x + 1, y + 2, x + buttonWidth, y + buttonHeight, 0xFF0A1328);
        context.fill(x, y, x + buttonWidth, y + buttonHeight - 1, background);
        context.fill(x + 1, y + 1, x + buttonWidth - 1, y + 2, 0xFFB5D9FF);
        context.fill(x, y, x + buttonWidth, y + 1, border);
        context.fill(x, y + buttonHeight - 1, x + buttonWidth, y + buttonHeight, border);
        context.fill(x, y, x + 1, y + buttonHeight, border);
        context.fill(x + buttonWidth - 1, y, x + buttonWidth, y + buttonHeight, border);

        context.drawTextWithShadow(
            textRenderer, label,
            x + (buttonWidth - textRenderer.getWidth(label)) / 2,
            y + (buttonHeight - 8) / 2,
            text
        );
    }

    private void drawNeonButtons(DrawContext context, int mouseX, int mouseY) {
        int x = panelX() + 9;
        int y = panelY() + 66;
        String[][] keys = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "(", "+"}
        };

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                drawNeonButton(context, keys[row][col],
                    x + col * 30, y + row * 17, 27, 15, mouseX, mouseY);
            }
        }

        drawNeonButton(context, ")", x, y + 70, 27, 15, mouseX, mouseY);
        drawNeonButton(context, "DEL", x + 30, y + 70, 27, 15, mouseX, mouseY);
        drawNeonButton(context, "CLEAR", x + 60, y + 70, 30, 15, mouseX, mouseY);
        drawNeonButton(context, "=", x + 90, y + 70, 27, 15, mouseX, mouseY);
        drawNeonButton(context, "CLOSE", x, y + 88, 117, 15, mouseX, mouseY);
    }

    private void snow(DrawContext c, int x, int y, int size) {
        c.fill(x + 1, y - size + 1, x + 2, y + size + 2, 0xFF345D9A);
        c.fill(x - size + 1, y + 1, x + size + 2, y + 2, 0xFF345D9A);
        c.fill(x, y - size, x + 1, y + size + 1, 0xFFE5F7FF);
        c.fill(x - size, y, x + size + 1, y + 1, 0xFFE5F7FF);
        if (size > 2) {
            c.fill(x - 2, y - 2, x - 1, y - 1, 0xFF8BD7FF);
            c.fill(x + 2, y - 2, x + 3, y - 1, 0xFF8BD7FF);
            c.fill(x - 2, y + 2, x - 1, y + 3, 0xFF8BD7FF);
            c.fill(x + 2, y + 2, x + 3, y + 3, 0xFF8BD7FF);
        }
    }

    private void animateSnow(DrawContext c, int x, int y) {
        long time = System.currentTimeMillis();
        for (int i = 0; i < 9; i++) {
            int px = x + 5 + (i * 47 + (int)(Math.sin(time / 650.0 + i) * 3)) % (W - 12);
            int py = y + 5 + (int)((time / (35 + i * 7) + i * 23) % 46);
            int size = 1 + i % 3;
            if (py < y + 27 && px < x + 116) continue;
            if (py >= y + 31 && px > x + 8 && px < x + W - 8) continue;
            snow(c, px, py, size);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = panelX();
        int y = panelY();

        // Shadow
        context.fill(x + 3, y + 3, x + W + 3, y + H + 3, 0x90000000);

        // Main panel
        context.fill(x, y, x + W, y + H, 0xEE101B35);

        // Neon frame
        context.fill(x, y, x + W, y + 3, 0xFF8EDBFF);
        context.fill(x, y, x + 3, y + H, 0xFF8EDBFF);
        context.fill(x + W - 3, y, x + W, y + H, 0xFF597ED0);
        context.fill(x, y + H - 3, x + W, y + H, 0xFF597ED0);

        // Snow-like festive trim
        for (int i = 8; i < W - 8; i += 12) {
            context.fill(x + i, y + 3, x + i + 3, y + 4, 0xFFD8F4FF);
        }

        // Header
        context.fill(x + 4, y + 3, x + W - 4, y + 28, 0xFF1D3155);
        context.fill(x + 9, y + 10, x + 12, y + 23, 0xFF8EDBFF);

        context.drawTextWithShadow(
            textRenderer, "CALC",
            x + 18, y + 10, 0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer, "FROST",
            x + 18, y + 18, 0xFF8BBDE8
        );

        snow(context, x + W - 11, y + 14, 4);
        context.drawTextWithShadow(
            textRenderer, "READY",
            x + W - 34, y + 11, 0xFFFFD88A
        );

        // Display
        context.fill(x + 8, y + 31, x + W - 8, y + 59, 0xFF0A142A);
        context.fill(x + 8, y + 31, x + W - 8, y + 33, 0xFF8EDBFF);

        context.drawTextWithShadow(
            textRenderer, "EXPRESSION",
            x + 13, y + 36, 0xFF8BBDE8
        );

        String display = input.isEmpty() ? "0" : formattedExpression();

        if (!result.isEmpty()) {
            display += " = " + result;
        }

        while (display.length() > 1 &&
            textRenderer.getWidth(display) > W - 26) {
            display = display.substring(1);
        }

        context.drawTextWithShadow(
            textRenderer, display,
            x + 13, y + 46, result.equals("Error") ? 0xFFFF7777 : 0xFFB8E9FF
        );

        String history = lastCalculation.isEmpty()
            ? "TYPE OR TAP A KEY"
            : "LAST: " + lastCalculation;
        while (history.length() > 1 && textRenderer.getWidth(history) > W - 24) {
            history = history.substring(1);
        }
        context.drawText(
            textRenderer, history, x + 13, y + 55, 0xFF89A9CB, false
        );

        // Keypad background
        context.fill(x + 6, y + 63, x + W - 6, y + 170, 0x40364E83);

        // Footer
        context.fill(x + 8, y + 174, x + W - 8, y + 175, 0xFF587DB2);

        context.drawTextWithShadow(
            textRenderer, "ENTER = RESULT",
            x + 9, y + 180, 0xFF89A9CB
        );

        String creator = "Created by Doslovamatty";

        context.drawTextWithShadow(
            textRenderer, creator,
            x + W - 9 - textRenderer.getWidth(creator),
            y + 187, 0xFFB8E9FF
        );

        super.render(context, mouseX, mouseY, delta);
        drawNeonButtons(context, mouseX, mouseY);
        animateSnow(context, x, y);
    }
}

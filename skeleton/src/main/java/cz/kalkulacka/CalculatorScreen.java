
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

    private static final int W = 170;
    private static final int H = 254;

    public CalculatorScreen() {
        this(null);
    }

    public CalculatorScreen(Screen parent) {
        super(Text.literal("Calculator"));
        this.parent = parent;
    }

    private int panelX() {
        return Math.max(6, width - W - 8);
    }

    private int panelY() {
        return 8;
    }

    @Override
    protected void init() {
        int x = panelX() + 9;
        int y = panelY() + 96;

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
                    x + col * 36, y + row * 21, 32, 18
                ).build());
            }
        }

        addDrawableChild(ButtonWidget.builder(
            Text.literal(")"), b -> append(")")
        ).dimensions(x, y + 181, 32, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("DEL"), b -> {
                deleteLast();
            }
        ).dimensions(x + 36, y + 181, 32, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLEAR"), b -> {
                input = "";
                result = "";
            }
        ).dimensions(x + 72, y + 181, 48, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("="), b -> calculate()
        ).dimensions(x + 126, y + 181, 35, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("CLOSE"), b -> close()
        ).dimensions(x, y + 207, 152, 18).build());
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
        int background = hovered ? 0xFF1D4B4B
            : operator ? 0xFF17343D : 0xFF10232D;
        int border = hovered ? 0xFF7CFFE0
            : operator ? 0xFF42AFA0 : 0xFF35E6B5;
        int text = hovered ? 0xFFFFFFFF
            : operator ? 0xFF75E8D0 : 0xFFBDFCEF;

        context.fill(x, y, x + buttonWidth, y + buttonHeight, background);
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
        int y = panelY() + 96;
        String[][] keys = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "(", "+"}
        };

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                drawNeonButton(context, keys[row][col],
                    x + col * 36, y + row * 21, 32, 18, mouseX, mouseY);
            }
        }

        drawNeonButton(context, ")", x, y + 181, 32, 18, mouseX, mouseY);
        drawNeonButton(context, "DEL", x + 36, y + 181, 32, 18, mouseX, mouseY);
        drawNeonButton(context, "CLEAR", x + 72, y + 181, 48, 18, mouseX, mouseY);
        drawNeonButton(context, "=", x + 126, y + 181, 35, 18, mouseX, mouseY);
        drawNeonButton(context, "CLOSE", x, y + 207, 152, 18, mouseX, mouseY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = panelX();
        int y = panelY();

        // Shadow
        context.fill(x + 5, y + 5, x + W + 5, y + H + 5, 0x90000000);

        // Main panel
        context.fill(x, y, x + W, y + H, 0xF00B121B);

        // Neon frame
        context.fill(x, y, x + W, y + 3, 0xFF35E6B5);
        context.fill(x, y, x + 3, y + H, 0xFF35E6B5);
        context.fill(x + W - 3, y, x + W, y + H, 0xFF247C70);
        context.fill(x, y + H - 3, x + W, y + H, 0xFF247C70);

        // Header
        context.fill(x + 4, y + 4, x + W - 4, y + 37, 0xFF142632);
        context.fill(x + 9, y + 10, x + 12, y + 29, 0xFF35E6B5);

        context.drawTextWithShadow(
            textRenderer, "CALCULATOR",
            x + 18, y + 10, 0xFFFFFFFF
        );

        context.drawTextWithShadow(
            textRenderer, "MINECRAFT EDITION",
            x + 18, y + 24, 0xFF72B8AA
        );

        context.fill(x + W - 43, y + 12, x + W - 37, y + 18, 0xFF35E6B5);
        context.drawTextWithShadow(
            textRenderer, "READY",
            x + W - 34, y + 11, 0xFF8FEBD7
        );

        // Display
        context.fill(x + 8, y + 44, x + W - 8, y + 86, 0xFF050D14);
        context.fill(x + 8, y + 44, x + W - 8, y + 46, 0xFF35E6B5);

        context.drawTextWithShadow(
            textRenderer, "EXPRESSION  =  RESULT",
            x + 13, y + 52, 0xFF72B8AA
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
            x + 13, y + 68, result.equals("Error") ? 0xFFFF7777 : 0xFF42E6B5
        );

        String history = lastCalculation.isEmpty()
            ? "TYPE OR TAP A KEY"
            : "LAST: " + lastCalculation;
        while (history.length() > 1 && textRenderer.getWidth(history) > W - 24) {
            history = history.substring(1);
        }
        context.drawText(
            textRenderer, history, x + 13, y + 78, 0xFF78949B, false
        );

        // Keypad background
        context.fill(x + 6, y + 91, x + W - 6, y + 229, 0x401B3540);

        // Footer
        context.fill(x + 8, y + 234, x + W - 8, y + 235, 0xFF29434A);

        context.drawTextWithShadow(
            textRenderer, "JAVA • ENTER = CALCULATE",
            x + 9, y + 239, 0xFF78949B
        );

        String creator = "Created by Doslovamatty";

        context.drawTextWithShadow(
            textRenderer, creator,
            x + W - 9 - textRenderer.getWidth(creator),
            y + 247, 0xFF42E6B5
        );

        super.render(context, mouseX, mouseY, delta);
        drawNeonButtons(context, mouseX, mouseY);
    }
}

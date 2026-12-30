package cz.kalkulacka;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
public class CalculatorMod implements ClientModInitializer {
 public void onInitializeClient() {
  KeyBinding key=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.kalkulacka.open",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_PERIOD,KeyBinding.Category.create(Identifier.of("kalkulacka","calculator"))));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   while(key.wasPressed()) {
    if(client.currentScreen instanceof CalculatorScreen) client.setScreen(null);
    else if(client.currentScreen==null && client.player!=null) client.setScreen(new CalculatorScreen());
   }
  });
 }
}

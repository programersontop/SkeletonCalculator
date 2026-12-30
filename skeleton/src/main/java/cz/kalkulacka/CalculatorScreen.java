package cz.kalkulacka;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CalculatorScreen extends Screen {
 private String input="", result="";
 private final Screen parent;
 public CalculatorScreen(){this(null);}
 public CalculatorScreen(Screen parent){super(Text.literal("Skeleton prices rn 14.1"));this.parent=parent;}
 @Override protected void init(){
  int x=width/2-80,y=height/2-30;
  String[][] keys={{"7","8","9","/"},{"4","5","6","*"},{"1","2","3","-"},{"0",".","(","+"}};
  for(int row=0;row<keys.length;row++)for(int col=0;col<4;col++){
   String key=keys[row][col];
   addDrawableChild(ButtonWidget.builder(Text.literal(key),b->append(key)).dimensions(x+col*41,y+row*24,38,20).build());
  }
  addDrawableChild(ButtonWidget.builder(Text.literal(")"),b->append(")")).dimensions(x,y+96,38,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("DEL"),b->{if(!input.isEmpty())input=input.substring(0,input.length()-1);result="";}).dimensions(x+41,y+96,38,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("C"),b->{input="";result="";}).dimensions(x+82,y+96,38,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("="),b->equalsResult()).dimensions(x+123,y+96,38,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Close"),b->close()).dimensions(x,y+124,161,20).build());
 }
 private void append(String key){if(input.length()<80)input+=key;result="";}
 private void equalsResult(){try{result=Calculator.calculate(input);}catch(IllegalArgumentException ex){result="Invalid expression";}}
 @Override public void close(){if(client!=null)client.setScreen(parent);}
 @Override public boolean shouldPause(){return false;}
 @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){
  int x=width/2-88,y=height/2-76;
  context.fill(x,y,x+176,y+230,0xE0101824);
  super.render(context,mouseX,mouseY,delta);
  context.drawCenteredTextWithShadow(textRenderer,title,width/2,y+8,0xFF55FFFF);
  String visible=input;while(visible.length()>1 && textRenderer.getWidth(visible)>155)visible=visible.substring(1);
  context.drawTextWithShadow(textRenderer,visible,x+8,y+26,0xFFFFFFFF);
  context.drawTextWithShadow(textRenderer,result,x+8,y+40,0xFF55FFFF);
 }
}

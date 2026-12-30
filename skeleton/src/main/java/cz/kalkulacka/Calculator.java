package cz.kalkulacka;
import java.math.BigDecimal;
import java.math.MathContext;
final class Calculator {
 private final String s; private int i;
 private Calculator(String s){this.s=s;}
 static String calculate(String s){
  if(s.length()>80) throw new IllegalArgumentException();
  Calculator p=new Calculator(s); BigDecimal v=p.expression(); p.ws();
  if(p.i!=s.length()) throw new IllegalArgumentException();
  return v.stripTrailingZeros().toPlainString();
 }
 private void ws(){while(i<s.length() && s.charAt(i)==' ')i++;}
 private boolean eat(char c){ws();if(i<s.length() && s.charAt(i)==c){i++;return true;}return false;}
 private BigDecimal expression(){BigDecimal v=term();while(true){if(eat('+'))v=v.add(term());else if(eat('-'))v=v.subtract(term());else return v;}}
 private BigDecimal term(){BigDecimal v=unary();while(true){if(eat('*'))v=v.multiply(unary());else if(eat('/')){BigDecimal d=unary();if(d.signum()==0)throw new IllegalArgumentException();v=v.divide(d,MathContext.DECIMAL128);}else return v;}}
 private BigDecimal unary(){if(eat('+'))return unary();if(eat('-'))return unary().negate();if(eat('(')){BigDecimal v=expression();if(!eat(')'))throw new IllegalArgumentException();return v;}ws();int start=i;while(i<s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i)=='.'))i++;if(start==i)throw new IllegalArgumentException();return new BigDecimal(s.substring(start,i));}
}

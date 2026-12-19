package parade;
import net.runelite.api.*;
import java.lang.reflect.Proxy;
import org.junit.Test;
import static org.junit.Assert.*;
public class FigureTest {
 @Test public void refreshAndRelease(){
  Model model=(Model)Proxy.newProxyInstance(Model.class.getClassLoader(),new Class[]{Model.class},(o,m,a)->null);
  int[] calls={0};
  NPC pet=(NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,a)->{
   if(m.getName().equals("getId"))return net.runelite.api.gameval.NpcID.POH_COREPET;
   if(m.getName().equals("getModel"))return calls[0]++==0?model:null;
   return null;
  });
  ParadePlugin.Figure f=new ParadePlugin.Figure(null);
  assertNull(f.getModel());
  f.source=pet;
  assertSame(model,f.getModel());assertTrue(f.ready);
  assertNull(f.getModel());assertFalse(f.ready);
  assertEquals(2,calls[0]);
 }
}

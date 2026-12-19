package parade;
import net.runelite.api.*;
import java.lang.reflect.Proxy;
import static org.junit.Assert.*;
import org.junit.Test;
public class RosterTest {
 NPC pet(int id){return pet(id,"pet"+id);} NPC pet(int id,String name){
  return (NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,a)->{
   switch(m.getName()){
    case "getId":return id;
    case "getName":return name;
    case "getRunAnimation":case "getWalkAnimation":case "getIdlePoseAnimation":return -1;
    default:return null;
   }
  });
 }
 @Test public void partialViews(){
  Roster r=new Roster();
  int[] ids=java.util.stream.IntStream.range(0,40000).filter(Pets::matches).limit(19).toArray();
  r.begin();
  for(int i=0;i<17;i++)r.add(null,pet(ids[i]));
  assertEquals(17,r.nearby);
  r.begin();r.add(null,pet(ids[17]));r.add(null,pet(ids[18]));
  assertEquals(2,r.nearby);assertEquals(19,r.seen.size());
  r.begin();assertEquals(0,r.nearby);assertEquals(19,r.seen.size());
  r.add(null,pet(ids[1]));assertEquals(19,r.seen.size());
  r.clear();assertTrue(r.seen.isEmpty());
 }
 @Test public void unloadedModel(){
  Roster.Entry e=new Roster.Entry(pet(388));
  e.base=(Model)Proxy.newProxyInstance(Model.class.getClassLoader(),new Class[]{Model.class},(o,m,a)->null);
  ParadePlugin.Figure f=new ParadePlugin.Figure(null);
  f.follow(e,e,new java.awt.Point(100,100),0);
  assertSame(e.base,f.getModel());
  f.follow(e,e,new java.awt.Point(100,120),512);
  assertEquals(64,f.getOrientation());
 }
 @Test public void addedTypes(){
  assertTrue(Pets.matches(net.runelite.api.gameval.NpcID.POH_GROWNCAT_BLACK));
  assertTrue(Pets.matches(net.runelite.api.gameval.NpcID.POH_ROCK));
  assertTrue(Pets.matches(net.runelite.api.gameval.NpcID.POH_FISHBOWL_BLUEFISH));
  assertFalse(Pets.matches(net.runelite.api.gameval.NpcID.POH_GUARDDOG));
 }
 @Test public void onlyHideActiveReplacement(){
  NPC n=pet(388);
  Client client=(Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class[]{Client.class},(o,m,a)->m.getName().equals("isRuneLiteObjectRegistered"));
  ParadePlugin plugin=new ParadePlugin();
  plugin.options=new Options(){};
  ParadePlugin.Figure fig=new ParadePlugin.Figure(client);
  fig.entry=new Roster.Entry(n);
  fig.entry.live=n; fig.source=n;
  plugin.figures.add(fig);
  assertTrue(plugin.filter.addEntity(n,false));
  fig.ready=true;
  assertFalse(plugin.filter.addEntity(n,false));
  assertFalse(plugin.filter.addEntity(n,true));
  assertTrue(plugin.filter.addEntity(pet(15711),true));
  assertTrue(plugin.filter.addEntity(pet(388),true));
  plugin.options=new Options(){public boolean hideSpeech(){return false;}};
  assertTrue(plugin.filter.addEntity(n,true));
  assertFalse(plugin.filter.addEntity(n,false));
  plugin.options=new Options(){public boolean hideOriginals(){return false;}};
  assertTrue(plugin.filter.addEntity(n,true));
  assertTrue(plugin.filter.addEntity(n,false));
  plugin.options=new Options(){};
  assertTrue(plugin.filter.addEntity(pet(388),false));
  fig.entry.live=null;assertTrue(plugin.filter.addEntity(n,true));
  assertTrue(plugin.filter.addEntity(n,false));
 }
 @Test public void eggAliasAndButler(){
  Roster r=new Roster();
  for(String name:new String[]{"Rumpty Bumpty","Another alias",null}){
   r.begin();
   r.add(null,pet(14517,name));
   r.add(null,pet(15711,"Demon butler"));
   assertEquals(1,r.nearby);
   assertEquals(1,r.seen.size());
   assertEquals("Egg",r.seen.values().iterator().next().name);
  }
  assertTrue(Pets.servant(15711));
  assertFalse(Pets.matches(15711));
 }
 Model sized(int width){
  return (Model)Proxy.newProxyInstance(Model.class.getClassLoader(),new Class[]{Model.class},(o,m,a)->{
   if(m.getName().equals("getVerticesCount"))return 2;
   return new float[]{0,width};
  });
 }
 @Test public void giantFallbackSuppressed(){
  Roster.Entry e=new Roster.Entry(pet(net.runelite.api.gameval.NpcID.POH_QUETZAL_PET));
  e.base=sized(480);Model normal=sized(80);
  assertNull(e.select(null));assertSame(normal,e.select(normal));
  assertNull(e.select(null));assertSame(normal,e.select(normal));
 }
 @Test public void normalFallbackAvailable(){
  Roster.Entry e=new Roster.Entry(pet(net.runelite.api.gameval.NpcID.POH_QUETZAL_PET));
  e.base=sized(85);e.select(sized(80));assertSame(e.base,e.select(null));
 }
 @Test public void stalePetCannotSupplyModel(){
  Roster.Entry e=new Roster.Entry(pet(388));
  e.live=(NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,a)->m.getName().equals("getId")?Integer.valueOf(14517):sized(600));
  ParadePlugin.Figure f=new ParadePlugin.Figure(null);
  f.follow(e,e,new java.awt.Point(0,0),0);
  assertNull(f.getModel());assertFalse(f.ready);
 }
 @Test public void walkingStopsAndResumes(){
  Roster.Entry e=new Roster.Entry(pet(388));
  e.walk=7;e.idle=3;e.rig=sized(80);e.referenceSpan=80;
  Client client=(Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class[]{Client.class},(o,m,a)->null);
  ParadePlugin.Figure f=new ParadePlugin.Figure(client);
  java.awt.Point start=new java.awt.Point(0,0),end=new java.awt.Point(20,0);
  f.follow(e,e,start,0);assertEquals(3,f.cycle);
  f.follow(e,e,end,0);assertEquals(7,f.cycle);
  f.follow(e,e,end,0);assertEquals(7,f.cycle);
  f.follow(e,e,end,0);f.follow(e,e,end,0);assertEquals(3,f.cycle);
  f.follow(e,e,start,0);assertEquals(7,f.cycle);
  f.animate=false;f.follow(e,e,end,0);assertEquals(-1,f.cycle);
 }
 @Test public void animationSizeGuard(){
  Roster.Entry e=new Roster.Entry(pet(net.runelite.api.gameval.NpcID.POH_QUETZAL_PET));
  e.referenceSpan=80;e.rig=sized(80);
  Model normal=sized(90);
  assertSame(normal,e.checkedFrame(normal));
  assertNull(e.checkedFrame(sized(480)));assertTrue(e.incompatible);
 }
 @Test public void missingWalkUsesIdle(){
  Roster.Entry e=new Roster.Entry(pet(388));
  e.walk=-1;e.idle=23;
  assertEquals(23,ParadePlugin.Figure.choose(e,true));
 }
 @Test public void controllerDrawsWalkingFrame(){
  Roster.Entry e=new Roster.Entry(pet(388));
  e.walk=7;e.idle=-1;e.rig=sized(80);e.referenceSpan=80;
  Model frame=sized(82);
  Animation a=(Animation)Proxy.newProxyInstance(Animation.class.getClassLoader(),new Class[]{Animation.class},(o,m,args)->{
   if(m.getReturnType()==boolean.class)return false;
   if(m.getReturnType()==int[].class)return new int[]{4,4};
   return 2;
  });
  Client c=(Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class[]{Client.class},(o,m,args)->{
   if(m.getName().equals("loadAnimation"))return a;
   if(m.getName().equals("applyTransformations"))return frame;
   if(m.getReturnType()==boolean.class)return false;
   if(!m.getReturnType().isPrimitive())return null;return 0;
  });
  ParadePlugin.Figure f=new ParadePlugin.Figure(c);
  f.follow(e,e,new java.awt.Point(0,0),0);
  f.follow(e,e,new java.awt.Point(10,0),0);
  f.tick(1);
  assertSame(frame,f.getModel());
 }
 @Test public void hydraLearnsMotionOnlyWhileMoving(){
  for(int id:new int[]{8517,8518,8519,8520}){
   int[] x={100};
   NPC n=(NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,args)->{
    switch(m.getName()){
     case "getId":return id;
     case "getName":return "Hydra";
     case "getWalkAnimation":case "getIdlePoseAnimation":return 12;
     case "getPoseAnimation":return 23;
     case "getLocalLocation":return new net.runelite.api.coords.LocalPoint(x[0],100,0);
     default:return -1;
    }
   });
   Roster.Entry entry=new Roster.Entry(n);
   for(int k=0;k<4;k++)entry.sample(n);
   assertEquals(12,ParadePlugin.Figure.choose(entry,true));
   x[0]+=8;entry.sample(n);x[0]+=8;entry.sample(n);
   assertEquals(23,ParadePlugin.Figure.choose(entry,true));
   assertEquals(12,ParadePlugin.Figure.choose(entry,false));
   entry.walk=33;assertEquals(33,ParadePlugin.Figure.choose(entry,true));
  }
 }
 @Test public void retryUnavailableAnimation(){
  int[] calls={0};
  Client c=(Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class[]{Client.class},(o,m,args)->{
   if(m.getName().equals("loadAnimation"))calls[0]++;
   return null;
  });
  ParadePlugin.Figure f=new ParadePlugin.Figure(c);
  for(int i=0;i<12;i++)f.switchCycle(55);
  assertEquals(2,calls[0]);
 }
 @Test public void useRunBeforeGliding(){
  Roster.Entry entry=new Roster.Entry(pet(8517));
  entry.idle=12;entry.run=31;
  assertEquals(31,ParadePlugin.Figure.choose(entry,true));
  assertEquals(12,ParadePlugin.Figure.choose(entry,false));
 }
}


package parade;
import java.lang.reflect.Proxy;
import net.runelite.api.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class LeaderTest {
 final ParadePlugin p=new ParadePlugin();
 final RosterTest helper=new RosterTest();
 Model model=helper.sized(40);
 NPC follower=(NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,a)->{
  switch(m.getName()){
   case "getId":return 8492;
   case "getName":return "Hydra";
   case "getModel":return model;
   default:return null;
  }
 });
 public LeaderTest(){
  p.client=(Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class[]{Client.class},(o,m,a)->{
   if(m.getName().equals("getFollower"))return follower;
   return m.getName().equals("isRuneLiteObjectRegistered");
  });
  p.options=new Options(){};
  for(int i=0;i<19;i++)p.pets.add(new Roster.Entry(helper.pet(388)));
  p.updateLeader();
 }
 @Test public void pickupKeepsSlots(){
  for(int i=0;i<16;i++)p.updateLeader();
  assertEquals(128,p.leadOffset);
  p.path.move(0,0);p.path.move(128,0);
  follower=null;p.updateLeader();assertEquals(120,p.leadOffset);
  for(int i=0;i<16;i++)p.updateLeader();
  assertEquals(0,p.leadOffset);assertEquals(19,p.paradeSize());
  for(int i=0;i<19;i++)assertSame(p.pets.get(i),p.at(i));
 }
 @Test public void alwaysVisible(){
  ParadePlugin.Figure f=new ParadePlugin.Figure(p.client);
  f.source=follower;f.entry=new Roster.Entry(follower);f.entry.live=follower;f.ready=true;p.figures.add(f);
  assertTrue(p.filter.addEntity(follower,false));
  assertTrue(p.filter.addEntity(follower,true));
 }
 @Test public void followerHasRoomFromFirstSteps(){
  for(int i=0;i<=20;i++){
   p.path.move(i*128,0);
   java.util.List<java.awt.Point> line=p.path.positions(Options.Shape.CONGA,19,1,128);
   assertEquals(Math.max(0,i-1),line.size());
   if(i>=2)assertEquals((i-2)*128,line.get(0).x);
  }
 }
 @Test public void runningFollower(){
  p.path.move(0,0);
  p.path.move(256,0);
  follower=(NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class[]{NPC.class},(o,m,a)->
   m.getName().equals("getLocalLocation")?new net.runelite.api.coords.LocalPoint(0,0,-1):null);
  for(int i=0;i<20;i++)p.updateLeader();
  assertEquals(256,p.leadOffset);
  assertTrue(p.path.positions(Options.Shape.CONGA,19,1,p.leadOffset).isEmpty());
 }
 @Test public void diagonalToggle(){
  for(int i=0;i<=450;i++){
   p.path.move(i*4,i*4);
   assertEquals(Math.min(19,(int)(Math.sqrt(2)*i*4/128)),p.path.positions(Options.Shape.CONGA,19,1,128,19).size());
  }
 }
 @Test public void stableTail(){
  for(int i=0;i<=20;i++){
   p.path.move(i*128,0);
   for(int k=0;k<=128;k+=8){
    java.util.List<java.awt.Point> line=p.path.positions(Options.Shape.CONGA,19,1,k,Math.min(i,19));
    assertEquals(Math.min(i,19),line.size());
    if(i==20)assertEquals(19*128-k,line.get(0).x);
   }
  }
 }
 @Test public void otherModesAndToggle(){
  for(Options.Shape mode:new Options.Shape[]{Options.Shape.CIRCLE,Options.Shape.CHAOS}){
   p.options=new Options(){public Shape shape(){return mode;}};
   p.updateLeader();assertNull(p.leader);
  }
  p.options=new Options(){public boolean realLead(){return false;}};
  p.updateLeader();assertNull(p.leader);
 }
 @Test public void replacementAndReset(){
  follower=helper.pet(8493);p.updateLeader();assertSame(follower,p.leader);
  assertTrue(p.roster.seen.isEmpty());p.reset();assertNull(p.leader);
  p.updateLeader();assertNull(p.leader);
 }
}





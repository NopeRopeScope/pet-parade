package parade;
import java.awt.Point;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static parade.Options.Appearance.*;

public class WardrobeTest {
 final Wardrobe w=new Wardrobe();
 @Test public void defaultOff(){
  assertNull(w.pick(new Options(){}.appearance(),Costume.CRAB,19,0));
 }
 @Test public void crabsOnly(){
  assertArrayEquals(new Costume[]{Costume.CRAB,Costume.ROCK_CRAB,Costume.SAND_CRAB},Costume.values());
 }
 @Test public void uniform(){
  for(Costume c:Costume.values())for(int i=0;i<83;i++)assertSame(c,w.pick(UNIFORM,c,19,i));
 }
 @Test public void repeatable(){
  HashSet<Costume> seen=new HashSet<>();
  boolean different=false;
  for(int i=0;i<83;i++){
   Costume first=w.pick(RANDOM,Costume.CRAB,19,i);
   seen.add(first);
   different|=first!=w.pick(RANDOM,Costume.CRAB,20,i);
   assertSame(first,w.pick(RANDOM,Costume.SAND_CRAB,19,i));
  }
  assertTrue(different);
  assertTrue(seen.contains(Costume.CRAB));
  assertTrue(seen.contains(Costume.ROCK_CRAB));
  assertTrue(seen.contains(Costume.SAND_CRAB));
 }
 @Test public void cosmeticOnly(){
  RosterTest h=new RosterTest();
  Roster.Entry pet=new Roster.Entry(h.pet(388));
  pet.live=h.pet(388);
  Roster.Entry crab=new Roster.Entry(Costume.CRAB);
  crab.base=h.sized(50);
  ParadePlugin.Figure f=new ParadePlugin.Figure(null);
  f.follow(pet,crab,new Point(),0);
  assertSame(crab.base,f.getModel());
  assertSame(pet.live,f.source);
  assertSame(pet,f.entry);
  assertSame(pet,w.display(null,null,pet));
  f.follow(pet,pet,new Point(),0);
  assertSame(pet,f.visual);
  assertFalse(f.ready);
 }
}


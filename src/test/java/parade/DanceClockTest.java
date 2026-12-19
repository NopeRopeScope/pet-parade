package parade;
import java.awt.Point;
import org.junit.Test;
import static org.junit.Assert.*;
import static parade.Options.Dance.*;

public class DanceClockTest {
 final DanceClock clock=new DanceClock();
 @Test public void optInAndDelay(){
  assertEquals(OFF,new Options(){}.dance());
  for(int i=0;i<49;i++)clock.tick(SYNC,true);
  assertEquals(0,clock.sway(SYNC,0),0);
  clock.tick(SYNC,true);
  assertTrue(clock.sway(SYNC,0)>0);
 }
 @Test public void temporaryCrabs(){
  assertNull(clock.costume(CRAB_RAVE,null));
  for(int i=0;i<50;i++)clock.tick(CRAB_RAVE,true);
  assertEquals(Costume.CRAB,clock.costume(CRAB_RAVE,null));
  assertEquals(Costume.SAND_CRAB,clock.costume(CRAB_RAVE,Costume.SAND_CRAB));
  assertNull(clock.costume(SYNC,null));
  clock.tick(CRAB_RAVE,false);
  assertNull(clock.costume(CRAB_RAVE,null));
 }
 @Test public void staggeredEmotes(){
  for(int i=0;i<50;i++)clock.tick(WAVE,true);
  assertTrue(clock.active(WAVE,0));
  assertFalse(clock.active(WAVE,1));
  for(int i=0;i<4;i++)clock.tick(WAVE,true);
  assertTrue(clock.active(WAVE,1));
  assertEquals(-1,DanceClock.emote(null));
  assertNotEquals(DanceClock.emote(Costume.CRAB),DanceClock.emote(Costume.ROCK_CRAB));
 }
 @Test public void danceFailureKeepsWalk(){
  RosterTest h=new RosterTest();
  Roster.Entry e=new Roster.Entry(Costume.CRAB);
  e.referenceSpan=50;
  assertNull(e.checkedFrame(h.sized(500),true));
  assertTrue(e.danceFailed);
  assertFalse(e.incompatible);
 }
 @Test public void regularCrabUsesNormalRig(){
  assertEquals(-1,DanceClock.emote(Costume.CRAB));
  Point home=new Point(128,128);
  assertEquals(166,DanceClock.footwork(home,20).x);
  assertEquals(90,DanceClock.footwork(home,60).x);
  assertEquals(1024,DanceClock.turn(104));
  assertEquals(home,DanceClock.footwork(home,128));
  for(int i=0;i<1000;i++){
   clock.tick(SYNC,true);
   assertEquals(i<49?-1:(i-49)%160,clock.step(SYNC,0));
  }
  clock.tick(SYNC,false);
  assertEquals(-1,clock.step(SYNC,0));
 }
 @Test public void timing(){
  for(int i=0;i<61;i++)clock.tick(WAVE,true);
  assertEquals(clock.sway(SYNC,0),clock.sway(SYNC,82),0);
  double first=clock.sway(WAVE,0);
  assertNotEquals(first,clock.sway(WAVE,1),0.01);
  for(int i=0;i<4;i++)clock.tick(WAVE,true);
  assertEquals(first,clock.sway(WAVE,1),0.0001);
 }
 @Test public void movementAndReset(){
  Point anchor=new Point(128,128);
  for(int i=0;i<62;i++)clock.tick(SYNC,true);
  assertNotEquals(anchor,DanceClock.position(anchor,clock.sway(SYNC,0)));
  assertEquals(new Point(128,128),anchor);
  for(int i=0;i<10;i++)clock.tick(SYNC,false);
  assertSame(anchor,DanceClock.position(anchor,clock.sway(SYNC,0)));
  for(int i=0;i<62;i++)clock.tick(SYNC,true);
  clock.tick(OFF,true);
  assertEquals(0,clock.sway(SYNC,0),0);
 }
}



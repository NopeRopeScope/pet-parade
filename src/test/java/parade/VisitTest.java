package parade;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import org.junit.Test;
import static org.junit.Assert.*;
public class VisitTest {
 final RosterTest helper=new RosterTest();
 final ParadePlugin p=new ParadePlugin();
 public VisitTest(){
  p.options=new Options(){public boolean outside(){return true;}};
  p.enterHouse();
  java.util.stream.IntStream.range(0,40000).filter(Pets::matches).limit(19)
   .forEach(id->p.roster.add(null,helper.pet(id)));
  p.refreshList();
 }
 void state(GameState s){
  GameStateChanged e=new GameStateChanged();e.setGameState(s);p.onGameStateChanged(e);
 }
 @Test public void outsideAndReload(){
  p.path.move(1,1);
  for(int i=0;i<3;i++){
   state(GameState.LOADING);state(GameState.LOGGED_IN);p.outside(i);
   assertEquals(19,p.pets.size());assertFalse(p.house);assertNull(p.path.last);
   for(Roster.Entry entry:p.pets)assertNull(entry.live);
  }
 }
 @Test public void nextHouseStartsEmpty(){
  p.mine=true;p.outside(0);p.enterHouse();
  assertTrue(p.roster.seen.isEmpty());assertNull(p.mine);assertTrue(p.pets.isEmpty());
  p.roster.add(null,helper.pet(14517));p.refreshList();
  assertEquals(1,p.pets.size());assertEquals("Egg",p.pets.get(0).name);
 }
 @Test public void logoutClears(){p.outside(0);state(GameState.LOGIN_SCREEN);assertTrue(p.roster.seen.isEmpty());}
 @Test public void hopClears(){state(GameState.HOPPING);assertTrue(p.roster.seen.isEmpty());}
 @Test public void disabledClears(){p.outside(0);p.options=new Options(){};p.outside(0);assertTrue(p.roster.seen.isEmpty());}
 @Test public void excludedHouseDoesNotCarry(){
  p.options=new Options(){public boolean outside(){return true;}public Houses houses(){return Houses.MY_HOUSE_ONLY;}};
  p.mine=false;p.outside(0);assertTrue(p.pets.isEmpty());assertTrue(p.roster.seen.isEmpty());
 }
 @Test public void directHouseTransition(){
  state(GameState.LOADING);state(GameState.LOGGED_IN);p.enterHouse();assertTrue(p.roster.seen.isEmpty());
 }
}

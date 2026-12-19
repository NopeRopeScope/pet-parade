package parade;
import org.junit.Test;
import static org.junit.Assert.*;

public class ControlsTest {
 private final ParadePlugin plugin=new ParadePlugin();
 public ControlsTest(){plugin.options=new Options(){};}

 @Test public void independentPauseReasons(){
  assertFalse(plugin.options.showStatus());
  plugin.hideKey.hotkeyPressed();
  assertTrue(plugin.paused());
  plugin.combatTick(true);
  plugin.hideKey.hotkeyReleased();
  for(int i=0;i<10;i++){
   assertTrue(plugin.paused());
   plugin.combatTick(false);
  }
  assertFalse(plugin.paused());
 }

 @Test public void optOut(){
  plugin.options=new Options(){public boolean pauseCombat(){return false;}};
  plugin.combatTick(true);
  assertFalse(plugin.paused());
 }

 @Test public void boundedRosterStillRefreshes(){
  RosterTest helper=new RosterTest();
  int id=net.runelite.api.gameval.NpcID.POH_EGG;
  for(int i=0;i<200;i++)plugin.roster.add(null,helper.pet(id));
  assertEquals(83,plugin.roster.seen.size());
  plugin.roster.begin();
  plugin.roster.add(null,helper.pet(id));
  assertEquals(1,plugin.roster.nearby);
  assertNotNull(plugin.roster.seen.values().iterator().next().live);
 }
}

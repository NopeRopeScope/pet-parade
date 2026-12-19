package parade;

import net.runelite.api.gameval.NpcID;
import static net.runelite.api.gameval.AnimationID.*;

public enum Costume {
 CRAB(NpcID.HARMLESS_ISLAND_CRAB, CRAB_READY, CRAB_WALK),
 ROCK_CRAB(NpcID.HORROR_ROCKCRAB, HORROR_CRAB_READY, HORROR_CRAB_WALK),
 SAND_CRAB(NpcID.ZEAH_SANDCRAB, HORROR_CRAB_READY, HORROR_CRAB_WALK);

 final int id, idle, walk;
 Costume(int id,int idle,int walk){
  this.id=id;
  this.idle=idle;
  this.walk=walk;
 }
}


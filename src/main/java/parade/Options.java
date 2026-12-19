package parade;
import net.runelite.client.config.*;
@ConfigGroup("petparade")
public interface Options extends Config {
 @ConfigSection(name="Advanced",description="Pet diagnostics",position=22,closedByDefault=true)
 String ADVANCED="advanced";

 @ConfigItem(keyName="holdHide",name="Hold to hide",description="Hold this key to restore normal pets temporarily",position=16)
 default Keybind holdHide(){return Keybind.NOT_SET;}

 @ConfigItem(keyName="pauseCombat",name="Pause in combat",description="Pause for ten game ticks after a hit or combat interaction",position=17)
 default boolean pauseCombat(){return true;}

 enum Appearance { ORIGINAL, UNIFORM, RANDOM }
 @ConfigItem(keyName="appearance",name="Follower override",description="Change only the appearance of parade figures",position=18)
 default Appearance appearance(){return Appearance.ORIGINAL;}
 @ConfigItem(keyName="uniform",name="Uniform crab",description="Use this crab in every Uniform slot",position=19)
 default Costume uniform(){return Costume.CRAB;}
 @Range(min=0,max=9999)
 @ConfigItem(keyName="mix",name="Random seed",description="Change this number to reshuffle Random crabs without changing pet order",position=20)
 default int mix(){return 19;}

 enum Dance { OFF, SYNC, WAVE, CRAB_RAVE }
 @ConfigItem(keyName="dance",name="Idle dance",description="Crab Rave turns parade pets into dancing crabs while idle. Sync and Wave use native dances for crab overrides.",position=21)
 default Dance dance(){return Dance.OFF;}

 enum Shape { CONGA, CIRCLE, CHAOS }
 enum Order { ALPHABETICAL, REVERSE, SHUFFLE }
 @ConfigItem(keyName="shape",name="Formation",description="Choose how the parade moves",position=0)
 default Shape shape(){return Shape.CONGA;}
 @ConfigItem(keyName="order",name="Order",description="Sort by display name or shuffle",position=1)
 default Order order(){return Order.ALPHABETICAL;}
 @Range(min=1,max=3)
 @ConfigItem(keyName="gap",name="Spacing",description="Spacing in tiles",position=2)
 default int gap(){return 1;}
 @Range(min=1,max=83)
 @ConfigItem(keyName="limit",name="Pet limit",description="Maximum parade size",position=3)
 default int limit(){return 83;}
 @Range(min=0,max=999)
 @ConfigItem(keyName="seed",name="Shuffle seed",description="Change the shuffled order",position=4)
 default int seed(){return 19;}
 @ConfigItem(keyName="showStatus",name="Show counts",description="Show detected pets and available models",position=5)
 default boolean showStatus(){return false;}
 @ConfigItem(keyName="names",name="Show roster",description="Plus is nearby, minus is remembered",position=6)
 default boolean names(){return false;}
 @ConfigItem(keyName="hideOriginals",name="Hide originals",description="Hide only nearby pets with an active parade figure",position=7)
 default boolean hideOriginals(){return true;}
 @ConfigItem(keyName="inspect",name="Inspect other NPCs",description="List unrecognized NPCs in the instance while a parade is present",position=8,section=ADVANCED)
 default boolean inspect(){return false;}
 @ConfigItem(keyName="animate",name="Animate followers",description="Use walk and idle cycles for compatible pets",position=9)
 default boolean animate(){return true;}
 @ConfigItem(keyName="hideSpeech",name="Hide pet speech",description="Suppress overhead text and other overhead indicators on hidden originals only. Chatbox messages are unchanged.",position=10)
 default boolean hideSpeech(){return true;}
 enum Houses {
  ALL_HOUSES, MY_HOUSE_ONLY, OTHER_HOUSES_ONLY, DISABLED;
  boolean allows(Boolean mine){
   return this==ALL_HOUSES || (mine!=null && (mine?this==MY_HOUSE_ONLY:this==OTHER_HOUSES_ONLY));
  }
 }
 @ConfigItem(keyName="houses",name="House activation",description="For restricted modes, right-click the overlay to identify each house after loading",position=11)
 default Houses houses(){return Houses.ALL_HOUSES;}
 @Range(min=1,max=5)
 @ConfigItem(keyName="rosterPage",name="Roster page",description="Show 19 pets per page",position=12)
 default int rosterPage(){return 1;}
 @ConfigItem(keyName="outside",name="Follow outside",description="Keep pets in the open world until the next house visit or logout",position=13)
 default boolean outside(){return false;}
 @ConfigItem(keyName="gaits",name="Show movement IDs",description="Add NPC ID and preferred movement cycle to Show roster. Turn off Inspect other NPCs first.",position=14,section=ADVANCED)
 default boolean gaits(){return false;}
 @ConfigItem(keyName="realLead",name="Real pet leads",description="Conga only. Reserve room for your clickable follower and adjust for its distance.",position=15)
 default boolean realLead(){return true;}
}





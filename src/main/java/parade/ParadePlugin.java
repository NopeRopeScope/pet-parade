package parade;
import com.google.inject.Provides;
import javax.inject.Inject;
import java.util.*;
import java.awt.Point;
import net.runelite.api.*;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.*;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.callback.ClientThread;

@PluginDescriptor(name="Pet Parade",description="Local house pet formations",enabledByDefault=false)
public class ParadePlugin extends Plugin {
 @Inject Client client;
 @Inject net.runelite.client.callback.RenderCallbackManager callbacks;
 final Map<Integer,String> other=new TreeMap<>();
 final net.runelite.client.callback.RenderCallback filter=new net.runelite.client.callback.RenderCallback(){
  @Override public boolean addEntity(Renderable entity,boolean ui){
   if(!(entity instanceof NPC) || figures.isEmpty())return true;
   if(client!=null && entity==client.getFollower())return true;
   for(Figure f:figures){
    if(f.source==entity && f.ready && f.entry!=null && f.entry.live==entity
       && f.entry.id==f.source.getId() && f.isActive() && Pets.matches(((NPC)entity).getId()) && options.hideOriginals())return ui && !options.hideSpeech();
   }
   return true;
  }
 };
 @Inject ClientThread thread;
 @Inject Options options;
 @Inject net.runelite.client.input.KeyManager keys;
 volatile boolean held;
 int quietTicks;
 final net.runelite.client.util.HotkeyListener hideKey =
  new net.runelite.client.util.HotkeyListener(() -> options.holdHide()){
   @Override public void hotkeyPressed(){held=true;}
   @Override public void hotkeyReleased(){held=false;}
  };

 @Subscribe public void onFocusChanged(FocusChanged event){
  if(!event.isFocused())held=false;
 }

 @Subscribe public void onHitsplatApplied(HitsplatApplied event){
  if(event.getActor()==client.getLocalPlayer() && options.pauseCombat())quietTicks=10;
 }

 void combatTick(boolean fighting){
  quietTicks=!options.pauseCombat()?0:fighting?10:Math.max(0,quietTicks-1);
 }

 boolean paused(){return held || (quietTicks>0 && options.pauseCombat());}

 void pauseFigures(){
  for(Figure f:figures)if(f.isActive())f.setActive(false);
  status=null;
 }
 @Provides Options options(ConfigManager manager){return manager.getConfig(Options.class);}
 final DanceClock dance=new DanceClock();
 final Wardrobe wardrobe=new Wardrobe();
 final Path path=new Path();
 final Roster roster=new Roster();
 final List<Roster.Entry> pets=new ArrayList<>();
 static final class Figure extends RuneLiteObject {
  NPC source;
  Roster.Entry entry,visual;


  final Client owner;
  Point previous;
  int grace,cycle=-1,retry;
  boolean animate=true;
  boolean stepping;
  int emote=-1;
  boolean dancing;
  static int choose(Roster.Entry e,boolean moving){
   if(!moving)return e.idle;
   if(e.walk>0 && e.walk!=e.idle)return e.walk;
   if(e.observed>0 && e.observed!=e.idle)return e.observed;
   return e.run>0 && e.run!=e.idle?e.run:e.idle;
  }
  void switchCycle(int next){
   if(next==cycle && (next<0 || getAnimationController()!=null || retry-- > 0))return;
   cycle=next;
   setAnimationController(null);
   if(next>=0){
    retry=10;Animation a=owner.loadAnimation(next);
    if(a!=null){
     setAnimation(a);
     getAnimationController().setOnFinished(AnimationController::loop);
    }
   }
  }
  void follow(Roster.Entry original,Roster.Entry e,Point pos,int facing){
   boolean changed=entry!=original || visual!=e;

   if(changed){
    entry=original;visual=e;ready=false;previous=null;grace=0;switchCycle(-1);
    setOrientation(facing);
   }else{
    int turn=((facing-getOrientation()+1024)&2047)-1024;
    setOrientation((getOrientation()+Math.max(-64,Math.min(64,turn)))&2047);
   }
   source=original.live;
   boolean moved=previous!=null && !pos.equals(previous);
   grace=moved?3:Math.max(0,grace-1);
   previous=pos;
   boolean eligible=animate && !e.incompatible && e.rig!=null && e.referenceSpan>0;
   dancing=eligible && emote>=0 && grace==0 && !e.danceFailed;
   try{switchCycle(eligible?(dancing?emote:choose(e,grace>0 || stepping)):-1);}
   catch(RuntimeException ex){
    if(dancing)e.danceFailed=true;else e.incompatible=true;
    switchCycle(-1);
   }
  }
  volatile boolean ready;
  Figure(Client client){super(client);owner=client;}
  @Override public Model getModel(){
   if(visual!=null && !visual.incompatible && getAnimationController()!=null){
    try{
     Model frame=visual.checkedFrame(getAnimationController().animate(visual.rig),dancing);
     if(frame!=null){ready=true;return frame;}
    }catch(RuntimeException ex){if(dancing)visual.danceFailed=true;else visual.incompatible=true;}
   }
   if(visual!=null && visual!=entry){
    ready=visual.base!=null;
    return visual.base;
   }
   NPC n=source;
   Model result=n!=null && Pets.matches(n.getId()) && (entry==null || (entry.live==n && entry.id==n.getId()))?n.getModel():null;
   if(entry!=null)result=entry.select(result);
   ready=result!=null;
   return result;
  }
 }
 @Inject net.runelite.client.ui.overlay.OverlayManager overlays;
 volatile Boolean mine;
 private volatile String status;
 private final net.runelite.client.ui.overlay.Overlay panel=new net.runelite.client.ui.overlay.Overlay(){
  {setPosition(net.runelite.client.ui.overlay.OverlayPosition.TOP_LEFT);
   addMenuEntry(MenuAction.RUNELITE_OVERLAY,"Mark as my house","Pet Parade",e->{if(house)mine=true;});
   addMenuEntry(MenuAction.RUNELITE_OVERLAY,"Mark as another house","Pet Parade",e->{if(house)mine=false;});
  }
  @Override public java.awt.Dimension render(java.awt.Graphics2D g){
   String line=status;
   if(line==null)return null;
   String[] rows=line.split("\\n");int width=0;for(String r:rows)width=Math.max(width,g.getFontMetrics().stringWidth(r)+20);int height=10+16*rows.length;
   g.setColor(new java.awt.Color(12,20,26,210));g.fillRoundRect(0,0,width,height,8,8);
   g.setColor(java.awt.Color.ORANGE);int y=18;for(String r:rows){g.drawString(r,10,y);y+=16;}
   return new java.awt.Dimension(width,height);
  }
 };
 @Override protected void startUp(){keys.registerKeyListener(hideKey);overlays.add(panel);callbacks.register(filter);}
 final List<Figure> figures=new ArrayList<>();
 NPC leader;
 int leadOffset;
 void updateLeader(){
  boolean conga=options.shape()==Options.Shape.CONGA;
  leader=conga && options.realLead() && !pets.isEmpty()?client.getFollower():null;
  int target=0;
  if(leader!=null){
   LocalPoint loc=leader.getLocalLocation();
   target=loc==null || path.last==null?128:Math.max(128,Math.min(384,
     (int)Math.round(path.last.distance(loc.getX(),loc.getY()))));
  }
  if(path.length==0 && figures.isEmpty())leadOffset=target;
  leadOffset=conga?leadOffset+Math.max(-8,Math.min(8,target-leadOffset)):0;
 }
 int paradeSize(){return Math.min(options.limit(),pets.size());}
 Roster.Entry at(int i){return pets.get(i);}
 int plane=-1;
 boolean house,portal;
 void detach(){
  figures.forEach(f->f.setActive(false));
  leader=null;leadOffset=0;status=null; other.clear(); figures.clear(); pets.clear(); path.clear();dance.reset(); plane=-1;
  roster.begin();
 }
 void reset(){
  wardrobe.clear();detach();mine=null;house=false;portal=false;roster.clear();
 }
 void leaveScene(){
  if(!options.outside() || !options.houses().allows(mine)){reset();return;}
  detach();house=false;portal=false;
 }
 void enterHouse(){
  if(house)return;
  reset();house=true;
 }
 @Override protected void shutDown(){keys.unregisterKeyListener(hideKey);held=false;quietTicks=0;callbacks.unregister(filter);overlays.remove(panel);thread.invoke(this::reset);}
 @Subscribe public void onGameStateChanged(GameStateChanged e){
  if(e.getGameState()==GameState.LOADING)leaveScene();
  else if(e.getGameState()!=GameState.LOGGED_IN){held=false;quietTicks=0;reset();}
 }
 @Subscribe public void onGameObjectSpawned(GameObjectSpawned event){
  if(event.getGameObject().getId()==net.runelite.api.gameval.ObjectID.POH_EXIT_PORTAL)portal=true;
 }
 void refreshList(){
  pets.clear();pets.addAll(roster.seen.values());
  Path.sort(pets,e->e.name,options.order(),options.seed());
 }
 void outside(int level){
  if(house)leaveScene();
  if(!options.outside() || !options.houses().allows(mine)){reset();return;}
  if(plane!=level)detach();
  plane=level;portal=false;
  roster.begin();refreshList();
 }
 @Subscribe public void onGameTick(GameTick tick){
  WorldView world=client.getTopLevelWorldView();
  if(options.houses()==Options.Houses.DISABLED){reset();return;}
  if(world==null || client.getGameState()!=GameState.LOGGED_IN)return;
  Player local=client.getLocalPlayer();
  Actor target=local==null?null:local.getInteracting();
  combatTick(target!=null && (local.getHealthRatio()>=0 || target.getHealthRatio()>=0));
  if(!world.isInstance()){outside(world.getPlane());return;}
  if(!house){
   if(!options.outside() && !roster.seen.isEmpty())reset();
   boolean found=portal;
   if(!found)for(NPC n:world.npcs())if(Pets.matches(n.getId())){found=true;break;}
   if(!found){if(plane!=-1)detach();return;}
   enterHouse();
  }
  if(plane!=-1 && plane!=world.getPlane())detach();
  plane=world.getPlane();
  roster.begin(); for(NPC n:world.npcs()){
   if(n==client.getFollower())continue;
   roster.add(client,n);
   if(options.inspect() && !Pets.servant(n.getId()) && !Pets.matches(n.getId()) && n.getName()!=null && !n.getName().equalsIgnoreCase("null") && other.size()<24)
    other.put(n.getId(),n.getName());
  }
  refreshList();
 }
 @Subscribe public void onClientTick(ClientTick tick){
  if(pets.isEmpty())return;
  Player player=client.getLocalPlayer();
  WorldView w=client.getTopLevelWorldView();
  if(player==null || w==null || w.getPlane()!=plane || w.isInstance()!=house){detach();return;}
  Options.Houses mode=options.houses();
  if(!house && (!options.outside() || !mode.allows(mine))){reset();return;}
  if(!mode.allows(mine)){
   for(Figure f:figures)f.setActive(false);
   leader=null;leadOffset=0;figures.clear();path.clear();dance.reset();
   status=mode==Options.Houses.DISABLED?null:mine==null?"Pet Parade | Right-click to identify house":"Pet Parade | Paused for this house";
   return;
  }
  if(paused()){
   dance.reset();
   pauseFigures();
   LocalPoint pos=player.getLocalLocation();
   path.move(pos.getX(),pos.getY());
   return;
  }
  if(house)for(Roster.Entry e:pets)if(e.live!=null && e.live.getId()==e.id && (e.walk<=0 || e.walk==e.idle))e.sample(e.live);
  LocalPoint here=player.getLocalLocation();
  Options.Dance style=options.dance();
  dance.tick(style,path.last!=null && path.last.x==here.getX() && path.last.y==here.getY());
  path.move(here.getX(),here.getY());
  updateLeader();
  List<Point> targets=path.positions(options.shape(),paradeSize(),options.gap(),leadOffset,figures.size());
  while(figures.size()>targets.size())figures.remove(figures.size()-1).setActive(false);
  Options.Appearance modeNpc=options.appearance();
  Costume uniform=options.uniform();
  int mix=options.mix();
  for(int i=0;i<targets.size();i++){
   if(figures.size()==i)figures.add(new Figure(client));
   Figure figure=figures.get(i);
   Point pos=targets.get(i);
   Costume choice=dance.costume(style,wardrobe.pick(modeNpc,uniform,mix,i));
   Roster.Entry displayEntry=wardrobe.display(client,choice,at(i));
   boolean regular=choice==Costume.CRAB && displayEntry!=at(i) && options.animate();
   int step=regular?dance.step(style,i):-1;
   figure.stepping=step>=0 && step<128;
   figure.emote=displayEntry!=at(i) && dance.active(style,i)?DanceClock.emote(choice):-1;
   double sway=choice==null && style!=Options.Dance.CRAB_RAVE?dance.sway(style,i):0;
   Point display=step>=0?DanceClock.footwork(pos,step):DanceClock.position(pos,sway);
   LocalPoint loc=new LocalPoint(display.x,display.y,w);
   if(loc.getSceneX()<0 || loc.getSceneY()<0 || loc.getSceneX()>=w.getSizeX() || loc.getSceneY()>=w.getSizeY()){figure.ready=false;figure.setActive(false);continue;}
   Roster.Entry pet=at(i);
   figure.setLocation(loc,plane);
   Point ahead=i==0?path.last:targets.get(i-1);
   if(options.shape()!=Options.Shape.CONGA){
    Point prev=figure.previous;
    if(figure.entry==pet && prev!=null && !prev.equals(pos))
     ahead=new Point(2*pos.x-prev.x,2*pos.y-prev.y);
    else ahead=path.last;
   }
   figure.animate=options.animate();

   int facing=(int)(Math.atan2(pos.x-ahead.x,pos.y-ahead.y)*1024/Math.PI);
   figure.follow(pet,displayEntry,pos,(facing+DanceClock.turn(step)+(int)Math.round(220*sway))&2047);
   if(!figure.isActive())figure.setActive(true);
  }
  if(options.showStatus() || (house && mode!=Options.Houses.ALL_HOUSES)){
   int ready=0;
   for(Figure f:figures)if(f.ready && f.isActive())ready++;
   String summary="Pet Parade  |  "+(house?roster.nearby+" nearby":"Outside")+"  |  "+pets.size()+" seen"+(leader==null?"":" + follower")+"  |  "+ready+" ready";
   StringBuilder b=new StringBuilder(summary);
   if(leader!=null && options.names())b.append("\nLead: ").append(leader.getName());
   if(house && options.inspect()){
    b.append("\nOther NPCs");
    other.forEach((id,name)->b.append("\n").append(name).append(" #").append(id));
   }else if(options.names()){
    int pages=(pets.size()+18)/19, page=Math.min(pages,Math.max(1,options.rosterPage()));
    int start=(page-1)*19;
    if(pages>1)b.append("\nPage ").append(page).append("/").append(pages);
    for(Roster.Entry e:pets.subList(start,Math.min(start+19,pets.size())))b.append("\n").append(e.live==null?"- ":"+ ").append(e.name).append(options.gaits()?" ["+e.id+" "+e.gait()+"]":e.incompatible?" (fallback)":"");
   }
   status=b.toString();
  }else{
   status=null;
  }
 }
}





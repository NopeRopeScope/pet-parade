package parade;
import java.util.*;
import net.runelite.api.*;

final class Roster {
 static final class Entry {
  final String name;
  final int id;
  NPC live;
  Model base,rig;
  int width=128,height=128,walk=-1,idle=-1;
  boolean incompatible,danceFailed;
  int run=-1,observed=-1,candidate=-1,samples;
  java.lang.ref.WeakReference<NPC> previousNpc;
  int lastX,lastY;
  void sample(NPC n){
   walk=n.getWalkAnimation();idle=n.getIdlePoseAnimation();run=n.getRunAnimation();
   if(walk>0 && walk!=idle)return;
   net.runelite.api.coords.LocalPoint loc=n.getLocalLocation();
   if(loc==null)return;
   int x=loc.getX(),y=loc.getY(),pose=n.getPoseAnimation();
   int distance=Math.max(Math.abs(x-lastX),Math.abs(y-lastY));
   if(previousNpc!=null && previousNpc.get()==n && distance>0 && distance<=256 && pose>0 && pose!=idle && n.getAnimation()<0){
    samples=candidate==pose?samples+1:1;
    candidate=pose;
    if(samples>=2)observed=pose;
   }
   previousNpc=new java.lang.ref.WeakReference<>(n);lastX=x;lastY=y;
  }
  String gait(){
   if(incompatible)return "fallback";
   if(walk>0 && walk!=idle)return "walk "+walk;
   if(observed>0)return "learned "+observed;
   if(run>0 && run!=idle)return "run "+run;
   return "idle only";
  }
  Model checkedFrame(Model frame){return checkedFrame(frame,false);}
  Model checkedFrame(Model frame,boolean dancing){
   if(frame==null || frame==rig || referenceSpan<=0)return null;
   if(width!=128 || height!=128){
    if(frame.getVerticesX()==rig.getVerticesX() || frame.getVerticesY()==rig.getVerticesY() || frame.getVerticesZ()==rig.getVerticesZ())return null;
    frame.scale(width,height,width);
   }
   int size=span(frame);
   if(size<referenceSpan*0.5 || size>referenceSpan*(quetzin()?1.25:1.5)){
    if(dancing)danceFailed=true;else incompatible=true;
    return null;
   }
   return frame;
  }
  Entry(Costume c){
   name=c.name();id=c.id;idle=c.idle;walk=c.walk;
  }
  Entry(NPC n){
   name=n.getId()==net.runelite.api.gameval.NpcID.POH_EGG?"Egg":n.getName();id=n.getId();
  }
  int referenceSpan;
  Boolean fallbackSafe;
  boolean quetzin(){return id==net.runelite.api.gameval.NpcID.POH_QUETZAL_PET;}
  static int span(Model m){
   int count=m.getVerticesCount();
   if(count<=0)return 0;
   float max=0;
   for(float[] axis:new float[][]{m.getVerticesX(),m.getVerticesY(),m.getVerticesZ()}){
    if(axis==null || axis.length<count)return 0;
    float lo=axis[0],hi=lo;
    for(int i=1;i<count;i++){lo=Math.min(lo,axis[i]);hi=Math.max(hi,axis[i]);}
    max=Math.max(max,hi-lo);
   }
   return Float.isFinite(max)?Math.round(max):0;
  }
  Model select(Model actual){
   if(actual!=null && referenceSpan==0)referenceSpan=span(actual);
   if(!quetzin())return actual!=null?actual:base;
   if(actual!=null){
    if(referenceSpan==0)referenceSpan=span(actual);
    return actual;
   }
   if(base==null || referenceSpan<=0)return null;
   if(fallbackSafe==null){
    int size=span(base);
    fallbackSafe=size>=referenceSpan*0.65 && size<=referenceSpan*1.25;
   }
   return fallbackSafe?base:null;
  }
  void observe(Client client,NPC n){
   live=n;sample(n);
   if(base!=null)return;
   NPCComposition def=n.getTransformedComposition();
   if(def==null)def=n.getComposition();
   load(client,def);
  }
  void load(Client client,NPCComposition def){
   if(def==null)return;
   int[] ids=def.getModels();
   if(ids==null || ids.length==0)return;
   ModelData[] parts=new ModelData[ids.length];
   for(int i=0;i<ids.length;i++){
    parts[i]=client.loadModelData(ids[i]);
    if(parts[i]==null)return;
   }
   ModelData data=client.mergeModels(parts,parts.length);
   if(data==null)return;
   short[] from=def.getColorToReplace(),to=def.getColorToReplaceWith();
   if(from!=null && to!=null){
    data.cloneColors();
    for(int i=0;i<Math.min(from.length,to.length);i++)data.recolor(from[i],to[i]);
   }
   int w=def.getWidthScale(),h=def.getHeightScale();
   if(w>0 && h>0){width=w;height=h;}
   if(w!=128 || h!=128){
    ModelData original=client.mergeModels(parts,parts.length);
    if(original!=null){
     if(from!=null && to!=null){
      original.cloneColors();
      for(int i=0;i<Math.min(from.length,to.length);i++)original.recolor(from[i],to[i]);
     }
     rig=original.light();
    }
    data.cloneVertices().scale(width,height,width);
   }
   base=data.light();if(w==128 && h==128)rig=base;
  }
 }
 final Map<String,Entry> seen=new LinkedHashMap<>();
 final Map<Integer,Integer> counts=new HashMap<>();
 int nearby;
 void begin(){
  counts.clear();nearby=0;
  for(Entry e:seen.values()){if(e.live==null)e.previousNpc=null;e.live=null;}
 }
 void add(Client c,NPC n){
  if(!Pets.matches(n.getId()) || (n.getId()!=net.runelite.api.gameval.NpcID.POH_EGG && n.getName()==null))return;
  int id=n.getId();
  String key=id+":"+counts.merge(id,1,Integer::sum);
  if(seen.size()>=83 && !seen.containsKey(key))return;
  seen.computeIfAbsent(key,k->new Entry(n)).observe(c,n);
  nearby++;
 }
 void clear(){seen.clear();begin();}
}



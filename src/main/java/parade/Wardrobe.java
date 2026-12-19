package parade;

import java.util.EnumMap;
import java.util.Random;
import net.runelite.api.Client;

// Only display models are cached here. Never put these entries in the house roster.
final class Wardrobe {
 private final EnumMap<Costume,Roster.Entry> models=new EnumMap<>(Costume.class);
 private final EnumMap<Costume,Integer> retry=new EnumMap<>(Costume.class);
 private final Costume[] choices=Costume.values();
 private final Costume[] slots=new Costume[83];
 private int seed=-1;

 Costume pick(Options.Appearance mode,Costume uniform,int mix,int slot){
  if(mode==Options.Appearance.ORIGINAL)return null;
  if(mode==Options.Appearance.UNIFORM)return uniform;
  if(seed!=mix || slots[0]==null){
   Random rng=new Random(mix);
   for(int i=0;i<slots.length;i++)slots[i]=choices[rng.nextInt(choices.length)];
   seed=mix;
  }
  return slots[slot];
 }

 Roster.Entry display(Client client,Costume c,Roster.Entry original){
  if(c==null)return original;
  Roster.Entry cached=models.get(c);
  if(cached!=null)return cached;
  int tick=client.getTickCount();
  if(tick<retry.getOrDefault(c,Integer.MIN_VALUE))return original;
  retry.put(c,tick+3);
  try{
   Roster.Entry e=new Roster.Entry(c);
   e.load(client,client.getNpcDefinition(c.id));
   if(e.base==null)return original;
   e.referenceSpan=Roster.Entry.span(e.base);
   if(e.referenceSpan<=0)return original;
   models.put(c,e);
   return e;
  }catch(RuntimeException unavailable){
   return original;
  }
 }

 void clear(){models.clear();retry.clear();}
}

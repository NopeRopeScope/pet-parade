package parade;

import java.awt.Point;

final class DanceClock {
 private int still,beat,level;

 void reset(){still=beat=level=0;}

 void tick(Options.Dance mode,boolean stationary){
  if(mode==Options.Dance.OFF){reset();return;}
  still=stationary?(still==559?399:still)+1:0;
  level=still>=50?Math.min(10,level+1):Math.max(0,level-1);
  beat=level==0?0:(beat+1)%50;
 }

 boolean active(Options.Dance mode,int slot){
  return mode!=Options.Dance.OFF && still>=50+(mode==Options.Dance.WAVE?slot*4:0);
 }

 Costume costume(Options.Dance mode,Costume normal){
  return normal==null && mode==Options.Dance.CRAB_RAVE && active(mode,0)?Costume.CRAB:normal;
 }

 // Two side steps, a full turn and a held pose. Only rotate the whole figure.
 int step(Options.Dance mode,int slot){
  if(!active(mode,slot))return -1;
  return (still-50-(mode==Options.Dance.WAVE?slot*4:0))%160;
 }

 static int emote(Costume c){
  return c==Costume.ROCK_CRAB || c==Costume.SAND_CRAB?
    net.runelite.api.gameval.AnimationID.HORROR_CRAB_DANCE:-1;
 }

 static int turn(int step){
  if(step<0 || step>=128)return 0;
  if(step>=80)return (step-80)*2048/48;
  return (int)Math.round(220*Math.sin(step*Math.PI/20));
 }

 static Point footwork(Point anchor,int step){
  if(step<0 || step>=80)return anchor;
  double phase=(step%40)*Math.PI/40;
  int stride=(int)Math.round(38*Math.sin(phase)*Math.sin(phase));
  return new Point(anchor.x+(step<40?stride:-stride),anchor.y);
 }

 double sway(Options.Dance mode,int slot){
  if(level==0)return 0;
  int delay=mode==Options.Dance.WAVE?slot*4:0;
  return level*0.1*Math.sin((beat-delay)*Math.PI/25);
 }

 // Offset the displayed location only. Keep the recorded trail and gait intact.
 static Point position(Point anchor,double sway){
  if(sway==0)return anchor;
  return new Point(anchor.x+(int)Math.round(30*sway),
                   anchor.y+(int)Math.round(10*sway*sway));
 }
}




package parade;
import java.awt.Point;
import java.util.*;
import java.util.function.Function;
import static java.lang.Math.*;
final class Path {
 final Deque<Point> history=new ArrayDeque<>();
 Point last;

 double length;
 int motion;
 void clear(){history.clear();last=null;motion=0;length=0;}
 static <T> void sort(List<T> list,Function<T,String> name,Options.Order order,int seed){
  list.sort(Comparator.comparing(name,String.CASE_INSENSITIVE_ORDER));
  if(order==Options.Order.REVERSE)Collections.reverse(list);
  if(order==Options.Order.SHUFFLE)Collections.shuffle(list,new Random(seed));
 }
 void move(int x,int y){
  Point next=new Point(x,y);
  if(next.equals(last))return;
  if(last!=null && last.distance(next)>400)clear();
  if(last!=null){

   length+=last.distance(next);
   motion+=(int)last.distance(next);
  }
  history.addFirst(next);last=next;
  if(history.size()>4096){
   Point old=history.removeLast();
   length-=old.distance(history.getLast());
  }
 }
 List<Point> positions(Options.Shape shape,int size,int gap){
  return positions(shape,size,gap,0);
 }
 List<Point> positions(Options.Shape shape,int size,int gap,int offset){
  return positions(shape,size,gap,offset,0);
 }
 List<Point> positions(Options.Shape shape,int size,int gap,int offset,int visible){
  List<Point> out=new ArrayList<>();
  if(last==null || size<1)return out;
  double step=128.0*gap;
  if(shape==Options.Shape.CONGA){
   // Protect existing slots during toggles, never reserve space for unseen pets.
   double remaining=step+min(offset,max(0,length-min(size,visible)*step));
   Point a=last;
   for(Point b:history){
    double len=a.distance(b);
    while(len>0 && len+1e-7>=remaining && out.size()<size){
     double t=remaining/len;
     out.add(new Point((int)round(a.x+t*(b.x-a.x)),(int)round(a.y+t*(b.y-a.y))));
     remaining+=step;
    }
    remaining-=len;a=b;
    if(out.size()==size)break;
   }
   return out;
  }
  for(int i=0;i<size;i++){
   double angle=PI/2-2*PI*i/size, radius=step*max(1,size/(2*PI));
   if(shape==Options.Shape.CHAOS){
    angle=2.399963*i+motion/500.0*(i%2==0?1:-1);radius=step*sqrt(i+1);
   }
   out.add(new Point(last.x+(int)round(radius*cos(angle)),last.y+(int)round(radius*sin(angle))));
  }
  return out;
 }
}



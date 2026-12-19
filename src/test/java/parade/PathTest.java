package parade;
import java.util.*;
import java.awt.Point;
import org.junit.Test;
import static org.junit.Assert.*;
public class PathTest {
 @Test public void formations(){
  Path p=new Path();
  for(int i=0;i<=40;i++)p.move(i*128,0);
  for(int i=1;i<=20;i++)p.move(5120,i*128);
  for(Options.Shape s:Options.Shape.values())for(int gap=1;gap<=3;gap++){
   List<Point> points=p.positions(s,19,gap);
   assertEquals(19,new HashSet<>(points).size());
   assertFalse(points.contains(p.last));
   assertEquals(points,p.positions(s,19,gap));
  }
  assertEquals(new Point(5120-18*128,0),p.positions(Options.Shape.CONGA,19,2).get(18));
  p.move(0,0);
  assertTrue(p.positions(Options.Shape.CONGA,19,1).isEmpty());
 }
 @Test public void ordering(){
  List<String> list=new ArrayList<>(Arrays.asList("Zed","Bee","ace"));
  Path.sort(list,x->x,Options.Order.ALPHABETICAL,19);
  assertEquals("ace",list.get(0));
  Path.sort(list,x->x,Options.Order.REVERSE,19);
  assertEquals("Zed",list.get(0));
  Path.sort(list,x->x,Options.Order.SHUFFLE,19);
  List<String> copy=new ArrayList<>(list);
  Path.sort(list,x->x,Options.Order.SHUFFLE,19);
  assertEquals(copy,list);
 }
 @Test public void fullMenagerie(){
  Options options=new Options(){};
  assertEquals(83,options.limit());
  Path path=new Path();
  for(int k=0;k<=250;k++)path.move(k*128,0);
  for(Options.Shape s:Options.Shape.values())for(int gap=1;gap<=3;gap++)for(int n=1;n<=83;n++){
   List<Point> pts=path.positions(s,n,gap);
   assertEquals(n,pts.size());assertEquals(n,new HashSet<>(pts).size());
   assertFalse(pts.contains(path.last));
  }
 }
 @Test public void visitSelection(){
  for(Boolean own:new Boolean[]{null,true,false}){
   assertTrue(Options.Houses.ALL_HOUSES.allows(own));
   assertFalse(Options.Houses.DISABLED.allows(own));
   assertEquals(Boolean.TRUE.equals(own),Options.Houses.MY_HOUSE_ONLY.allows(own));
   assertEquals(Boolean.FALSE.equals(own),Options.Houses.OTHER_HOUSES_ONLY.allows(own));
  }
 }
}

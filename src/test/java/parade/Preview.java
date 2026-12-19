package parade;
import java.awt.*;
import javax.swing.*;
import java.util.ArrayList;
public class Preview extends JPanel {
 final Path path=new Path();
 final JComboBox<Options.Shape> shape=new JComboBox<>(Options.Shape.values());
 final JComboBox<Options.Order> order=new JComboBox<>(Options.Order.values());
 final JComboBox<Integer> gap=new JComboBox<>(new Integer[]{1,2,3});
 final JButton pause=new JButton("Pause");
 int tick;
 boolean moving=true;
 Preview(){
  setPreferredSize(new Dimension(850,630));setBackground(new Color(16,35,44));
  add(shape);add(order);add(new JLabel("Gap"){{setForeground(Color.WHITE);}});add(gap);add(pause);
  pause.addActionListener(e->{moving=!moving;pause.setText(moving?"Pause":"Resume");});
  for(int i=0;i<600;i++)advance();
 }
 void advance(){
  int k=tick++%608;
  int x=k<192?k:k<304?192:k<496?496-k:0;
  int y=k<192?0:k<304?k-192:k<496?112:608-k;
  path.move((x-96)*16,(y-56)*16);
 }
 protected void paintComponent(Graphics g){
  super.paintComponent(g);
  Graphics2D a=(Graphics2D)g;
  a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  Options.Shape mode=(Options.Shape)shape.getSelectedItem();
  int spacing=gap.getSelectedIndex()+1;
  double scale=mode==Options.Shape.CONGA?22:Math.min(24,220.0/(5*spacing));
  int cx=425,cy=318;
  a.setColor(new Color(33,55,64));
  for(int i=-90;i<=90;i++){
   int d=(int)(i*scale);a.drawLine(cx+d,48,cx+d,590);a.drawLine(0,cy+d,850,cy+d);
  }
  java.util.List<String> names=new ArrayList<>();
  for(char c='A';c<='S';c++)names.add(""+c);
  Path.sort(names,x->x,(Options.Order)order.getSelectedItem(),19);
  int i=0;
  for(Point point:path.positions(mode,19,spacing)){
   int x=cx+(int)Math.round((point.x-(mode==Options.Shape.CONGA?0:path.last.x))*scale/128);
   int y=cy-(int)Math.round((point.y-(mode==Options.Shape.CONGA?0:path.last.y))*scale/128);
   a.setColor(Color.getHSBColor(names.get(i).charAt(0)/24f,.42f,1));
   a.fillOval(x-10,y-10,20,20);a.setColor(Color.BLACK);a.drawString(names.get(i++),x-4,y+4);
  }
  if(mode==Options.Shape.CONGA){cx+=path.last.x*22/128;cy-=path.last.y*22/128;}
  a.setColor(Color.ORANGE);a.fillRoundRect(cx-10,cy-10,20,20,5,5);
  a.setColor(Color.WHITE);a.drawString("PET PARADE    /    Orange square = you     A-S = 19 sample pets     /    Offline preview",26,612);
 }
 public static void main(String[] args){
  SwingUtilities.invokeLater(()->{
   JFrame f=new JFrame("Pet Parade"); Preview p=new Preview();
   f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.add(p);f.pack();f.setLocationRelativeTo(null);f.setVisible(true);
   new Timer(30,e->{if(p.moving)p.advance();p.repaint();}).start();
  });
 }
}


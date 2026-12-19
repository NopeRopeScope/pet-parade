package parade;
import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;
public class Launch {
 @SuppressWarnings("unchecked") // RuneLite accepts a generic plugin class varargs array.
 public static void main(String[] args) throws Exception {
  ExternalPluginManager.loadBuiltin(ParadePlugin.class);
  RuneLite.main(args);
 }
}


package wayfinder;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class Wayfinder implements ClientModInitializer {
    private static Path storage(String current,String previous){
        Path dir=FabricLoader.getInstance().getConfigDir();
        return dir.resolve(java.nio.file.Files.exists(dir.resolve(previous))&&!java.nio.file.Files.exists(dir.resolve(current))?previous:current);
    }
    public static final Path FILE=storage("trailstripe.json","wayfinder-hud.json");
    public static final Path POINTS=storage("trailstripe-waypoints","wayfinder-waypoints");
    public static Settings config=Settings.read(FILE);
    public interface Bridge {
        void start();
        boolean click(Object style);
        Object settings(Object previous);
    }
    private static Bridge bridge;
    public static boolean openLink(Object style){return style!=null&&bridge!=null&&bridge.click(style);}
    public static Bridge bridge(){
        if(bridge==null)try{
            String v=FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
            bridge=(Bridge)Class.forName("wayfinder.v"+v.replace('.','_')+".Client").getConstructor().newInstance();
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot select TrailStripe client",e);}
        return bridge;
    }
    public void onInitializeClient(){bridge().start();}
}

package wayfinder;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class Server implements DedicatedServerModInitializer {
    public void onInitializeServer(){
        String version=FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
        try{
            Class.forName("wayfinder.v"+version.replace('.','_')+".Relay").getMethod("dedicated").invoke(null);
            System.out.println("[TrailStripe] Registered player, ping and waypoint sharing channels for "+version);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot start TrailStripe relay",ex);}
    }
}

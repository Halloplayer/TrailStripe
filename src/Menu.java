package wayfinder;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import java.lang.reflect.Proxy;

// Mod Menu's Minecraft Screen parameter changes namespace between 1.21 and 26.
public final class Menu implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory(){
        return (ConfigScreenFactory<?>)Proxy.newProxyInstance(ConfigScreenFactory.class.getClassLoader(),
            new Class<?>[]{ConfigScreenFactory.class},(obj,method,args)->switch(method.getName()){
                case "toString" -> "TrailStripe settings";
                case "hashCode" -> System.identityHashCode(obj);
                case "equals" -> obj==args[0];
                default -> Wayfinder.bridge().settings(args[0]);
            });
    }
}

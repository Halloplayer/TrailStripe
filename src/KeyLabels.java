package wayfinder;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;
import java.util.Locale;

/** Translate the physical binding, without changing the saved Minecraft key. */
public final class KeyLabels {
    private KeyLabels(){}
    private static boolean available=System.getProperty("os.name","").startsWith("Windows");
    interface Keyboard extends StdCallLibrary {
        Keyboard API=Native.load("user32",Keyboard.class);
        Pointer GetKeyboardLayout(int thread);
        int MapVirtualKeyExW(int code,int type,Pointer layout);
        int ToUnicodeEx(int key,int scan,byte[] state,char[] out,int size,int flags,Pointer layout);
    }
    public static long layout(){
        if(available)try{
            return Pointer.nativeValue(Keyboard.API.GetKeyboardLayout(0));
        }catch(LinkageError|RuntimeException ex){available=false;}
        return 0;
    }
    // Minecraft uses US physical key names for both GLFW and SDL.
    static int scan(String id){
        if(!id.startsWith("key.keyboard."))return 0;
        String key=id.substring(13);
        if(key.length()==1){
            int i="1234567890".indexOf(key);
            if(i>=0)return 2+i;
            i="qwertyuiop".indexOf(key);
            if(i>=0)return 16+i;
            i="asdfghjkl".indexOf(key);
            if(i>=0)return 30+i;
            i="zxcvbnm".indexOf(key);
            if(i>=0)return 44+i;
        }
        return switch(key){
            case "minus"->12;case "equal"->13;case "left.bracket"->26;case "right.bracket"->27;
            case "semicolon"->39;case "apostrophe"->40;case "grave.accent"->41;
            case "backslash"->43;case "comma"->51;case "period"->52;case "slash"->53;
            case "world.2"->86;default->0;
        };
    }
    public static String label(String id,String fallback,long layout){
        if(layout==0||!available)return fallback;
        int scan=scan(id);
        if(scan==0)return fallback;
        try{
            var handle=new Pointer(layout);
            int vk=Keyboard.API.MapVirtualKeyExW(scan,3,handle);
            if(vk==0)return fallback;
            char[] chars=new char[8];
            // Flag 4 preserves the keyboard's pending dead-key state.
            int n=Keyboard.API.ToUnicodeEx(vk,scan,new byte[256],chars,chars.length,4,handle);
            if(n!=0&&!Character.isISOControl(chars[0])){
                String text=new String(chars,0,n<0?1:n);
                if(!text.isBlank())return text.toUpperCase(Locale.ROOT);
            }
        }catch(LinkageError|RuntimeException ex){available=false;}
        return fallback;
    }
}

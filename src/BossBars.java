package wayfinder;

// Render-thread only. The GUI object identifies the current frame.
public final class BossBars {
    private static Object frame;
    private static int bottom;
    public static void begin(Object gui){frame=gui;bottom=0;}
    public static void record(Object gui,int y){
        if(gui==frame)bottom=Math.max(bottom,y+5);
    }
    public static int peek(Object gui){return gui==frame?bottom:0;}
    public static int consume(Object gui){
        int result=peek(gui);
        frame=null;
        return result;
    }
    public static int place(Settings s,Dial.Frame box,int height,float scale,int end){
        if(end<=0||s.is("bossGap","Off")||s.is("anchor","Bottom"))return box.top();
        int safe=(int)Math.ceil((end+s.n("bossGap"))/(double)scale);
        return Math.max(box.top(),Math.min(safe,height-box.height()));
    }
}

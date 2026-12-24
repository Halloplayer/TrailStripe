package wayfinder;

/** All dimensions are in Minecraft GUI units, after the user's GUI scale. */
public final class UiLayout {
    private UiLayout(){}
    public static final int ROW=16, PAGE_ROWS=6;
    public record Panel(int columns,int width,int pitch,int top,int tabs,int footer){}
    public static Panel panel(int w,int h,int rows){
        int columns=w>=466?2:1;
        int width=Math.min(columns==2?566:386,w-12);
        int pitch=Math.clamp((h-128)/rows,16,24);
        int preview=Math.min(164,h-rows*pitch-47);
        int top=Math.max(2,(h-(preview+rows*pitch+43))/2);
        int tabs=top+preview;
        return new Panel(columns,width,pitch,top,tabs,tabs+22+rows*pitch);
    }
    public record ListArea(int capacity,int footer,int top){}
    public static ListArea waypoints(int h){
        int capacity=Math.max(1,(h-90)/ROW);
        int footer=63+capacity*ROW;
        return new ListArea(capacity,footer,Math.max(2,(h-footer-19)/2));
    }
}

package wayfinder;

/** All dimensions are in Minecraft GUI units, after the user's GUI scale. */
public final class UiLayout {
    private UiLayout(){}
    public static final int ROW=16, PAGE_ROWS=6;
    public record Panel(int columns,int width,int pitch,int top,int tabs,int footer){}
    public static Panel panel(int w,int h,int rows){
        int columns=w>=466?2:1;
        int width=Math.min(columns==2?566:386,w-12);
        // Fit the controls first. Compact screens can omit the live preview.
        int pitch=Math.clamp((h-122)/rows,Math.min(17,(h-82)/rows),24);
        pitch=Math.max(14,pitch);
        int preview=Math.min(164,h-rows*pitch-47);
        int top=Math.max(2,(h-(preview+rows*pitch+43))/2);
        int tabs=top+preview;
        return new Panel(columns,width,pitch,top,tabs,tabs+22+rows*pitch);
    }
    /** Use the upper left, clear of the action bar, hotbar and upper-right toasts. */
    public static int suggestionY(Settings s,int width,int height,int bossEnd){
        int y=Math.max(8,bossEnd+7);
        if(s.on("enabled")){
            float scale=s.n("scale")/100f;
            int h=(int)(height/scale);
            var box=Dial.frame(s,(int)(width/scale),h);
            int top=BossBars.place(s,box,h,scale,bossEnd);
            int bottom=(int)Math.ceil((top+box.height())*scale);
            if(y+14>top*scale&&y-6<bottom)y=bottom+7;
        }
        return Math.clamp(y,4,Math.max(4,height-100));
    }
    public record ListArea(int capacity,int footer,int top){}
    public static ListArea waypoints(int h){
        int capacity=Math.max(1,(h-90)/ROW);
        int footer=63+capacity*ROW;
        return new ListArea(capacity,footer,Math.max(2,(h-footer-19)/2));
    }
}

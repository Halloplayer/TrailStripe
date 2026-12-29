package wayfinder;

import java.util.*;

public final class Dial {
    public interface Canvas {
        default int bossTop(Frame box){return box.top();}
        default String biome(){return "Plains";}
        default String dimensionName(){return "Overworld";}
        default boolean projected(Point p){return false;}
        default String focusDimension(){return "";}
        default String eta(){return "";}
        default int subtitleBlack(){return 0xcc000000;}
        int width();
        int height();
        void rect(int x,int y,int w,int h,int argb);
        int measure(String text);
        void text(String text,int x,int y,int argb,boolean shadow);
        void icon(Object icon,boolean player,int x,int y,int size);
    }
    public record Point(boolean player,String name,double x,double y,double z,int teamColor,Object icon,boolean following,int tint,String playerName) {
        public Point(boolean player,String name,double x,double y,double z,int teamColor,Object icon,boolean following,int tint){
            this(player,name,x,y,z,teamColor,icon,following,tint,player?name:"");
        }
        public Point(boolean player,String name,double x,double y,double z,int teamColor,Object icon){
            this(player,name,x,y,z,teamColor,icon,false,-1);
        }
    }
    record Pin(Point point,double distance,double angle,int dy) {}
    private record Label(String text,int x,int row,int width,int color){}
    static final String[] DIR={"N","NE","E","SE","S","SW","W","NW"};
    static final int[] COLORS={0x64E6D1,0xF99AD6,0x9CC8FF,0xFFD87D,0xBDC3FF,0xB6EE76,0xFFA689,0x77E0FE};
    public static double wrap(double a){return a-360*Math.floor((a+180)/360);}
    public static double bearing(double dx,double dz,double yaw){
        return dx*dx+dz*dz<.25?0:wrap(Math.toDegrees(Math.atan2(-dx,dz))-yaw);
    }
    public static int center(double pos,int scale){int w=128<<scale;return (int)Math.floor((pos+64)/w)*w+w/2-64;}
    public static String coord(double value){return value==(long)value?Long.toString((long)value):Double.toString(value);}
    public static String title(String id){
        String[] parts=id.substring(id.indexOf(':')+1).split("_");
        StringJoiner s=new StringJoiner(" ");
        for(String p:parts)if(!p.isEmpty())s.add(Character.toUpperCase(p.charAt(0))+p.substring(1));
        return s.toString();
    }
    static int limit(Settings s,String k,String unlimited){return s.is(k,unlimited)?Integer.MAX_VALUE:s.n(k);}
    public static boolean accept(Settings s,boolean self,boolean alive,boolean spectator,boolean invisible,boolean sneaking){
        return !self && alive && !spectator && !invisible && (!sneaking||!s.on("hideSneaking"))
            && !s.is("players","Off");
    }
    static boolean focused(Point p){return p.following||p.icon instanceof Waypoints.Mark m&&m.focused();}
    public static List<Point> eligiblePlayers(Settings s,List<Point> candidates,double x,double y,double z){
        int range=limit(s,"range","No Limit");
        return candidates.stream().filter(p->{
            double dx=p.x-x,dz=p.z-z,dy=s.is("playerDist","3D")?p.y-y:0;
            return p.player&&(s.focusName().equalsIgnoreCase(p.name)||dx*dx+dy*dy+dz*dz<=(double)range*range);
        }).toList();
    }
    static List<Pin> arrange(Settings s,List<Point> points,double x,double y,double z,double yaw){
        if(points.isEmpty())return List.of();
        List<Pin> pins=new ArrayList<>(points.size());
        boolean skipLooted=s.on("hideLooted");
        int markLimit=limit(s,"markRange","All"),hide=s.is("markArrival","Off")?0:s.n("markArrival");
        double halfSpan=s.is("edge","Hide")?s.n("span")/2.0:180;
        String priority=s.get("overlap");
        for(var p:points){
            boolean custom=p.icon instanceof Waypoints.Mark;
            double dx=p.x-x,dz=p.z-z,dy=p.player||custom&&((Waypoints.Mark)p.icon).y()!=null?p.y-y:0;
            if(custom&&Math.floor(p.x)==Math.floor(x)&&Math.floor(p.z)==Math.floor(z)){dx=0;dz=0;}
            double d=p.icon instanceof Waypoints.Mark mark?mark.distance(x,y,z):
                Math.sqrt(dx*dx+dz*dz+(p.player&&s.is("playerDist","3D")?dy*dy:0));
            if(!custom&&(p.player?(s.is("players","Off")||!p.following&&d>limit(s,"range","No Limit")):
                (s.is("source","Off")||d>limit(s,"mapRange","All")||(!s.is("arrival","Off")&&d<s.n("arrival")))))continue;
            if(custom&&!focused(p)&&(d>markLimit||d<hide||skipLooted&&((Waypoints.Mark)p.icon).looted()))continue;
            double a=bearing(dx,dz,yaw);
            if(!Double.isFinite(a)||!Double.isFinite(d)||!focused(p)&&Math.abs(a)>halfSpan)continue;
            pins.add(new Pin(p,d,a,(int)Math.round(dy)));
        }
        // Group anchors and sibling order must not depend on focus.
        boolean single=s.is("groupMode","Off");
        if(pins.size()>1)pins.sort(Comparator.comparingInt((Pin p)->single&&focused(p.point)?-1:priority.equals("Nearest")?0:
                priority.equals(p.point.player?"Players":p.point.icon instanceof Waypoints.Mark?"Waypoints":"Maps")?0:1)
            .thenComparingDouble(Pin::distance));
        return pins;
    }
    private final Settings s;
    private final Canvas g;
    private final int w,c,left,fg,north,accent,back,span;
    private final boolean preview;
    private int top,rail;
    public record Frame(int width,int center,int top,int height){}
    public static Frame frame(Settings s,int width,int height){
        int w=Math.min(width-12,s.is("width","Full")?width-12:s.n("width"))/2*2;
        int anchor=switch(s.get("align")){case "Left"->w/2+6;case "Right"->width-w/2-6;default->width/2;};
        int c=Math.clamp(anchor+s.n("offset"),w/2+6,width-w/2-6);

        return frame(s,height,w,c,0);
    }
    private static Frame frame(Settings s,int height,int w,int c,int extra){
        int h=33+Math.max(9,s.n("size"))+Math.max(s.on("focusLabel")?1:0,s.n("rows"))*12+extra;
        int top=Math.clamp(s.is("anchor","Top")?s.n("margin"):height-62-s.n("margin")-h,1,Math.max(1,height-h));
        return new Frame(w,c,top,h);
    }
    public static int diameter(Settings s,double distance){
        int max=s.n("size"),min=Math.min(max,s.n("minSize"));
        return s.is("shrink","Off")?max:max-(int)Math.round((max-min)*Math.min(1,distance/s.n("shrink")));
    }
    private Dial(Settings s,Canvas g,int previewY){
        this.s=s;this.g=g;this.preview=previewY>=0;
        var frame=frame(s,g.width(),g.height());
        w=frame.width;c=frame.center;left=c-w/2;
        top=previewY;
        fg=s.rgb("text",1);north=s.on("north")?s.rgb("red",2):fg;accent=s.rgb("accent",3);
        back=switch(s.get("background")){
            case "Subtitle black"->g.subtitleBlack();
            case "Off"->0;
            default->(s.n("opacity")*255/100<<24)|(s.rgb("panel",0)&0xffffff);
        };
        span=s.n("span");
    }
    public static void render(Settings s,Canvas canvas,double x,double y,double z,double yaw,List<Point> points,int previewY){
        render(s,canvas,x,y,z,yaw,points,previewY,null,0);
    }
    public static void render(Settings s,Canvas canvas,double x,double y,double z,double yaw,List<Point> points,int previewY,Look look,long now){
        if(canvas.width()<80)return;
        double facing=yaw;
        Dial d=new Dial(s,canvas,previewY);
        if(s.is("orientation","North"))yaw=-180;
        d.compass(yaw,(int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z));
        d.pins(arrange(s,points,x,y,z,yaw),previewY<0?look:null,wrap(facing-yaw),now);
    }
    void box(int x,int y,int width,int height){if((back>>>24)!=0)g.rect(x,y,width,height,back);}
    void centerText(String t,int x,int y,int color){g.text(t,x-g.measure(t)/2,y,color,s.on("shadow"));}
    void compass(double yaw,int x,int y,int z){
        double head=(yaw%360+540)%360;
        String face=DIR[(int)Math.round(head/45)%8];
        int deg=(int)Math.round(s.is("bearing","Game yaw")?wrap(yaw):head)%360;
        String value=deg+"°";
        String h=switch(s.get("heading")){case "Both"->face+" "+value;case "Degrees"->value;case "Direction"->face;default->"";};
        header(h,x,y,z);
        box(left,rail,w,17);
        int step=s.is("ticks","Off")?0:s.n("ticks");
        int labels=s.is("directions","4 points")?90:45;
        if(w*labels/span<25)labels=90;
        for(int i=0;i<360;i+=5){
            double delta=wrap(i-head);
            if(Math.abs(delta)>span/2.0)continue;
            int pos=c+(int)Math.round(delta*(w-12)/span);
            int color=i==0?north:fg;
            if(step!=0&&i%step==0){
                int ht=i%45==0?5:i%15==0?3:2;
                g.rect(pos,rail+16-ht,1,ht,i%45==0?color:(color&0xffffff)|0x99000000);
            }
            if(!s.is("directions","Off")&&i%labels==0){
                String t=s.is("directions","Degrees")?(int)(s.is("bearing","Game yaw")?wrap(i-180):i)+"°":DIR[i/45];
                if(Math.abs(pos-c)+g.measure(t)/2<w/2)centerText(t,pos,rail+2,color);
            }
        }
        if(s.on("line"))g.rect(left,rail+16,w,1,(fg&0xffffff)|0x99000000);
        switch(s.get("pointer")){
            case "Wedge"->{for(int i=0;i<4;i++)g.rect(c-i,rail+14+i,i*2+1,1,accent);}
            case "Line"->g.rect(c,rail+9,1,9,accent);
            case "Cross"->{g.rect(c-3,rail+14,7,1,accent);g.rect(c,rail+11,1,7,accent);}
        }
    }
    String label(Pin pin){
        if(g.projected(pin.point))return pin.point.name;
        boolean player=pin.point.player;
        boolean custom=pin.point.icon instanceof Waypoints.Mark;
        String mode=pin.point.following&&s.on("focusLabel")?"Both":custom?(focused(pin.point)&&s.on("focusLabel")?"Both":s.get("markLabel")):s.get(player?"playerLabel":"mapLabel");
        String d=Math.round(pin.distance)+"m";
        String t=switch(mode){
            case "Off"->"";
            case "Both"->pin.point.name+" "+d;
            case "Distance"->d;
            case "XZ"->coord(pin.point.x)+", "+coord(pin.point.z);
            default->pin.point.name;
        };
        if(custom&&!t.isEmpty()&&Math.abs(pin.dy)>=3)t+=" "+(pin.dy>0?"↑":"↓")+Math.abs(pin.dy);
        if(player&&!t.isEmpty()&&Math.abs(pin.dy)>=s.n("threshold")&&!s.is("vertical","Off"))
            t+=" "+(pin.dy>0?"↑":"↓")+(s.is("vertical","Blocks")?Math.abs(pin.dy):"");
        if(!preview&&focused(pin.point)&&s.on("eta")&&!t.isEmpty()&&!g.eta().isEmpty()){
            String extra=" · ETA "+g.eta();
            if(t.startsWith(pin.point.name)&&g.measure(t.substring(pin.point.name.length())+extra)+18<=w-4)t+=extra;
        }
        return t;
    }
    int color(Point p){
        if(p.icon instanceof Waypoints.Mark mark)return 0xff000000|mark.rgb();
        if(p.tint>=0)return 0xff000000|p.tint;
        if(!p.player)return s.rgb("destination",5);
        if(s.is("playerTint","Name"))return 0xff000000|COLORS[Math.floorMod(p.name.hashCode(),COLORS.length)];
        if(s.is("playerTint","Team")&&p.teamColor>=0)return 0xff000000|p.teamColor;
        return s.rgb("person",4);
    }
    private void symbol(Point p,int x,int mid,int size,boolean tracking){
            boolean selected=focused(p);
            int color=color(p),y=mid-size/2;
            if(p.following)g.rect(x-size/2-2,y-2,size+4,size+4,accent);
            String shape=s.get(p.player?"playerIcon":"mapIcon");
            if(p.icon instanceof Waypoints.Mark mark){
                int diameter=Math.max(9,size);
                g.rect(x-diameter/2-1,mid-diameter/2-1,diameter+2,diameter+2,0xb5151720);
                if(selected){
                    g.rect(x-diameter/2-2,mid-diameter/2-2,diameter+4,diameter+4,accent);
                    g.rect(x-diameter/2-1,mid-diameter/2-1,diameter+2,diameter+2,0xff151720);
                }
                Waypoints.paintMark(g,x-diameter/2,mid-diameter/2,diameter,mark,color);
            }else if(p.icon!=null&&(shape.equals("Head")||shape.equals("Sprite"))){
                if(p.player)g.rect(x-size/2-1,y-1,size+2,size+2,color);
                g.icon(p.icon,p.player,x-size/2,y,size);
            }else if(shape.equals("Square"))g.rect(x-size/2,y,size,size,color);
            else if(shape.equals("Initial"))centerText(p.name.isEmpty()?"?":p.name.substring(0,1),x,mid-4,color);
            else {
                int r=size/2;
                for(int i=1-r;i<r;i++){int a=r-1-Math.abs(i);g.rect(x-a,mid+i,2*a+1,1,color);}
                g.rect(x-1,mid-1,3,3,0xff14212b);
            }
            if(tracking&&!selected&&s.is("focusMode","Dim")){
                g.rect(x-size/2-1,mid-size/2-1,size+2,size+2,0x77101520);
            }
    }
    private static final class Group {
        final int x,r;
        int stripLeft,stripRight;
        Pin selected;
        int selectedX;
        boolean selectedDrawn;
        final List<Pin> members=new ArrayList<>();
        Group(int x,int r){this.x=x;this.r=r;stripLeft=x-r;stripRight=x+r;}
        Pin lead(){return members.getFirst();}
    }
    // Per-session dwell state. Never retain player skins or world objects between frames.
    public static final class Look {
        private String name;
        private boolean player,open;
        private long since,last,closing;
        private int maxRows;
        public record Hit(String playerName,Waypoints.Mark mark){}
        private Hit hit;
        private long frameTime;
        public Hit hovered(long now){
            return now>=frameTime&&now-frameTime<=250_000_000L?hit:null;
        }
        private void resetDwell(){name=null;open=false;closing=0;}
        public void clear(){resetDwell();hit=null;}
        private void record(Point point){
            hit=new Hit(point.playerName,point.icon instanceof Waypoints.Mark m?m:null);
        }
        private Group choose(List<Group> groups,Settings s,double turn,long now,int center,double pixelsPerDegree){
            if(now-last>500_000_000L)resetDwell();
            last=now;
            Group best=null,previous=null;
            Point target=null;
            double tolerance=s.n("lookAngle"),nearest=Double.MAX_VALUE;
            for(var group:groups){
                if(group.members.size()<2)continue;
                double aim=center+turn*pixelsPerDegree;
                double gap=Double.MAX_VALUE;
                boolean same=false;
                Point member=null;
                for(var pin:group.members){
                    if(Math.abs(pin.angle)>s.n("span")/2.0)continue;
                    if(member==null)member=pin.point;
                    if(pin.point.player==player&&pin.point.name.equals(name))same=true;
                    gap=Math.min(gap,Math.abs(wrap(pin.angle-turn)));
                }
                if(member==null)continue;
                // The strip displaces icons from their true bearings. Use the same
                // occupied interval as rendering, including gaps between siblings.
                boolean inside=aim>=group.stripLeft&&aim<=group.stripRight;
                if(same)previous=group;
                if(inside||gap<=tolerance+(same&&open?2:0)&&gap<nearest){
                    nearest=inside?-1:gap;
                    best=group;target=member;
                }
            }
            maxRows=s.n("groupRows");
            if(open&&previous!=null&&best!=previous&&nearest>=0){
                if(closing==0)closing=now;
                long left=120_000_000L-(now-closing);
                if(left>0){
                    maxRows=(int)Math.ceil(Math.min(maxRows,previous.members.size())*left/120_000_000.0);
                    return previous;
                }
            }
            closing=0;
            if(best==null){resetDwell();return null;}
            if(best!=previous){
                name=target.name;player=target.player;since=now;open=false;
            }
            if(now-since>=s.n("lookDelay")*1_000_000L)open=true;
            return open?best:null;
        }
    }
    private void groupedIcon(Group group,Pin pin,int x,int mid,int size,boolean tracking,Look look,double aim){
        if(group.selected==pin){group.selectedX=x;group.selectedDrawn=true;}
        else if(tracking&&s.is("focusMode","Solo"))return;
        symbol(pin.point,x,mid,size,tracking);
        if(look!=null&&group.members.size()>1&&Math.abs(pin.angle)<=span/2.0
                &&Math.abs(aim-x)<=(Math.max(9,size)+1)/2+1){
            look.record(pin.point);
            if(pin.point.player||pin.point.icon instanceof Waypoints.Mark)
                g.rect(x-3,mid+Math.max(9,s.n("size"))/2+2,7,1,accent);
        }
    }
    private void strip(Group group,int lo,int hi,int mid,int base,boolean tracking,Look look,double aim){
        int step=Math.max(9,base)+5;
        int n=Math.min(group.members.size(),s.n("stripIcons"));
        int a=group.x-step,b=group.x+step;
        int i=1;
        while(i<n){
            boolean right=b+step/2<=hi, leftFree=a-step/2>=lo;
            if(!leftFree&&!right)break;
            int x;
            if(right&&(!leftFree||b-group.x<=group.x-a)){x=b;b+=step;}
            else{x=a;a-=step;}
            var pin=group.members.get(i++);
            int size=diameter(s,pin.distance);
            int radius=(Math.max(9,size)+1)/2;
            group.stripLeft=Math.min(group.stripLeft,x-radius);
            group.stripRight=Math.max(group.stripRight,x+radius);
            groupedIcon(group,pin,x,mid,size,tracking,look,aim);
        }
        if(i<group.members.size()&&!(tracking&&s.is("focusMode","Solo"))){
            int x=b-step/2+1;
            if(x+5>hi)x=a+step/2-5;
            if(x<lo||x<group.x&&x+5>group.x-group.r-2){x=group.x-2;mid+=Math.max(base,9)/2+1;}
            for(int j=0;j<3;j++)g.rect(x+2*j,mid,1,1,fg);
        }
    }
    private int[] details(Group group,int y,int count,boolean tracking){
        int width=0;
        var lines=new ArrayList<String>();
        for(int i=0;i<count;i++){
            var pin=group.members.get(i);
            String name=pin.point.name, suffix=g.projected(pin.point)?"":" "+Math.round(pin.distance)+"m";
            if(focused(pin.point)&&s.on("eta")&&!g.eta().isEmpty())suffix+=" · ETA "+g.eta();
            if(i==count-1&&count<group.members.size())suffix+=" …";
            int end=name.length();
            while(end>0&&g.measure(name.substring(0,end)+(end<name.length()?"…":"")+suffix)>w-21)
                end=name.offsetByCodePoints(end,-1);
            String line=name.substring(0,end)+(end<name.length()?"…":"")+suffix;
            if(g.measure(line)>w-21)line="…";
            lines.add(line);width=Math.max(width,g.measure(line)+21);
        }
        int x=Math.clamp(group.x-width/2,left,left+w-width);
        for(int i=0;i<count;i++){
            var p=group.members.get(i).point;
            int ty=y+14*i;
            box(x,ty,width,14);
            symbol(p,x+7,ty+6,9,tracking);
            g.text(lines.get(i),x+16,ty+3,color(p),s.on("shadow"));
        }
        return new int[]{x,x+width};
    }
    void pins(List<Pin> pins,Look look,double turn,long now){
        if(pins.isEmpty()){if(look!=null)look.clear();return;}
        int base=s.n("size"), rows=preview?Math.min(1,s.n("rows")):s.n("rows");
        int startY=rail+19;
        List<Group> groups=new ArrayList<>();
        boolean cluster=!s.is("groupMode","Off");
        List<Label> labels=new ArrayList<>();
        int players=0,maps=0;
        boolean tracking=false;
        for(var pin:pins)if(focused(pin.point)){tracking=true;break;}
        boolean solo=tracking&&s.is("focusMode","Solo");
        double aim=c+turn*(w-12)/span;
        Group focusedGroup=null;
        for(Pin pin:pins){
            var p=pin.point;
            boolean selected=focused(p);
            if(!cluster&&solo&&!selected)continue;
            boolean custom=p.icon instanceof Waypoints.Mark;
            if(!selected&&!custom&&(p.player?players>=s.n("playerLimit"):maps>=s.n("mapLimit")))continue;
            int size=Math.max(diameter(s,pin.distance),9);
            int edge=w/2-size/2-7;
            int x=c+(int)Math.round(Math.clamp(pin.angle*(w-12)/span,-edge,edge));
            Group clash=null;
            int nearest=Integer.MAX_VALUE;
            for(var other:groups){
                int gap=Math.abs(x-other.x);
                if(gap<other.r+(size+1)/2+4&&gap<nearest){clash=other;nearest=gap;}
            }
            if(clash==null){clash=new Group(x,(size+1)/2);groups.add(clash);}
            else if(!cluster)continue;
            if(p.player)players++;else if(!custom)maps++;
            clash.members.add(pin);
            if(selected){clash.selected=pin;focusedGroup=clash;}
        }
        // Keep the true bearing of the priority marker. Order its neighbors consistently
        // within the same distance band even when two players trade places.
        for(var group:groups)if(group.members.size()>2&&!s.is("overlap","Nearest")){
            String priority=s.get("overlap");
            double lead=group.lead().distance;
            group.members.subList(1,group.members.size()).sort(Comparator
                .comparingDouble((Pin pin)->Math.abs(pin.distance-lead)<=64?-1:Math.floor(pin.distance/64))
                .thenComparingInt(pin->priority.equals(pin.point.player?"Players":pin.point.icon instanceof Waypoints.Mark?"Waypoints":"Maps")?0:1)
                .thenComparing(pin->pin.point.name).thenComparingDouble(Pin::distance));
        }
        Group expanded=null;
        if(look!=null){
            look.hit=null;look.frameTime=now;
            if(!s.is("groupMode","Smart")||solo)look.clear();
        }
        for(var group:groups)if(group.members.size()>1){
                int x=group.x;
                int lo=left,hi=left+w;
                for(var other:groups){
                    if(other.x<x)lo=Math.max(lo,Math.max((x+other.x+1)/2,other.x+other.r+7));
                    if(other.x>x)hi=Math.min(hi,Math.min((x+other.x)/2,other.x-other.r-7));
                }
                strip(group,lo,hi,startY+base/2,base,tracking,look,aim);
            }
        if(look!=null&&s.is("groupMode","Smart")&&!solo){
            expanded=look.choose(groups,s,turn,now,c,(w-12)/(double)span);
        }
        // Give the focused label first choice of space without changing icon slots.
        if(focusedGroup!=null&&groups.getFirst()!=focusedGroup){
            groups.remove(focusedGroup);groups.addFirst(focusedGroup);
        }
        int listY=startY+Math.max(base,9)+3, count=0;
        if(tracking&&expanded!=null&&expanded!=focusedGroup)listY+=12;
        if(expanded!=null){
            int bottom=g.height()-(s.is("anchor","Bottom")?62:0);
            int below=(bottom-listY)/14,above=(top-2)/14;
            int needed=Math.min(look.maxRows,expanded.members.size());
            boolean up=below<needed&&above>below;
            count=Math.min(needed,up?above:below);
            if(count<2)expanded=null;
            else if(up)listY=top-2-count*14;
        }
        for(var group:groups){
            if(solo&&group.selected==null)continue;
            var pin=group.lead();
            if(solo&&!group.selectedDrawn)pin=group.selected;
            var p=pin.point;
            boolean selected=focused(p),custom=p.icon instanceof Waypoints.Mark;
            int color=color(p),x=group.x;
            int size=diameter(s,pin.distance);
            int mid=startY+base/2;
            if(Math.abs(pin.angle)>span/2.0 && (selected||s.is("edge","Arrows"))){
                int sign=x<c?-1:1;
                for(int i=0;i<4;i++)g.rect(x+sign*(size/2+3+i),mid-3+i,1,7-2*i,color);
            }
            groupedIcon(group,pin,x,mid,size,tracking,look,aim);
            if(expanded==group&&(group.selected==null||group.members.indexOf(group.selected)<count))continue;
            if(group.selected!=null){
                pin=group.selected;p=pin.point;selected=true;
                custom=p.icon instanceof Waypoints.Mark;color=color(p);
                if(group.selectedDrawn)x=group.selectedX;
            }
            if(tracking&&!selected&&s.is("focusMode","Dim"))color=(color&0xffffff)|0x99000000;
            int limit=selected&&s.on("focusLabel")?Math.max(1,rows):rows;
            if(limit==0)continue;
            String t=label(pin);
            if(t.isEmpty())continue;
            if((custom||p.following)&&t.startsWith(p.name)&&g.measure(t)>w-4){
                String suffix=t.substring(p.name.length());
                String shortName=p.name;
                while(shortName.length()>1&&g.measure(shortName+"…"+suffix)>w-4)
                    shortName=shortName.substring(0,shortName.offsetByCodePoints(shortName.length(),-1));
                t=shortName+"…"+suffix;
            }
            int width=g.measure(t);
            if(width>w-4)continue;
            int lx=Math.clamp(x-width/2,left+2,left+w-width-2);
            for(int row=0;row<limit;row++){
                boolean clear=true;
                for(Label l:labels)if(l.row==row&&lx<l.x+l.width+7&&lx+width+7>l.x){clear=false;break;}
                if(clear){labels.add(new Label(t,lx,row,width,color));break;}
            }
        }
        var bounds=expanded==null?null:details(expanded,listY,count,tracking);
        for(Label l:labels){
            int ty=startY+Math.max(base,9)+3+l.row*12;
            if(bounds!=null&&ty+10>listY&&ty-1<listY+count*14&&l.x-3<bounds[1]&&l.x+l.width+3>bounds[0])continue;
            if(ty+10>g.height()-(s.is("anchor","Bottom")?62:0))continue;
            if(s.on("labelBack"))box(l.x-2,ty-1,l.width+4,11);
            g.text(l.text,l.x,ty,l.color,s.on("shadow"));
        }
    }
    private static String join(String a,String b){
        return a.isEmpty()?b:b.isEmpty()?a:a+"  ·  "+b;
    }
    private int tabWidth(String text){return text.isEmpty()?0:g.measure(text)+10;}
    private void tab(String text,int y,boolean right){
        if(text.isEmpty())return;
        int end=text.length();
        while(end>0&&g.measure(text)+2>w){
            end=text.offsetByCodePoints(end,-1);
            text=text.substring(0,end)+"…";
        }
        int width=Math.min(w,tabWidth(text));
        if(g.measure(text)>width)return;
        int x=right?left+w-width:left;
        box(x,y,width,11);
        g.text(text,x+(width-g.measure(text))/2,y+2,fg,s.on("shadow"));
    }
    private void header(String h,int x,int y,int z){
        String biome=s.on("biome")?(preview?"Plains":g.biome()):"";
        String dim=s.on("dimInfo")?(preview?"Overworld":g.dimensionName()):"";
        String xyz=s.is("coords","Off")?"":x+(s.is("coords","XYZ")?", "+y:"")+", "+z;
        String chunk=s.on("chunkInfo")?"Chunk "+(x>>4)+", "+(z>>4):"";
        String a=join(biome,dim),b=join(xyz,chunk);
        if(!preview&&!g.focusDimension().isEmpty())a=join(g.focusDimension(),a);
        boolean swapped=s.is("infoLayout","Swapped");
        if(swapped){String temp=a;a=b;b=temp;}
        // Reserve a stable center slot even while turning through single-digit bearings.
        int hw=h.isEmpty()?0:g.measure(h)/2+5;
        int side=w/2-Math.max(hw,27)-2;
        boolean inline=h.isEmpty()?tabWidth(a)+tabWidth(b)<=w:Math.max(tabWidth(a),tabWidth(b))<=side;
        if(s.is("infoLayout","Own row")&&!h.isEmpty()&&(!a.isEmpty()||!b.isEmpty()))inline=false;
        boolean split=!inline&&tabWidth(a)+tabWidth(b)>w;
        List<String> lines=null;
        int leftRows=0;
        int rows=h.isEmpty()?0:1;
        if(split){
            lines=new ArrayList<>(4);
            addRows(lines,biome,dim);
            leftRows=lines.size();
            if(tabWidth(xyz)>w)xyz=xyz.replace(", "," ");
            addRows(lines,xyz,chunk);
            rows+=lines.size();
        }else if(!inline||h.isEmpty()&&(!a.isEmpty()||!b.isEmpty()))rows++;
        if(!preview)top=g.bossTop(frame(s,g.height(),w,c,Math.max(0,rows-1)*11));
        rail=top+rows*11;
        if(!h.isEmpty()){
            box(c-hw,rail-11,2*hw,11);
            centerText(h,c,rail-9,accent);
        }
        if(!split){
            tab(a,top,false);tab(b,top,true);
        }else{
            for(int i=0;i<lines.size();i++){
                String t=lines.get(i);
                tab(t,top+i*11,(i>=leftRows)!=swapped);
            }
        }
    }
    private void addRows(List<String> lines,String first,String second){
        String both=join(first,second);
        if(both.isEmpty())return;
        if(tabWidth(both)<=w)lines.add(both);
        else{
            if(!first.isEmpty())lines.add(first);
            if(!second.isEmpty())lines.add(second);
        }
    }
}

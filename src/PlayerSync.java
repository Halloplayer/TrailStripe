package wayfinder;

import java.util.*;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;

/** The server supplies player positions. Explicit block targets and live waypoints travel separately. */
public final class PlayerSync {
    private PlayerSync(){}
    public static final int LIMIT=256;
    public record Audience(String mode,Set<String> names){
        public Audience{
            if(!Set.of("Everyone","Team","Friends","Nobody").contains(mode))throw new IllegalArgumentException("Unknown audience");
            names=Set.copyOf(names);
        }
        public boolean allows(String viewer,boolean allied){
            return switch(mode){
                case "Everyone"->true;
                case "Team"->allied;
                case "Friends"->names.contains(viewer.toLowerCase(Locale.ROOT));
                default->false;
            };
        }
        public void write(ByteBuf buf){
            put(buf,mode,12);put(buf,mode.equals("Friends")?String.join(",",names):"",1024);
        }
        public static Audience read(ByteBuf buf){
            String mode=get(buf,12),list=get(buf,1024);
            var names=new HashSet<String>();
            if(!list.isEmpty())for(String name:list.split(",")){
                if(!name.matches("[a-z0-9_]{1,16}"))throw new IllegalArgumentException("Invalid friend");
                names.add(name);
            }
            return new Audience(mode,names);
        }
    }
    public record Distant(UUID id,String name,double px,double py,double pz,int color,
                          boolean alive,boolean spectator,boolean invisible,boolean sneaking,boolean team){}
    public record Frame(String dimension,List<Distant> entries){
        public Frame{entries=List.copyOf(entries);}
        public void write(ByteBuf buf){
            if(entries.size()>LIMIT)throw new IllegalArgumentException("Too many markers");
            put(buf,dimension,512);
            buf.writeShort(entries.size());
            for(var p:entries){
                buf.writeLong(p.id.getMostSignificantBits()).writeLong(p.id.getLeastSignificantBits());
                put(buf,p.name,128);
                buf.writeDouble(p.px).writeDouble(p.py).writeDouble(p.pz).writeInt(p.color);
                buf.writeBoolean(p.sneaking).writeBoolean(p.team);
            }
        }
        public static Frame read(ByteBuf buf){
            String dim=get(buf,512);
            int count=buf.readUnsignedShort();
            if(count>LIMIT)throw new IllegalArgumentException("Too many markers");
            var list=new ArrayList<Distant>(count);
            for(int i=0;i<count;i++){
                var id=new UUID(buf.readLong(),buf.readLong());
                String name=get(buf,128);
                double x=buf.readDouble(),y=buf.readDouble(),z=buf.readDouble();
                int color=buf.readInt();
                boolean crouch=buf.readBoolean(),team=buf.readBoolean();
                if(Double.isFinite(x+y+z)&&Math.abs(x)<=30000000&&Math.abs(z)<=30000000&&Math.abs(y)<=30000000)
                    list.add(new Distant(id,name,x,y,z,color,true,false,false,crouch,team));
            }
            return new Frame(dim,list);
        }
    }
    public static void put(ByteBuf buf,String s,int max){
        byte[] bytes=s.getBytes(StandardCharsets.UTF_8);
        if(bytes.length>max)throw new IllegalArgumentException("Marker text too long");
        buf.writeShort(bytes.length).writeBytes(bytes);
    }
    public static String get(ByteBuf buf,int max){
        int n=buf.readUnsignedShort();
        if(n>max)throw new IllegalArgumentException("Marker text too long");
        return buf.readCharSequence(n,StandardCharsets.UTF_8).toString();
    }
    /** A transient block target, independent of chat and saved waypoints. */
    public record Target(String dimension,int bx,int by,int bz){
        public boolean valid(){
            return Math.abs((long)bx)<=30000000&&Math.abs((long)bz)<=30000000&&Math.abs((long)by)<=30000000;
        }
        public boolean inReach(double x,double y,double z){
            double dx=bx+.5-x,dy=by+.5-y,dz=bz+.5-z;
            return valid()&&dx*dx+dy*dy+dz*dz<=264*264;
        }
        public void write(ByteBuf buf){
            put(buf,dimension,512);
            buf.writeInt(bx).writeInt(by).writeInt(bz);
        }
        public static Target read(ByteBuf buf){
            return new Target(get(buf,512),buf.readInt(),buf.readInt(),buf.readInt());
        }
    }
    public static Navigation.Share parseLive(String text,String dimension){
        try{
            var share=Navigation.Share.parseText(text);
            return dimension.equals(share.dimension())&&text.equals(share.text())?share:null;
        }catch(IllegalArgumentException ex){return null;}
    }
    public static final class LivePoints {
        private record Entry(Dial.Point point,long when){}
        private final Map<UUID,Entry> marks=new LinkedHashMap<>();
        public void clear(){marks.clear();}
        public void update(UUID sender,String text,String dimension,long now){
            if(text.isEmpty()){marks.remove(sender);return;}
            var share=parseLive(text,dimension);
            if(share==null||marks.size()>=LIMIT&&!marks.containsKey(sender))return;
            var point=share.mark().point();
            marks.put(sender,new Entry(new Dial.Point(false,"↗ "+point.name(),point.x(),point.y(),point.z(),-1,point.icon()),now));
        }
        public void append(List<Dial.Point> out,long now){
            if(marks.isEmpty())return;
            marks.values().removeIf(entry->now-entry.when()>=8_000_000_000L);
            for(var entry:marks.values())out.add(entry.point());
        }
    }
    public record Received(Object level,Frame frame,long when){
        public boolean current(Object world,long now){return level==world&&now-when<3_000_000_000L;}
    }
}

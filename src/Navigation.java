package wayfinder;

import java.util.*;
import static wayfinder.Waypoints.*;

public final class Navigation {
    // Enclose the client chunk cache (including its border) and the full build height.
    public static double pickReach(int chunks,int height){
        double side=(Math.max(2,chunks)+5.0)*16;
        return Math.sqrt(2*side*side+(double)height*height);
    }
    private Navigation(){}
    public static final List<String> GROUPS=List.of("Bases","Farms","Villages","Portals");
    public record Share(String dimension,Mark mark){
        public Share{
            if(!dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||dimension.length()>96)
                throw new IllegalArgumentException("Invalid dimension");
            if(mark.name().contains("§")||mark.name().codePoints().anyMatch(c->Character.getType(c)==Character.FORMAT))
                throw new IllegalArgumentException("Remove formatting from the waypoint name");
        }
        // The name is last so separators in user names cannot change other fields.
        public String text(){
            var art=mark.art()!=null?mark.art():artwork(mark.icon());
            return (art==null?"":art.code()+" ")+"[TS1] "+dimension+" | "+mark.x()+", "+(mark.y()==null?"~":mark.y())+", "+mark.z()
                +" | "+hex(mark.rgb())+" | "+ICONS[localId(mark.icon())?1:mark.icon()]+" | "+mark.name();
        }
        public static Share parseText(String text){
            if(text==null||text.length()>512||text.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Paste one TrailStripe waypoint");
            int prefix=text.indexOf("[TS1] ");
            if(prefix<0)throw new IllegalArgumentException("Missing [TS1] waypoint");
            String[] fields=text.substring(prefix+6).strip().split(" [|] ",5);
            if(fields.length!=5)throw new IllegalArgumentException("Incomplete waypoint");
            var xyz=fields[1].split(",",-1);
            if(xyz.length!=3||xyz[1].isBlank())throw new IllegalArgumentException("Invalid coordinates");
            int start=text.lastIndexOf("[TSI1:",prefix);
            var art=start<0?null:Artwork.parse(text.substring(start,prefix).strip());
            if(art!=null&&!fields[3].equals("Flag"))throw new IllegalArgumentException("Invalid icon fallback");
            return new Share(fields[0],create(fields[4],xyz[0],xyz[1].strip().equals("~")?"":xyz[1],
                    xyz[2],fields[2],Arrays.asList(ICONS).indexOf(fields[3]),true).withArt(art));
        }
    }
    public static final class Bundle {
        public static String export(String dimension,String group,List<Mark> marks){
            if(group.isBlank()||group.contains("\n"))throw new IllegalArgumentException("Select a named group");
            StringBuilder out=new StringBuilder("[TSG1] ").append(group);
            int count=0;
            for(var m:marks)if(m.visible()&&m.group().equalsIgnoreCase(group)&&m.deathTime()==0){
                if(++count>128)throw new IllegalArgumentException("Group exceeds 128 locations");
                out.append('\n').append(new Share(dimension,m).text());
            }
            if(count==0)throw new IllegalArgumentException("No visible locations to share");
            return out.toString();
        }
        public static List<Mark> preview(String text,String dimension){
            if(text==null||text.length()>65536||!text.startsWith("[TSG1] "))throw new IllegalArgumentException("Copy a TrailStripe group first");
            String[] lines=text.strip().split("\\R",130);
            String group=lines[0].substring(7).strip();
            if(group.isEmpty()||group.codePoints().anyMatch(c->Character.getType(c)==Character.FORMAT)||lines.length<2||lines.length>129)throw new IllegalArgumentException("Invalid group size or name");
            var out=new ArrayList<Mark>();
            for(int i=1;i<lines.length;i++){
                if(!lines[i].startsWith("[TS1] ")&&!lines[i].startsWith("[TSI1:"))throw new IllegalArgumentException("Invalid group entry");
                var share=Share.parseText(lines[i]);
                if(!share.dimension().equals(dimension))throw new IllegalArgumentException("Open the matching dimension first");
                out.add(share.mark().grouped(group));
            }
            return List.copyOf(out);
        }
    }
    public static final class Pings {
        // Receive legacy 1.10.4/5 links only. New pings never use chat.
        public boolean receive(Share share,String dim,int seconds,long now){
            var m=share.mark();
            if(!share.dimension().equals(dim)||m.y()==null||!m.name().equals("Ping")||m.icon()!=2||m.rgb()!=0x56e7b8)return false;
            put(m.x(),m.y(),m.z(),seconds,now);
            return true;
        }
        private record Ping(Dial.Point point,long end){}
        private final List<Ping> active=new ArrayList<>();
        public void put(int x,int y,int z,int seconds,long now){
            put(x,y,z,seconds,now,null);
        }
        public void put(int x,int y,int z,int seconds,long now,Settings s){
            int rgb=s==null||s.is("pingColor","Mint")?0x56e7b8:Settings.RGB[Arrays.asList(Settings.SWATCHES).indexOf(s.get("pingColor"))];
            int symbol=s==null?2:Arrays.asList(ICONS).indexOf(s.get("pingIcon"));
            var mark=new Mark("Ping",x,y,z,rgb,symbol,true);
            active.removeIf(p->p.point.icon() instanceof Mark old&&old.x()==x&&old.y()==y&&old.z()==z);
            if(active.size()>=8)active.remove(0);
            active.add(new Ping(mark.point(),now+seconds*1_000_000_000L));
        }
        public void clear(){active.clear();}
        public void append(List<Dial.Point> out,long now){
            active.removeIf(p->now-p.end>=0);
            for(var p:active)out.add(p.point);
        }
    }
}

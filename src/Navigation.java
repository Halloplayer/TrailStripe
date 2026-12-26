package wayfinder;

import java.util.*;
import static wayfinder.Waypoints.*;

public final class Navigation {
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
            return "[TS1] "+dimension+" | "+mark.x()+", "+(mark.y()==null?"~":mark.y())+", "+mark.z()
                +" | "+hex(mark.rgb())+" | "+ICONS[mark.icon()]+" | "+mark.name();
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
            return new Share(fields[0],create(fields[4],xyz[0],xyz[1].strip().equals("~")?"":xyz[1],
                    xyz[2],fields[2],Arrays.asList(ICONS).indexOf(fields[3]),true));
        }
    }
    public static Share pingShare(String dim,int x,int y,int z){
        return new Share(dim,new Mark("Ping",x,y,z,0x56e7b8,2,true));
    }
    public static final class Pings {
        public boolean receive(Share share,String dim,int seconds,long now){
            var m=share.mark();
            if(!share.dimension().equals(dim)||m.y()==null||!m.name().equals("Ping")||m.icon()!=2||m.rgb()!=0x56e7b8)return false;
            put(m.x(),m.y(),m.z(),seconds,now);
            return true;
        }
        private record Ping(Dial.Point point,long end){}
        private final List<Ping> active=new ArrayList<>();
        public void put(int x,int y,int z,int seconds,long now){
            var mark=new Mark("Ping",x,y,z,0x56e7b8,2,true);
            active.removeIf(p->mark.equals(p.point.icon()));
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

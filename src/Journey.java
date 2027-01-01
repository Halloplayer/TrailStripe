package wayfinder;

import java.util.*;
import wayfinder.Waypoints.*;

public final class Journey {
    private Mark last;
    private String tracking="";
    private double x,y,z,distance,speed;
    private long time;
    private int samples;
    public String eta="";
    public void sample(Mark target,double px,double py,double pz,long now){
        sample(target,"",px,py,pz,now);
    }
    public void sample(Mark target,String player,double px,double py,double pz,long now){
        if(target==null){last=null;eta="";tracking="";return;}
        boolean same=player.isEmpty()?tracking.isEmpty()&&target.equals(last):player.equals(tracking);
        tracking=player;
        double dt=(now-time)/1e9;
        if(same&&dt>=0&&dt<.24)return;
        double d=target.distance(px,py,pz);
        double delta=distance-d;
        double shift=Math.hypot(Math.hypot(px-x,pz-z),py-y);
        if(!same||dt<=0||dt>1||shift>Math.max(16,dt*100)||delta<.025||d<1){
            samples=0;speed=0;eta="";
        }else{
            speed=samples==0?delta/dt:speed+(delta/dt-speed)*(1-Math.exp(-dt/1.6));
            if(++samples>=3){
                long sec=Math.max(1,Math.round(d/speed));
                eta=sec>359999?"":(sec>=3600?sec/3600+"h "+sec/60%60+"m":sec/60+":"+(sec%60<10?"0":"")+sec%60);
            }
        }
        last=target;x=px;y=py;z=pz;distance=d;time=now;
    }

    public static final class Discoveries {
        public final List<Mark> pending=new ArrayList<>();
        private final List<Mark> automatic=new ArrayList<>();
        private final List<Mark> observed=new ArrayList<>();
        public int radius=5;
        private Mark recent;
        private long suggestedAt;
        public void suggest(long now){
            recent=pending.getLast();
            suggestedAt=now;
        }
        public int recentIndex(long now){
            if(recent==null)return -1;
            if(now-suggestedAt>=8_000_000_000L){recent=null;return -1;}
            return pending.indexOf(recent);
        }
        public void clearPrompt(){recent=null;}
        private boolean close(Mark a,Mark b){
            return Math.abs(a.x()-b.x())<=radius&&Math.abs(a.z()-b.z())<=radius&&
                (a.y()==null||b.y()==null||Math.abs(a.y()-b.y())<=radius);
        }
        private List<Mark> checked;
        private int checkedRadius;
        private static final Set<String> LOCATIONS=new HashSet<>();
        static {
            LOCATIONS.add("Nether portal");
            LOCATIONS.add("End portal");
            for(var site:Settings.SITES)LOCATIONS.add(site.name());
        }
        private boolean saved(Book book,Mark candidate){
            boolean location=LOCATIONS.contains(candidate.name());
            for(var existing:book.all()){
                if(existing.deathTime()!=0||!close(existing,candidate))continue;
                if(location||existing.name().equalsIgnoreCase(candidate.name()))return true;
            }
            return false;
        }
        // Book replaces its immutable list after a successful save, edit or import.
        public void prune(Book book,int distance){
            radius=distance;
            if(checked==book.all()&&checkedRadius==radius)return;
            checked=book.all();
            checkedRadius=radius;
            pending.removeIf(mark->saved(book,mark));
            if(recent!=null&&!pending.contains(recent))clearPrompt();
        }
        private void offer(String mode,Book book,Mark m){
            if(mode.equals("Ignore")||(!mode.equals("Auto-save")&&pending.size()>=64))return;
            for(var queued:pending)if(queued.name().equals(m.name())&&close(queued,m))return;
            for(var seen:observed)if(seen.name().equals(m.name())&&close(seen,m))return;
            if(book.ignoredDiscovery(m)||saved(book,m))return;
            if(observed.size()>=256)observed.removeFirst();
            observed.add(m);
            if(mode.equals("Auto-save"))automatic.add(m.grouped("Discovered"));
            else pending.add(m);
        }
        public int flush(Book book){
            if(automatic.isEmpty())return 0;
            try{
                book.addDiscovered(automatic);
                return automatic.size();
            }catch(java.io.IOException ex){
                pending.addAll(automatic);
                return -1;
            }finally{automatic.clear();}
        }
        private Mark attemptedBed,confirmedBed;
        private long usedAt;
        private boolean sleeping;
        private static Mark bed(int x,int y,int z){return new Mark("Bed",x,y,z,0xff85bc,0,true);}
        public void useBlock(String id,int x,int y,int z,long now){
            attemptedBed=id.startsWith("minecraft:")&&id.endsWith("_bed")?bed(x,y,z):null;
            usedAt=now;
        }
        public void spawnSet(long now){
            if(attemptedBed!=null&&now-usedAt<5_000_000_000L)confirmedBed=attemptedBed;
            attemptedBed=null;
        }
        public void slept(int x,int y,int z){
            if(!sleeping)confirmedBed=bed(x,y,z);
            sleeping=true;
            attemptedBed=null;
        }
        public void leave(){
            clearPrompt();attemptedBed=null;confirmedBed=null;sleeping=false;checked=null;
        }
        public void awake(){sleeping=false;}
        public void checkBed(Settings s,Book book){
            if(confirmedBed!=null&&s.on("discover"))offer(s.get("beds"),book,confirmedBed);
            confirmedBed=null;
        }
        public void block(Settings s,Book book,String id,int bx,int by,int bz){
            if(!s.on("discover")||!id.startsWith("minecraft:"))return;
            String kind=id.substring(10);
            if(kind.equals("bell"))offer(s.get("bells"),book,new Mark("Bell",bx,by,bz,0xffcf70,1,true));
            else if(kind.equals("spawner")||kind.equals("trial_spawner"))
                offer(s.get("spawners"),book,new Mark(Dial.title(kind),bx,by,bz,0xff847e,7,true));
            else if(!s.is("stones","Ignore")&&kind.equals("lodestone"))offer(s.get("stones"),book,new Mark("Lodestone",bx,by,bz,0x65e8ce,4,true));
            else if(!s.is("portals","Ignore")&&(kind.equals("nether_portal")||kind.equals("end_portal")))
                offer(s.get("portals"),book,new Mark(kind.startsWith("end")?"End portal":"Nether portal",bx,by,bz,0xc088ff,5,true));
        }
        public void structure(Settings s,Book book,String id,double px,double pz){
            if(!s.on("mapSuggestions")||Math.abs(px)>30000000||Math.abs(pz)>30000000||!Double.isFinite(px+pz))return;
            site(s,book,id,(int)Math.floor(px),null,(int)Math.floor(pz));
        }
        public void visit(Settings s,Book book,String id,int bx,int by,int bz){
            if(s.on("explore"))site(s,book,id,bx,by,bz);
        }
        private void site(Settings s,Book book,String id,int bx,Integer by,int bz){
            var site=Settings.BY_ID.get(id);
            if(!s.on("discover")||site==null||s.is(site.key(),"Ignore"))return;
            offer(s.get(site.key()),book,new Mark(site.name(),bx,by,bz,site.color(),site.icon(),true));
        }
    }
}

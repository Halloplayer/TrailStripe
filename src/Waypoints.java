package wayfinder;

import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import static java.nio.file.StandardCopyOption.*;

public final class Waypoints {
    public static final String[] ICONS={"Home","Flag","Star","Pickaxe","Gem","Portal","Chest","Skull","Tree","Heart"};
    public static final int[] COLORS={0xFFD66B,0xFF923B,0xFF5454,0xFF89BF,0xC088FF,0x659EFF,0x54DAFF,0x56E7B8,0xA6EC4A,0xFFFFFF};
    private static final int[][] SHAPES={
        {0x010,0x038,0x07c,0x0fe,0x1ff,0x0ee,0x0c6,0x0c6,0x0c6},
        {0x0fe,0x0ff,0x0fe,0x0fc,0x080,0x080,0x080,0x080,0x1c0},
        {0x010,0x010,0x038,0x1ff,0x0fe,0x07c,0x06c,0x0c6,0x080|2},
        {0x078,0x03c,0x00e,0x01f,0x033,0x061,0x0c1,0x180,0x100},
        {0x000,0x07c,0x0c6,0x1ff,0x0ee,0x07c,0x038,0x010,0x000},
        {0x0fe,0x0c6,0x082,0x092,0x0aa,0x092,0x082,0x0c6,0x0fe},
        {0x000,0x0fe,0x1ff,0x1ef,0x010,0x1ef,0x1ff,0x1ff,0x000},
        {0x07c,0x0fe,0x1ff,0x133,0x133,0x1ef,0x0fe,0x054,0x054},
        {0x010,0x038,0x07c,0x038,0x0fe,0x07c,0x1ff,0x010,0x010},
        {0x000,0x0ee,0x1ff,0x1ff,0x1ff,0x0fe,0x07c,0x038,0x010}
    };
    public static String hex(int rgb){return String.format(Locale.ROOT,"#%06X",rgb&0xffffff);}
    public static int parse(String value){
        String s=value.strip();
        if(s.startsWith("#"))s=s.substring(1);
        if(!s.matches("[0-9A-Fa-f]{6}"))throw new IllegalArgumentException("Use six hex digits, e.g. #54DAFF");
        return Integer.parseInt(s,16);
    }
    private static final int[][] custom=new int[ICONS.length][];
    private static final int[][] local=new int[ICONS.length][];
    public static boolean edited(int i){return local[i]!=null;}
    public static int[] pixels(int i,boolean original){
        return (!original&&edited(i)?local[i]:packed(i)?custom[i]:SHAPES[i]).clone();
    }
    private static Path iconFile(Path dir,int i){return dir.resolve(ICONS[i].toLowerCase(Locale.ROOT)+".txt");}
    public static void loadLocal(Path dir){
        for(int i=0;i<local.length;i++){
            Path f=iconFile(dir,i);
            local[i]=null;
            try{
                if(Files.isRegularFile(f)&&Files.size(f)<=256)local[i]=parseArt(Files.readString(f));
            }catch(IOException ex){System.err.println("[TrailStripe] Unreadable icon "+ICONS[i]);}
        }
    }
    public static boolean savePixels(Path dir,int i,int[] rows){
        if(rows.length!=9||Arrays.stream(rows).anyMatch(n->n<0||n>511)||Arrays.stream(rows).allMatch(n->n==0))return false;
        boolean reset=Arrays.equals(rows,pixels(i,true));
        StringBuilder text=new StringBuilder();
        if(!reset)for(int row:rows){
            for(int bit=256;bit!=0;bit>>=1)text.append((row&bit)==0?'.':'#');
            text.append('\n');
        }
        if(!Settings.write(iconFile(dir,i),text.toString()))return false;
        local[i]=reset?null:rows.clone();
        return true;
    }
    public static boolean packed(int i){return custom[i]!=null;}
    public static void pattern(int i,String art){
        custom[i]=parseArt(art);
    }
    private static int[] parseArt(String art){
        var rows=art.lines().toList();
        if(rows.size()!=9||!art.contains("#"))return null;
        int[] bits=new int[9];
        for(int y=0;y<9;y++){
            if(!rows.get(y).matches("[.#]{9}"))return null;
            for(int x=0;x<9;x++)if(rows.get(y).charAt(x)=='#')bits[y]|=256>>x;
        }
        return bits;
    }
    public static void paint(Dial.Canvas g,int x,int y,int size,int icon,int rgb){
        paintPixels(g,x,y,size,edited(icon)?local[icon]:packed(icon)?custom[icon]:SHAPES[icon],rgb);
    }
    public static void paintMark(Dial.Canvas g,int x,int y,int size,Mark mark,int rgb){
        paint(g,x,y,size,mark.icon(),rgb);
        if(!mark.looted())return;
        int right=x+size,bottom=y+size;
        g.rect(right-6,bottom-4,7,5,0xff121922);
        g.rect(right-5,bottom-3,5,3,0xff59636f);
        g.rect(right-4,bottom-2,3,1,0xfff1f1f1);
    }
    public static void paintPixels(Dial.Canvas g,int x,int y,int size,int[] bits,int rgb){
        int ink=0xff000000|rgb;
        for(int row=0;row<size;row++){
            int pattern=bits[(row*8+(size-1)/2)/(size-1)];
            int start=-1;
            for(int col=0;col<=size;col++){
                boolean on=col<size&&(pattern&(256>>((col*8+(size-1)/2)/(size-1))))!=0;
                if(on&&start<0)start=col;
                if(!on&&start>=0){g.rect(x+start,y+row,col-start,1,ink);start=-1;}
            }
        }
    }
    public record Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group,long expiresAt,boolean looted){
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group,long expiresAt){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,false);
        }
        public Mark looted(boolean value){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,value);}
        public Mark rename(String value){return new Mark(value,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,looted);}
        public Mark migrateLooted(){
            if(!name.toLowerCase(Locale.ROOT).endsWith("(looted)"))return this;
            String cleaned=name.substring(0,name.length()-8).strip();
            return cleaned.isEmpty()?this:rename(cleaned).looted(true);
        }
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,group,0);
        }
        public Mark until(long end){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,group,end,looted);}
        public boolean expired(long now){return expiresAt>0&&now>=expiresAt;}
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,"");
        }
        public Mark grouped(String folder){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,folder,expiresAt,looted);}
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible){
            this(name,x,y,z,rgb,icon,visible,false,0);
        }
        public Mark{
            if(name==null||name.isBlank()||name.length()>32||name.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Enter a name of 1 to 32 characters");
            name=name.strip();
            group=group==null?"":group.strip();
            if(group.length()>20||group.chars().anyMatch(Character::isISOControl)||group.contains("§"))
                throw new IllegalArgumentException("Use a group name of up to 20 characters");
            if(Math.abs((long)x)>30000000||Math.abs((long)z)>30000000)
                throw new IllegalArgumentException("X and Z must be within 30 million blocks");
            if(y!=null&&Math.abs((long)y)>30000000)throw new IllegalArgumentException("Y is out of range");
            if(rgb<0||rgb>0xffffff||icon<0||icon>=ICONS.length)throw new IllegalArgumentException("Invalid icon or color");
        }
        public String xyz(){return x+", "+(y==null?"—":y)+", "+z;}
        public Mark forReview(boolean hide){return visible!=hide?this:toggle();}
        public Mark toggle(){return new Mark(name,x,y,z,rgb,icon,!visible,false,deathTime,group,expiresAt,looted);}
        public Mark focus(boolean selected){return new Mark(name,x,y,z,rgb,icon,visible||selected,selected,deathTime,group,expiresAt,looted);}
        public Mark project(String source){
            long tx,tz;
            if(source.equals("minecraft:overworld")){tx=Math.floorDiv(x,8);tz=Math.floorDiv(z,8);}
            else if(source.equals("minecraft:the_nether")){tx=x*8L;tz=z*8L;}
            else return null;
            if(Math.abs(tx)>30000000||Math.abs(tz)>30000000)return null;
            String dim=source.equals("minecraft:overworld")?"Overworld":"Nether";
            String title=dim+" · "+(deathTime>0?"Death":name);
            if(title.length()>32)title=title.substring(0,Character.isHighSurrogate(title.charAt(30))?30:31)+"…";
            return new Mark(title,(int)tx,null,(int)tz,rgb,icon,true,true,0,"",0,looted);
        }
        public double distance(double px,double py,double pz){
            double dx=x+.5-px,dz=z+.5-pz,dy=y==null?0:y-py;
            if(Math.floor(px)==x&&Math.floor(pz)==z){dx=0;dz=0;}
            return Math.sqrt(dx*dx+dy*dy+dz*dz);
        }
        public Dial.Point point(){return new Dial.Point(false,name,x+.5,y==null?0:y,z+.5,rgb,this);}
    }
    public static Mark create(String name,String x,String y,String z,String color,int icon,boolean visible){
        try{
            return new Mark(name,Integer.parseInt(x.strip()),y.isBlank()?null:Integer.valueOf(y.strip()),
                Integer.parseInt(z.strip()),parse(color),icon,visible);
        }catch(NumberFormatException e){throw new IllegalArgumentException("Enter whole block coordinates. Y is optional.");}
    }
    public static final class Book {
        private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
        public final Path file;
        public final String dimension;
        private List<Mark> entries=List.of();
        private List<Dial.Point> visible=List.of();
        private boolean readOnly;
        private Mark target;
        private boolean deaths;
        private long nextExpiry=Long.MAX_VALUE;
        public int expire(long now)throws IOException{
            if(now<nextExpiry)return 0;
            var fresh=new ArrayList<>(entries);
            fresh.removeIf(m->m.expired(now));
            int removed=entries.size()-fresh.size();
            if(removed>0)persist(fresh);
            return removed;
        }
        public Mark latestDeath(){
            for(var m:entries)if(m.visible&&m.deathTime>0)return m;
            return null;
        }
        public Mark target(){return target;}
        public boolean hasDeaths(){return deaths;}
        public enum Order {
            PRIORITY("Priority"), NEAREST("Nearest"), NEWEST("Newest");
            public final String label;
            Order(String label){this.label=label;}
            public Order next(){return values()[(ordinal()+1)%values().length];}
        }
        public List<Integer> filtered(String query,String group,Order order,double x,double y,double z){
            String term=query.strip().toLowerCase(Locale.ROOT);
            var results=new ArrayList<Integer>();
            for(int i=0;i<entries.size();i++){
                Mark m=entries.get(i);
                if(group!=null&&!group.equalsIgnoreCase(m.group))continue;
                if((m.name+" "+m.group+(m.looted?" looted ":" ")+ICONS[m.icon]+" "+m.xyz()).toLowerCase(Locale.ROOT).contains(term))results.add(i);
            }
            // Distance orders each tier. Preserve insertion order on ties.
            if(order==Order.PRIORITY)results.sort(Comparator.comparingInt((Integer i)->{
                var mark=entries.get(i);
                return mark.focused?0:mark.visible?1:2;
            }).thenComparingDouble(i->entries.get(i).distance(x,y,z)));
            else if(order==Order.NEAREST)results.sort(Comparator.comparingDouble(i->entries.get(i).distance(x,y,z)));
            return results;
        }
        public void showGroup(String group,boolean show)throws IOException{
            var list=new ArrayList<>(entries);
            for(int i=0;i<list.size();i++){
                var m=list.get(i);
                if(m.group.equalsIgnoreCase(group)&&m.visible!=show)list.set(i,m.toggle());
            }
            persist(list);
        }
        public boolean duplicate(Mark incoming){
            return entries.stream().anyMatch(m->m.x==incoming.x&&m.z==incoming.z&&Objects.equals(m.y,incoming.y)
                &&m.name.equalsIgnoreCase(incoming.name));
        }
        public void clearFocus()throws IOException{
            if(target!=null)persist(entries.stream().map(m->m.focused?m.focus(false):m).toList());
        }
        public void focus(int index)throws IOException{
            var list=new ArrayList<>(entries);
            for(int i=0;i<list.size();i++){
                Mark m=list.get(i);
                if(index==i||m.focused)list.set(i,m.focus(index==i&&!m.focused));
            }
            persist(list);
        }
        public int aimedIndex(Settings settings,double x,double y,double z,double yaw){
            if(!settings.on("marks"))return -1;
            long now=System.currentTimeMillis();
            return Dial.arrange(settings,visible,x,y,z,yaw).stream()
                .filter(pin->Math.abs(pin.angle())<=10&&!((Mark)pin.point().icon()).expired(now))
                .min(Comparator.comparingDouble((Dial.Pin p)->Math.abs(p.angle())).thenComparingDouble(Dial.Pin::distance))
                .map(pin->entries.indexOf(pin.point().icon())).orElse(-1);
        }
        public int restorableIndex(Mark remembered){
            long now=System.currentTimeMillis();
            for(int i=0;i<entries.size();i++){
                var m=entries.get(i);
                if(m.visible&&!m.expired(now)&&Guide.same(m,remembered))return i;
            }
            return -1;
        }
        public Mark quick(int x,int y,int z)throws IOException{return quick(x,y,z,1);}
        public Mark quick(int x,int y,int z,int icon)throws IOException{
            String name="Mark "+x+", "+z;
            var mark=new Mark(name,x,y,z,0x54daff,icon,true);
            for(var m:entries)if(m.visible&&m.focus(false).equals(mark))return m;
            change(-1,mark);
            return mark;
        }
        public void death(int x,int y,int z,int limit)throws IOException{
            if(limit<1)return;
            var list=new ArrayList<Mark>();
            long time=System.currentTimeMillis();
            String stamp=java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            list.add(new Mark("Death "+stamp,x,y,z,0xff5454,7,true,false,time));
            int remaining=limit-1;
            for(var m:entries){
                if(m.deathTime==0)list.add(m);
                else if(remaining>0){list.add(m);remaining--;}
            }
            persist(list);
        }
        public void recover(double x,double y,double z,int radius)throws IOException{
            if(!deaths||radius<=0)return;
            var list=new ArrayList<>(entries);
            if(list.removeIf(m->m.deathTime>0&&m.distance(x,y,z)<=radius))persist(list);
        }
        public Book(Path dir,String world,String dimension){
            this.dimension=dimension;
            UUID id=UUID.nameUUIDFromBytes((world+"\u0000"+dimension).getBytes(StandardCharsets.UTF_8));
            file=dir.resolve(id+".json");
            if(Files.notExists(file))return;
            try{
                Mark[] loaded=JSON.fromJson(Files.readString(file),Mark[].class);
                long now=System.currentTimeMillis();
                var current=Arrays.stream(loaded).filter(m->!m.expired(now)).toList();
                install(current);
                var migrated=current.stream().map(Mark::migrateLooted).toList();
                if(!current.equals(migrated)){backup();persist(migrated);}
            }catch(RuntimeException|IOException e){
                readOnly=true;
                System.err.println("[TrailStripe] Could not load "+file+": "+e);
            }
        }
        private void install(List<Mark> list){
            entries=List.copyOf(list);
            nextExpiry=Long.MAX_VALUE;
            for(var m:entries)if(m.expiresAt>0)nextExpiry=Math.min(nextExpiry,m.expiresAt);
            target=entries.stream().filter(m->m.focused&&m.visible).findFirst().orElse(null);
            deaths=entries.stream().anyMatch(m->m.deathTime>0);
            visible=entries.stream().filter(Mark::visible).map(Mark::point).toList();
        }
        public List<Mark> all(){return entries;}
        public List<Dial.Point> points(){return visible;}
        public boolean readOnly(){return readOnly;}
        // Negative index creates a waypoint. A null replacement deletes one.
        public void change(int index,Mark replacement) throws IOException{
            if(readOnly)throw new IOException("Unable to read existing waypoint file");
            var list=new ArrayList<>(entries);
            if(index<0){
                if(Objects.requireNonNull(replacement).focused)list.replaceAll(m->m.focused?m.focus(false):m);
                list.add(0,replacement);
            }
            else if(replacement==null)list.remove(index);
            else {
                var old=list.get(index);
                if(old.focused&&replacement.visible)replacement=replacement.focus(true);
                list.set(index,replacement);
            }
            persist(list);
        }
        void addDiscovered(List<Mark> marks)throws IOException{
            var list=new ArrayList<>(marks);
            list.addAll(entries);
            persist(list);
        }
        public int importGroup(List<Mark> marks)throws IOException{
            if(readOnly||marks.size()>128)throw new IOException("Cannot import group");
            var fresh=new ArrayList<Mark>();
            for(var m:marks)if(!duplicate(m)&&fresh.stream().noneMatch(n->n.name.equalsIgnoreCase(m.name)&&n.x==m.x&&n.z==m.z&&Objects.equals(n.y,m.y)))
                fresh.add(m.focus(false));
            if(fresh.isEmpty())return 0;
            int added=fresh.size();
            backup();
            fresh.addAll(entries);
            persist(fresh);
            return added;
        }
        public void importOne(Mark m)throws IOException{
            if(readOnly||duplicate(m))throw new IOException("Duplicate or unreadable list");
            backup();
            change(-1,m);
        }
        private void backup()throws IOException{
            Files.createDirectories(file.getParent());
            Path backup=file.resolveSibling(file.getFileName()+"."+UUID.randomUUID()+".bak");
            if(Files.exists(file))Files.copy(file,backup);
            else Files.writeString(backup,"[]",StandardOpenOption.CREATE_NEW);
        }
        private void persist(List<Mark> list)throws IOException{
            if(readOnly)throw new IOException("Unable to read existing waypoint file");
            Files.createDirectories(file.getParent());
            Path tmp=Files.createTempFile(file.getParent(),"waypoint-",".tmp");
            try{
                Files.writeString(tmp,JSON.toJson(list));
                try{Files.move(tmp,file,ATOMIC_MOVE,REPLACE_EXISTING);}
                catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,REPLACE_EXISTING);}
                install(list);
            }finally{Files.deleteIfExists(tmp);}
        }
    }
}

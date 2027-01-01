package wayfinder;

import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import static java.nio.file.StandardCopyOption.*;

public final class Waypoints {
    public static final String[] ICONS={"Home","Flag","Star","Pickaxe","Gem","Portal","Chest","Skull","Tree","Heart","Crown","Bed","Tent","Castle","Tower","Village","Temple","Pin","Compass","Boat","Rail","Wings","Anchor","Mountain","Sword","Shield","Key","Potion","Book","Leaf","Wheat","Flower","Mushroom","Fish","Water","Fire","Warning","Bolt","Eye","Target"};
    public static final int[] QUICK_ICONS={0,1,2,3,4,5,6,7,9};
    public static final int[][] GALLERY={
        {0,11,12,13,14,15,16,5},
        {1,17,18,19,20,21,22,23},
        {6,4,3,24,25,26,27,28},
        {8,29,30,31,32,33,34,35},
        {2,9,10,7,36,37,38,39}
    };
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
        {0x000,0x0ee,0x1ff,0x1ff,0x1ff,0x0fe,0x07c,0x038,0x010},
        {0x000,0x000,0x111,0x1bb,0x1ff,0x1ff,0x1ff,0x000,0x000}, // Crown
        {0x000,0x100,0x1c0,0x1ee,0x1ff,0x1ff,0x101,0x101,0x000}, // Bed
        {0x028,0x010,0x038,0x07c,0x0ee,0x0ee,0x1c7,0x183,0x000}, // Tent
        {0x111,0x111,0x1ff,0x0ee,0x0fe,0x0fe,0x0ee,0x0c6,0x0c6}, // Castle
        {0x0aa,0x0fe,0x0fe,0x07c,0x06c,0x07c,0x07c,0x06c,0x0ee}, // Tower
        {0x040,0x0e0,0x1f4,0x0ee,0x0bf,0x0ae,0x00a,0x1ff,0x000}, // Village
        {0x010,0x038,0x07c,0x1ff,0x000,0x0aa,0x0aa,0x0aa,0x1ff}, // Temple
        {0x038,0x07c,0x0ee,0x0ee,0x07c,0x038,0x038,0x010,0x010}, // Pin
        {0x07c,0x082,0x10d,0x11d,0x139,0x171,0x161,0x082,0x07c}, // Compass
        {0x010,0x018,0x01c,0x05e,0x0d0,0x010,0x1ff,0x0fe,0x07c}, // Boat
        {0x082,0x1ff,0x082,0x082,0x1ff,0x082,0x082,0x1ff,0x082}, // Rail
        {0x000,0x183,0x1c7,0x1ef,0x0ee,0x06c,0x028,0x000,0x000}, // Wings
        {0x038,0x028,0x038,0x010,0x07c,0x010,0x111,0x0ba,0x07c}, // Anchor
        {0x020,0x070,0x0d8,0x08c,0x106,0x122,0x077,0x0ff,0x1ff}, // Mountain
        {0x007,0x00f,0x01e,0x13c,0x0f8,0x070,0x0f8,0x18c,0x100}, // Sword
        {0x010,0x07c,0x1ff,0x1ef,0x1ef,0x1ef,0x0ee,0x07c,0x010}, // Shield
        {0x00e,0x01b,0x01b,0x01f,0x03e,0x070,0x0e0,0x1b0,0x100}, // Key
        {0x038,0x010,0x028,0x044,0x082,0x0be,0x0fe,0x07c,0x038}, // Potion
        {0x000,0x0c6,0x1ef,0x1ef,0x1ef,0x1ef,0x1ef,0x038,0x010}, // Book
        {0x001,0x00f,0x03f,0x07b,0x0f7,0x0ef,0x0de,0x0bc,0x100}, // Leaf
        {0x010,0x092,0x0d6,0x07c,0x092,0x0d6,0x07c,0x010,0x010}, // Wheat
        {0x038,0x0fe,0x0ee,0x0fe,0x038,0x010,0x0d6,0x07c,0x010}, // Flower
        {0x038,0x07c,0x0de,0x1f7,0x1bf,0x1ff,0x038,0x038,0x07c}, // Mushroom
        {0x000,0x000,0x139,0x1fe,0x0fb,0x1fe,0x139,0x000,0x000}, // Fish
        {0x010,0x010,0x038,0x07c,0x07c,0x0fe,0x0de,0x07c,0x038}, // Water
        {0x010,0x018,0x01c,0x0bc,0x0fe,0x1ef,0x1c7,0x0c6,0x044}, // Fire
        {0x010,0x038,0x038,0x06c,0x06c,0x0ee,0x0fe,0x1ef,0x1ff}, // Warning
        {0x01c,0x038,0x070,0x0e0,0x1ff,0x00e,0x01c,0x038,0x070}, // Bolt
        {0x000,0x000,0x07c,0x092,0x139,0x092,0x07c,0x000,0x000}, // Eye
        {0x010,0x07c,0x092,0x101,0x1d7,0x101,0x092,0x07c,0x010}, // Target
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
    private record Symbol(String name,int[] rows){}
    private static Path iconDirectory;
    public record Artwork(String name,String bits){
        public Artwork{
            if(!validName(name)||!name.equals(name.strip())||bits==null||!bits.matches("[01][0-9a-f]{2}([01][0-9a-f]{2}){8}")||bits.equals("0".repeat(27)))
                throw new IllegalArgumentException("Invalid icon drawing");
        }
        public int[] rows(){
            int[] out=new int[9];
            for(int i=0;i<9;i++)out[i]=Integer.parseInt(bits,i*3,i*3+3,16);
            return out;
        }
        public String code(){
            return "[TSI1:"+bits+":"+Base64.getUrlEncoder().withoutPadding().encodeToString(name.getBytes(StandardCharsets.UTF_8))+"]";
        }
        public static Artwork parse(String code){
            if(code==null||code.length()>115||!code.startsWith("[TSI1:")||!code.endsWith("]")||code.length()<37||code.charAt(33)!=':')
                throw new IllegalArgumentException("Copy a TrailStripe icon first");
            String name=new String(Base64.getUrlDecoder().decode(code.substring(34,code.length()-1)),StandardCharsets.UTF_8);
            var art=new Artwork(name,code.substring(6,33));
            if(!art.code().equals(code))throw new IllegalArgumentException("Invalid icon code");
            return art;
        }
        public String availableName(){
            String candidate=name;
            for(int n=2;usedName(candidate);n++){
                String suffix=" "+n;
                int end=Math.min(name.length(),20-suffix.length());
                if(Character.isHighSurrogate(name.charAt(end-1)))end--;
                candidate=name.substring(0,end).stripTrailing()+suffix;
            }
            return candidate;
        }
        int install()throws IOException{
            int[] pixels=rows();
            for(var entry:library.entrySet())if(Arrays.equals(entry.getValue().rows,pixels))return entry.getKey();
            if(iconDirectory==null)throw new IOException("Icon library unavailable");
            try{return createIcon(iconDirectory,availableName(),pixels);}
            catch(IllegalArgumentException ex){throw new IOException(ex.getMessage(),ex);}
        }
    }
    public static Artwork artwork(int id){
        var symbol=library.get(id);
        if(symbol==null)return null;
        var bits=new StringBuilder();
        for(int row:symbol.rows)bits.append(Integer.toHexString(row+4096).substring(1));
        return new Artwork(symbol.name,bits.toString());
    }
    private static boolean usedName(String name){
        return Arrays.stream(ICONS).anyMatch(name::equalsIgnoreCase)||library.values().stream().anyMatch(s->name.equalsIgnoreCase(s.name));
    }
    private static final Map<Integer,Symbol> library=new TreeMap<>();
    private static final int FIRST_LOCAL=10000, END_LOCAL=11000;
    public static boolean localId(int i){return i>=FIRST_LOCAL&&i<END_LOCAL;}
    public static List<Integer> libraryIds(){return List.copyOf(library.keySet());}
    public static String iconName(int i){
        if(!localId(i))return ICONS[i];
        var symbol=library.get(i);
        return symbol==null?"Missing icon":symbol.name;
    }
    private static boolean validArt(int[] rows){
        return rows!=null&&rows.length==9&&Arrays.stream(rows).allMatch(v->v>=0&&v<=511)&&Arrays.stream(rows).anyMatch(v->v!=0);
    }
    private static boolean validName(String name){
        return name!=null&&!name.isBlank()&&name.length()<=20&&!name.contains("§")&&
            name.codePoints().noneMatch(c->Character.isISOControl(c)||Character.getType(c)==Character.FORMAT);
    }
    private static Path symbolFile(Path dir,int i){return dir.resolve("custom").resolve(i+".json");}
    private static boolean writeSymbol(Path dir,int i,String name,int[] rows){
        var symbol=new Symbol(name,rows.clone());
        if(!Settings.write(symbolFile(dir,i),new Gson().toJson(symbol)))return false;
        library.put(i,symbol);return true;
    }
    public static int createIcon(Path dir,String title,int[] rows){
        String name=title.strip();
        if(!validName(name))throw new IllegalArgumentException("Use a name of 1 to 20 characters.");
        if(!validArt(rows))throw new IllegalArgumentException("Draw at least one pixel.");
        if(usedName(name))
            throw new IllegalArgumentException("That icon name is already in use.");
        for(int i=FIRST_LOCAL;i<END_LOCAL;i++)if(!library.containsKey(i)&&Files.notExists(symbolFile(dir,i))){
            if(writeSymbol(dir,i,name,rows))return i;
            throw new IllegalArgumentException("Could not save this icon.");
        }
        throw new IllegalArgumentException("Icon library is full.");
    }
    public static boolean edited(int i){return localId(i)?library.containsKey(i):local[i]!=null;}
    private static int[] drawing(int i,boolean original){
        if(localId(i)){
            var symbol=library.get(i);
            return symbol==null?SHAPES[1]:symbol.rows;
        }
        return !original&&edited(i)?local[i]:packed(i)?custom[i]:SHAPES[i];
    }
    public static int[] pixels(int i,boolean original){return drawing(i,original).clone();}
    private static Path iconFile(Path dir,int i){return dir.resolve(ICONS[i].toLowerCase(Locale.ROOT)+".txt");}
    public static void loadLocal(Path dir){
        iconDirectory=dir;library.clear();
        Path folder=dir.resolve("custom");
        if(Files.isDirectory(folder))try(var files=Files.newDirectoryStream(folder,"10???.json")){
            for(var file:files)try{
                int id=Integer.parseInt(file.getFileName().toString().substring(0,5));
                if(!localId(id)||Files.size(file)>2048)continue;
                var icon=new Gson().fromJson(Files.readString(file),Symbol.class);
                if(icon!=null&&validName(icon.name)&&validArt(icon.rows))library.put(id,icon);
            }catch(IOException|RuntimeException ex){System.err.println("[TrailStripe] Unreadable custom icon "+file.getFileName());}
        }catch(IOException ex){System.err.println("[TrailStripe] Cannot read custom icons");}
        for(int i=0;i<local.length;i++){
            Path f=iconFile(dir,i);
            local[i]=null;
            try{
                if(Files.isRegularFile(f)&&Files.size(f)<=256)local[i]=parseArt(Files.readString(f));
            }catch(IOException ex){System.err.println("[TrailStripe] Unreadable icon "+ICONS[i]);}
        }
    }
    public static boolean savePixels(Path dir,int i,int[] rows){
        if(!validArt(rows))return false;
        if(localId(i))return library.containsKey(i)&&writeSymbol(dir,i,iconName(i),rows);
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
        paintPixels(g,x,y,size,drawing(icon,false),rgb);
    }
    public static void paintMark(Dial.Canvas g,int x,int y,int size,Mark mark,int rgb){
        if(mark.art==null)paint(g,x,y,size,mark.icon(),rgb);
        else paintPixels(g,x,y,size,mark.art.rows(),rgb);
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
    public record Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group,long expiresAt,boolean looted,Artwork art){
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group,long expiresAt,boolean looted){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,looted,null);
        }
        public Mark withArt(Artwork drawing){
            return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,looted,drawing);
        }
        public String iconLabel(){return art==null?iconName(icon):art.name;}
        Mark materialize()throws IOException{
            return art==null?this:new Mark(name,x,y,z,rgb,art.install(),visible,focused,deathTime,group,expiresAt,looted);
        }
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group,long expiresAt){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,false);
        }
        public Mark looted(boolean value){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,value,art);}
        public Mark rename(String value){return new Mark(value,x,y,z,rgb,icon,visible,focused,deathTime,group,expiresAt,looted,art);}
        public Mark migrateLooted(){
            if(!name.toLowerCase(Locale.ROOT).endsWith("(looted)"))return this;
            String cleaned=name.substring(0,name.length()-8).strip();
            return cleaned.isEmpty()?this:rename(cleaned).looted(true);
        }
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime,String group){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,group,0);
        }
        public Mark until(long end){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,group,end,looted,art);}
        public boolean expired(long now){return expiresAt>0&&now>=expiresAt;}
        public Mark(String name,int x,Integer y,int z,int rgb,int icon,boolean visible,boolean focused,long deathTime){
            this(name,x,y,z,rgb,icon,visible,focused,deathTime,"");
        }
        public Mark grouped(String folder){return new Mark(name,x,y,z,rgb,icon,visible,focused,deathTime,folder,expiresAt,looted,art);}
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
            if(rgb<0||rgb>0xffffff||icon<0||icon>=ICONS.length&&!localId(icon))throw new IllegalArgumentException("Invalid icon or color");
        }
        public String xyz(){return x+", "+(y==null?"—":y)+", "+z;}
        public Mark forReview(boolean hide){return visible!=hide?this:toggle();}
        public Mark toggle(){return new Mark(name,x,y,z,rgb,icon,!visible,false,deathTime,group,expiresAt,looted,art);}
        public Mark focus(boolean selected){return new Mark(name,x,y,z,rgb,icon,visible||selected,selected,deathTime,group,expiresAt,looted,art);}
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
        public record Filter(String visibility,String loot,String kind,int symbol){
            public static final Filter ALL=new Filter("Any","Any","Any",-1);
            public boolean matches(Mark m){
                if(visibility.equals("Visible")&&!m.visible||visibility.equals("Hidden")&&m.visible)return false;
                if(loot.equals("Looted")&&!m.looted||loot.equals("Unlooted")&&m.looted)return false;
                if(symbol>=0&&m.icon!=symbol)return false;
                return switch(kind){
                    case "Death" -> m.deathTime>0;
                    case "Temporary" -> m.expiresAt>0;
                    case "Permanent" -> m.deathTime==0&&m.expiresAt==0;
                    case "Custom icon" -> localId(m.icon);
                    default -> true;
                };
            }
        }
        public List<Integer> filtered(String query,String group,Order order,double x,double y,double z){
            return filtered(query,group,order,x,y,z,Filter.ALL);
        }
        public List<Integer> filtered(String query,String group,Order order,double x,double y,double z,Filter filter){
            String term=query.strip().toLowerCase(Locale.ROOT);
            var results=new ArrayList<Integer>();
            for(int i=0;i<entries.size();i++){
                Mark m=entries.get(i);
                if(!filter.matches(m)||group!=null&&!group.equalsIgnoreCase(m.group))continue;
                if((m.name+" "+m.group+(m.looted?" looted ":" ")+iconName(m.icon)+" "+m.xyz()).toLowerCase(Locale.ROOT).contains(term))results.add(i);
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
        // A direct crosshair hit wins first. Otherwise rank compass targets by
        // horizontal alignment, then distance, without requiring matching pitch.
        public Dial.Point aimedMarker(Settings settings,List<Dial.Point> eligible,double x,double y,double z,double yaw){
            long now=System.currentTimeMillis();
            var candidates=new ArrayList<Dial.Point>();
            if(settings.on("marks"))candidates.addAll(visible);
            for(var player:eligible)candidates.add(settings.focusName().equalsIgnoreCase(player.name())
                ?new Dial.Point(true,player.name(),player.x(),player.y(),player.z(),player.teamColor(),player.icon(),true,player.tint()):player);
            return Dial.arrange(settings,candidates,x,y,z,yaw).stream()
                .filter(pin->Math.abs(pin.angle())<=10&&(pin.point().player()||!((Mark)pin.point().icon()).expired(now)))
                .min(Comparator.comparingDouble((Dial.Pin p)->Math.abs(p.angle())).thenComparingDouble(Dial.Pin::distance))
                .map(Dial.Pin::point).orElse(null);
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
        private record Ignored(String type,int x,Integer y,int z,int radius){
            boolean matches(Mark m){
                return type.equals(m.name())&&Math.abs(x-m.x())<=radius&&Math.abs(z-m.z())<=radius
                    &&(y==null||m.y()==null||Math.abs(y-m.y())<=radius);
            }
        }
        private final Path ignoredFile;
        private List<Ignored> ignored=List.of();
        private boolean ignoredReadOnly;
        public boolean ignoredDiscovery(Mark m){
            for(var item:ignored)if(item.matches(m))return true;
            return false;
        }
        public boolean ignoreDiscovery(Mark m,int radius){
            if(ignoredReadOnly)return false;
            if(ignoredDiscovery(m))return true;
            var next=new ArrayList<>(ignored);
            next.add(new Ignored(m.name(),m.x(),m.y(),m.z(),radius));
            if(!Settings.write(ignoredFile,JSON.toJson(next)))return false;
            ignored=List.copyOf(next);
            return true;
        }
        public Book(Path dir,String world,String dimension){
            this.dimension=dimension;
            UUID id=UUID.nameUUIDFromBytes((world+"\u0000"+dimension).getBytes(StandardCharsets.UTF_8));
            file=dir.resolve(id+".json");
            ignoredFile=dir.resolve("ignored-discoveries").resolve(id+".json");
            if(!Files.notExists(ignoredFile))try{
                var list=List.copyOf(Arrays.asList(JSON.fromJson(Files.readString(ignoredFile),Ignored[].class)));
                for(var item:list)if(item.type()==null||item.radius()<0||item.radius()>32)throw new IOException("Invalid exclusion");
                ignored=list;
            }catch(RuntimeException|IOException e){
                ignoredReadOnly=true;
                System.err.println("[TrailStripe] Could not load "+ignoredFile+": "+e);
            }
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
        public enum Action {SHOW,HIDE,LOOT,UNLOOT,GROUP,COLOR,DELETE}
        private record Removed(int index,Mark mark){}
        private List<Removed> deleted=List.of();
        public int undoCount(){return deleted.size();}
        // Use the immutable list the user selected from. Expiration and incoming
        // changes can otherwise shift indices while a confirmation is open.
        public void batch(List<Mark> snapshot,Set<Integer> indices,Action action,String value)throws IOException{
            if(snapshot!=entries||indices.isEmpty()||indices.stream().anyMatch(i->i<0||i>=entries.size()))
                throw new IllegalArgumentException("List changed. Select again.");
            var next=new ArrayList<Mark>(entries.size());
            var removed=new ArrayList<Removed>();
            int color=action==Action.COLOR?parse(value):0;
            for(int i=0;i<entries.size();i++){
                Mark m=entries.get(i);
                if(indices.contains(i)){
                    if(action==Action.DELETE){removed.add(new Removed(i,m));continue;}
                    m=switch(action){
                        case SHOW,HIDE -> m.visible==(action==Action.SHOW)?m:m.toggle();
                        case LOOT,UNLOOT -> m.looted(action==Action.LOOT);
                        case GROUP -> m.grouped(value);
                        case COLOR -> new Mark(m.name,m.x,m.y,m.z,color,m.icon,m.visible,m.focused,m.deathTime,m.group,m.expiresAt,m.looted);
                        default -> throw new IllegalArgumentException("Unknown action");
                    };
                }
                next.add(m);
            }
            if(!next.equals(entries))persist(next);
            if(!removed.isEmpty())deleted=List.copyOf(removed);
        }
        public int undoDelete(long now)throws IOException{
            var restored=new ArrayList<>(entries);
            int count=0;
            for(var item:deleted){
                var mark=item.mark;
                if(mark.expired(now)||duplicate(mark))continue;
                // Keep any new destination active, including in another dimension.
                restored.add(Math.min(item.index,restored.size()),mark.focus(false));
                count++;
            }
            if(count>0)persist(restored);
            deleted=List.of();
            return count;
        }
        // Negative index creates a waypoint. A null replacement deletes one.
        public void change(int index,Mark replacement) throws IOException{
            if(readOnly)throw new IOException("Unable to read existing waypoint file");
            var list=new ArrayList<>(entries);
            if(index<0){
                if(Objects.requireNonNull(replacement).focused)list.replaceAll(m->m.focused?m.focus(false):m);
                list.add(0,replacement);
            }
            else if(replacement==null){batch(entries,Set.of(index),Action.DELETE,"");return;}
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
            if(list.stream().anyMatch(m->m.art()!=null)){
                var resolved=new ArrayList<Mark>();
                for(var m:list)resolved.add(m.materialize());
                list=resolved;
            }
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

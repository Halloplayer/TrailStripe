package wayfinder;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import static java.nio.file.StandardCopyOption.*;

public final class Settings {
    private static final String EXTRA_ICONS="|"+String.join("|",Arrays.copyOfRange(Waypoints.ICONS,3,Waypoints.ICONS.length));
    public static boolean iconOption(Opt opt){return opt.key().equals("markIcon")||opt.key().equals("pingIcon");}
    private static final String HIDE_WITHIN = "Off|2|4|5|8|10|16|32|64";
    public static final String[] PAGES={"General","Compass","Players","Maps","Travel","Waypoints","Misc"};
    public static final String[] SWATCHES={"Theme","White","Gold","Coral","Rose","Violet","Sky","Mint","Lime","Orange","Cyan","Black"};
    static final int[] RGB={0,0xFFFFFF,0xFFD676,0xFF706A,0xFF85BC,0xBA9BFF,0x74C9FF,0x63F2CD,0xBAEF63,0xFF9C44,0x58F3FF,0x10131C};
    static final int[][] THEMES={
        {0x101722,0xF2F6FB,0xFF706A,0xFFD676,0x65E8CE,0xFFD676},
        {0x071F27,0xE2FCFF,0xFF8461,0x62F1D1,0x78CAFF,0xFFE593},
        {0x21162F,0xFFF0F5,0xFF7FA4,0xD6ADFF,0x86F8F3,0xFFD0A1},
        {0x201C16,0xFFF6D6,0xFF7550,0xF5C779,0xBCE292,0x91DEFF},
        {0x050505,0xFFFFFF,0xFFFFFF,0xFFFFFF,0xFFFFFF,0xFFFFFF},
        {0x05050D,0xFCFCFF,0xFF5252,0xFFFF00,0x00FFFF,0xFFAE00},
        {0x17130F,0xFFF7E5,0xFF794F,0xFFC20A,0x92DFFF,0xFFDB66},
        {0x09251D,0xECFFE8,0xFF846A,0xCEFF79,0x78F5C7,0xFFE9A3},
        {0x26192D,0xFFF3FA,0xFF846B,0xFFB88C,0xD6B0FF,0xFF95BA}
    };
    public record Opt(String key,String label,String help,String[] values) {}
    static Opt o(String k,String l,String hint,String options){return new Opt(k,l,hint,options.split("\\|"));}
    static Opt on(String k,String l,String h){return o(k,l,h,"On|Off");}
    static Opt color(String k,String l){return new Opt(k,l,"Choose a swatch or use the selected theme. Custom #RRGGBB values work in the JSON file.",SWATCHES);}
    public static final Opt[] GUIDE={
        o("focusMode","Focus mode","Prioritize the target, soften other labels or show only the target.","Dim|Priority|Solo"),
        on("focusLabel","Focus distance","Reserve one label row for the target even when normal labels are off."),
        o("beacon","Target beacon","Show the focused player or waypoint through terrain.","Icon|Off"),
        o("screenArrow","Screen arrows","Point to the focused player or waypoint outside the camera view.","On|Off"),
        o("deathGuide","Death compass","Guide you after a recorded death. Enable Death history in Travel first.","Off|On"),
        o("recoveryRadius","Recovery radius","Finish death guidance within this distance.","5|8|12|16|2|3"),
        o("chatLinks","Chat links","Open shared waypoints and recognize legacy ping links. Nothing is saved automatically.","On|Off")
    };
    public record Site(String key,String name,int icon,int color,String... ids){}
    static final List<Site> SITES=List.of(
        new Site("villages","Village",0,0xffcf70,"village_plains","village_taiga","village_desert","village_savanna","village_snowy","village"),
        new Site("outposts","Pillager Outpost",1,0xff847e,"pillager_outpost"),
        new Site("mansions","Woodland Mansion",0,0xffcf70,"mansion"),
        new Site("igloos","Igloo",0,0xbcecff,"igloo"),
        new Site("desertTemples","Desert Temple",2,0xffcf70,"desert_pyramid","desert_temple"),
        new Site("jungleTemples","Jungle Temple",8,0x88df96,"jungle_pyramid","jungle_temple"),
        new Site("huts","Swamp Hut",8,0x88df96,"swamp_hut"),
        new Site("camps","Abandoned Camp",12,0xe8c783,
            "abandoned_camp_bamboo_jungle","abandoned_camp_birch_forest","abandoned_camp_cherry_grove",
            "abandoned_camp_dappled_forest","abandoned_camp_flower_forest","abandoned_camp_forest",
            "abandoned_camp_meadow","abandoned_camp_old_growth_birch_forest","abandoned_camp_old_growth_pine_taiga",
            "abandoned_camp_old_growth_spruce_taiga","abandoned_camp_pale_garden","abandoned_camp_savanna",
            "abandoned_camp_snowy_taiga","abandoned_camp_sparse_jungle","abandoned_camp_swamp",
            "abandoned_camp_taiga","abandoned_camp_windswept_forest","abandoned_camp_wooded_badlands"),
        new Site("trailRuins","Trail Ruins",3,0xe89c70,"trail_ruins"),
        new Site("chambers","Trial Chambers",4,0x65e8ce,"trial_chambers"),
        new Site("cities","Ancient City",7,0x65e8ce,"ancient_city"),
        new Site("mines","Mineshaft",3,0xffcf70,"mineshaft","mineshaft_mesa"),
        new Site("strongholds","Stronghold",5,0xc088ff,"stronghold"),
        new Site("monuments","Ocean Monument",2,0x65e8ce,"monument"),
        new Site("wrecks","Shipwreck",6,0xffcf70,"shipwreck","shipwreck_beached"),
        new Site("oceanRuins","Ocean Ruins",3,0x83cfff,"ocean_ruin_cold","ocean_ruin_warm"),
        new Site("treasure","Buried Treasure",6,0xff847e,"buried_treasure","red_x"),
        new Site("ruined","Ruined Portal",5,0xc088ff,"ruined_portal","ruined_portal_desert","ruined_portal_jungle","ruined_portal_mountain","ruined_portal_nether","ruined_portal_ocean","ruined_portal_swamp"),
        new Site("fortresses","Nether Fortress",7,0xff847e,"fortress"),
        new Site("bastions","Bastion Remnant",6,0xffcf70,"bastion_remnant"),
        new Site("fossils","Nether Fossil",7,0xffede0,"nether_fossil"),
        new Site("endCities","End City",4,0xc088ff,"end_city")
    );
    static final Map<String,Site> BY_ID=new HashMap<>();
    public static boolean knownSite(String id){return BY_ID.containsKey(id);}
    static Opt rule(String key,String name,String hint){
        return o(key,name,hint+" Suggest queues for review. Auto-save adds to Discovered.","Suggest|Auto-save|Ignore");
    }
    public static final Opt[] DISCOVERY;
    static {
        var rules=new ArrayList<>(List.of(
            o("discover","Discovery","Enable the discovery rules below.","Off|On"),
            o("near","Merge within","Ignore nearby repeats in each coordinate.","5|8|12|16|24|32|0|1|2|3"),
            rule("beds","Beds","Sleep in a bed or set your spawn there."),
            rule("portals","Portals","Enter or aim at a Nether or End portal."),
            rule("stones","Lodestones","Aim at a lodestone."),
            on("explore","Visited structures","Enter a generated structure piece. Guests need a 1.17.3+ host or server. Player sharing is independent."),
            // The old mapDiscovery flag defaulted to On and was written even when untouched.
            o("mapSuggestions","Map destinations","Allow maps to suggest or auto-save places before you visit. Compass markers are independent.","Off|On"),
            rule("bells","Bells","Aim at a bell to mark a meeting point, including on servers."),
            rule("spawners","Spawners","Aim at a monster or trial spawner.")
        ));
        for(var site:SITES){
            rules.add(rule(site.key(),site.name(),"Discover this structure on entry or from a supported map marker."));
            for(String id:site.ids())BY_ID.put("minecraft:"+id,site);
        }
        DISCOVERY=rules.toArray(Opt[]::new);
    }
    public static final int PLAYERS=2, WAYPOINTS=5;
    public static final Opt[] APPEARANCE={
            o("theme","Bar theme","Choose a palette. Individual swatches override each theme.","Midnight|Lagoon|Orchid|Parchment|Mono|Contrast|TrailStripe|Evergreen|Sunset"),
            o("background","Background","Subtitle black follows Minecraft's subtitle background opacity. Theme uses the panel color and opacity below.","Theme|Subtitle black|Off"),
            o("opacity","Panel opacity","Opacity for the Theme background. Subtitle black uses Minecraft's own setting.","65|75|85|95|100|0|15|25|35|45|55"),
            on("shadow","Text shadow","Add a drop shadow to improve contrast."),
            on("labelBack","Label panels","Put a background behind marker names and coordinates."),
            o("idle","Idle opacity","Visibility after the idle delay.","35|50|75|0|15"),
    };
    public static final Opt[] COLORS={
            color("panel","Panel color"),color("text","Text color"),color("red","North color"),color("accent","Pointer color"),
            color("person","Player color"),color("destination","Map color"),
    };
    public static final Opt[] POSITION={
            o("scale","HUD scale","Resize the bar, text, markers, and distances together. The preview fits the space available.","100|110|120|125|135|150|175|200|50|60|70|75|80|90"),
            o("width","Width","Width in GUI pixels. Automatically fits the available screen.","240|260|280|320|360|420|500|600|Full|140|160|180|200|220"),
            o("anchor","Anchor","Place the compass along the top or above the hotbar.","Top|Bottom"),
            o("margin","Margin","Distance from the screen edge. Bottom placement reserves room for the hotbar.","8|12|16|20|28|36|44|56|72|88|104|128|0|2|4"),
            o("align","Align","Choose a horizontal anchor point.","Center|Left|Right"),
            o("offset","X offset","Move the compass sideways from its anchor in GUI pixels.","0|4|8|16|24|32|48|64|96|128|-128|-96|-64|-48|-32|-24|-16|-8|-4"),
    };
    public static final Opt[] SOCIAL={
        o("audience","Share with","Restrict distant positions, waypoint sends and pings. Friends sends your list to the relay. Restricted sharing requires a 1.14+ relay. Nearby vanilla tracking is unaffected.","Everyone|Friends|Team|Nobody"),
        o("pingColor","Ping color","Local appearance of sent and received pings.","Mint|Gold|Coral|Violet|Sky|White|Lime|Orange|Cyan"),
        o("pingIcon","Ping icon","Symbol for incoming and local temporary pings.","Star|Flag|Home"+EXTRA_ICONS),
        o("pingSound","Ping sound","All plays a sound for your own and incoming pings. Received plays only incoming pings.","All|Received|Off")
    };
    public static final Opt[] GROUPS={
            o("groupMode","Grouping","Smart opens the strip when you look at it. Strip stays compact. Off keeps only the lead marker.","Smart|Strip|Off"),
            o("overlap","Priority","Choose the first marker and label. Focus prioritizes labels and keeps grouped icons in place.","Waypoints|Nearest|Maps|Players"),
            o("stripIcons","Strip icons","Maximum icons per group. Dots indicate more markers.","4|2|3|5|6"),
            o("lookDelay","Look delay","How long to aim at the group before showing names and distances.","300|0|150|500|750|1000"),
            o("lookAngle","Aim tolerance","How close your view must be to a marker in the group.","4|2|6|8|12"),
            o("groupRows","List rows","Maximum entries when expanded. Available space can reduce this.","5|2|3|4|6|8")
    };
    public static final Opt[][] STUDIO={APPEARANCE,COLORS,POSITION,GROUPS};
    public static final String[] SECTIONS={"Appearance","Colors","Position & size","Marker groups"};
    public static final Opt[][] OPT={
        {
            on("enabled","Show HUD","Show the compass even when nothing is tracked. Toggle it in game with the TrailStripe keybind."),
            o("rows","Label rows","Extra rows let nearby markers show their labels without overlapping.","3|4|5|6|7|8|9|10|0|1|2"),
            o("size","Icon size","Marker diameter in GUI pixels.","10|12|14|16|6|8"),
            o("edge","Off screen","Keep arrows for targets outside the compass view, pin them to the edge, or hide them.","Arrows|Pin|Hide"),
            o("bossGap","Boss bar gap","Keep this many GUI pixels below visible raid and boss bars. Your saved margin is the minimum. Off keeps the original position.","4|6|8|10|12|16|20|24|32|Off|0|2")
        },{
            o("span","View angle","Degrees visible across the bar. 360 shows every direction.","150|180|210|240|270|300|360|60|90|120"),
            o("directions","Directions","Show cardinal or intermediate points, numeric bearings, or just ticks.","8 points|4 points|Degrees|Off"),
            o("ticks","Ticks","Spacing between small tick marks, in degrees.","5|10|15|30|45|Off"),
            o("heading","Heading","Read your exact bearing or facing direction above the center pointer.","Both|Degrees|Direction|Off"),
            o("bearing","Degrees","Compass bearings start at north. Minecraft yaw starts at south.","North 0|Game yaw"),
            o("pointer","Pointer","Choose the center sight shape.","Wedge|Line|Cross|Off"),
            on("north","Mark north","Use the north accent on the north label and tick."),
            o("orientation","Rotation","Follow camera rotation, player yaw or lock north in the middle.","Camera|Player|North"),
            on("line","Baseline","Draw a thin rail under the degree ticks."),
            o("smooth","Smoothing","Compass response time in milliseconds.","50|100|180|300|Off")
        },{
            o("players","Players","Track everyone visible in this dimension, limit markers to your friends or hide all player markers.","All|Friends|Off"),
            o("range","Range","No Limit tracks players across your hosted dimension. Remote servers control which positions they send.","No Limit|16|32|48|64|96|128|192|256|512"),
            o("playerIcon","Icon","Draw a skin portrait, diamond, square or the first letter of the name.","Head|Diamond|Square|Initial"),
            o("playerLabel","Labels","Choose what is printed below a player marker.","Both|Name|Distance|Off"),
            o("playerTint","Color by","Use a stable color per name, team color or one color from HUD Studio.","Name|Team|Fixed"),
            o("vertical","Height","Show the direction or block difference when a player is above or below you.","Arrow|Blocks|Off"),
            o("threshold","Y threshold","Minimum height difference in blocks before showing an altitude indicator.","4|6|8|12|16|24|32|1|2"),
            o("playerLimit","Max players","Prioritize the closest players up to this limit.","12|16|24|32|48|64|1|2|4|6|8"),
            o("hideSneaking","Hide sneaking","Hide crouching players. Invisible and spectator players are always excluded.","Off|On"),
            o("playerDist","Measure","Use horizontal distance or include changes in elevation.","3D|Flat"),
            on("sharePlayers","Share markers","Share pings and distant positions with participants in your dimension on compatible hosts and servers.")
        },{
            o("source","Map source","Inventory checks the 36 main slots and offhand. Hotbar also includes offhand. Held checks both hands.","Inventory|Hotbar|Held|Off"),
            o("mapLabel","Labels","Display the destination type, distance, both, coordinates or no text.","Both|Type|Distance|XZ|Off"),
            o("mapIcon","Map icon","Use the map's own decoration sprite or a simple marker.","Sprite|Diamond|Square"),
            o("targets","Targets","Track all exact decorations, or only the primary exploration target.","All|Primary"),
            on("tooltips","Tooltips","Append exact world X and Z coordinates to the item tooltip, even when tracking is off."),
            on("center","Map center","Calculate exploration map centers when the scale is available."),
            o("mapLimit","Max markers","Maximum number of nearby map targets to draw. Repeated destinations are deduplicated.","12|16|24|32|48|64|1|2|4|6|8"),
            o("mapRange","Map range","Filter map destinations by horizontal distance, in blocks.","All|128|256|512|1000|2000|5000|10000|25000"),
            o("arrival","Hide within","Hide map markers closer than this distance.",HIDE_WITHIN),
            o("mapRefresh","Scan ticks","Ticks between inventory scans. Direction and distance still update each frame.","5|10|20|40|1|2"),
            o("minSize","Far size","Minimum icon size in pixels, capped by Icon size.","6|8|10|12|14"),
            o("shrink","Shrink by","Distance at which markers reach their minimum size. Focus stays full size.","Off|64|128|256|512|1000")
        },{
            o("deathLimit","Death history","Keep this many deaths per dimension. Off stops recording. Permanent waypoints are never pruned.","5|10|15|20|Off|1|2|3|4"),
            o("recover","Clear deaths within","Remove automatic death markers when you return within this 3D distance.","Off|2|4|8|16"),
            on("portalGuide","Dimension guide","Show the original icon and destination dimension. Nether and Overworld bearings use scaled coordinates."),
            o("focusQuick","Focus quick marks","Switch focus to a newly saved quick waypoint.","Off|On"),
            o("alert","On arrival","Signal when entering the focused target radius.","Off|Flash|Sound|Both"),
            o("radius","Arrival radius","Arrival distance in blocks.","5|2|8|16|32"),
            o("delay","Alert cooldown","Seconds between arrival alerts.","10|30|60|2|5")
        },{
            on("marks","Show waypoints","Show saved waypoints, including death and portal markers."),
            o("markLabel","Labels","Choose what appears beneath saved markers.","Both|Name|Distance|Off"),
            o("markRange","Max distance","Limit ordinary waypoints. Focused destinations remain visible.","All|128|256|512|1000|5000|10000"),
            o("markArrival","Hide within","Hide waypoints closer than this distance. Focused waypoints stay visible.",HIDE_WITHIN),
            o("hideLooted","Hide looted","Hide looted waypoints on the compass. Focused destinations remain visible.","Off|On"),
            o("markIcon","Default icon","Used for newly created and quick waypoints.","Flag|Home|Star"+EXTRA_ICONS),
            o("receiveShares","Receive waypoints","Show incoming waypoints in Review. Nothing is saved to your map without your approval.","On|Off"),
            o("pingTime","Ping lifetime","Pings disappear after this many seconds or on leaving the dimension.","15|5|10|30|60|120"),
            on("eta","Travel ETA","Show estimated time to a focused player or waypoint while approaching it.")
        },{
            o("infoLayout","Info placement","Swap the sides of the header or give details their own row above the heading.","Header|Swapped|Own row"),
            o("coords","Coordinates","Show your block position in the compass header.","Off|XZ|XYZ"),
            o("biome","Biome","Show the biome at your feet in the compass header.","Off|On"),
            o("dimInfo","Dimension","Show your current dimension in the compass header.","Off|On"),
            o("chunkInfo","Chunk","Show the X and Z chunk containing your position.","Off|On"),
            o("fade","Idle delay","Seconds before a stationary HUD fades.","Off|2|5|10|20"),
            o("hideChat","Hide in chat","Hide the HUD when typing.","Off|On"),
            o("hideInv","Hide in inventory","Hide in inventories and containers.","Off|On"),
            o("hideMenus","Hide in menus","Hide on all other screens.","Off|On")
        }
    };
    static final Map<String,Opt> FIELDS=new LinkedHashMap<>();
    static {
        for(var page:OPT)register(page);
        for(var page:STUDIO)register(page);
        register(DISCOVERY);
        register(GUIDE);
        register(SOCIAL);
    }
    private static void register(Opt[] options){
        for(var opt:options)if(FIELDS.putIfAbsent(opt.key,opt)!=null)
            throw new IllegalStateException("Duplicate control: "+opt.key);
    }
    private final Map<String,String> values=new LinkedHashMap<>();
    private Set<String> friends=Set.of();
    public void friends(String text){
        var names=new TreeSet<String>();
        for(String word:text.split("[, ]+")){
            if(word.isBlank())continue;
            if(!word.matches("[a-zA-Z0-9_]{1,16}"))throw new IllegalArgumentException("Enter player names separated by commas");
            names.add(word.toLowerCase(Locale.ROOT));
        }
        if(String.join(", ",names).length()>1024)throw new IllegalArgumentException("Friends list too long");
        friends=Collections.unmodifiableSet(names);
        values.put("friendNames",String.join(", ",names));
    }
    public String friendNames(){return values.getOrDefault("friendNames","");}
    public void setFriend(String name,boolean add){
        if(!name.matches("[a-zA-Z0-9_]{1,16}"))throw new IllegalArgumentException("Invalid username");
        var next=new TreeSet<>(friends);
        if(add)next.add(name.toLowerCase(Locale.ROOT));else next.remove(name.toLowerCase(Locale.ROOT));
        friends(String.join(", ",next));
    }
    public boolean friend(String name){return friends.contains(name.toLowerCase(Locale.ROOT));}
    public PlayerSync.Audience waypointFriends(){
        return new PlayerSync.Audience("Friends",friends);
    }
    public PlayerSync.Audience audience(){
        return new PlayerSync.Audience(on("sharePlayers")?get("audience"):"Nobody",is("audience","Friends")&&on("sharePlayers")?friends:Set.of());
    }
    public String focusName(){return values.getOrDefault("followPlayer","");}
    public void follow(String name){set("followPlayer",name);}
    private static String key(String prefix,String name){return prefix+name.toLowerCase(Locale.ROOT);}
    public String alias(String name){return values.getOrDefault(key("alias.",name),"");}
    public String tint(String name){return values.getOrDefault(key("tint.",name),"");}
    public void customize(String name,String nick,String color){
        if(!name.matches("[a-zA-Z0-9_]{1,16}"))throw new IllegalArgumentException("Enter a Minecraft player name");
        if(nick.length()>20||nick.contains("§")||nick.codePoints().anyMatch(c->Character.isISOControl(c)||Character.getType(c)==Character.FORMAT))
            throw new IllegalArgumentException("Use a plain nickname up to 20 characters");
        if(!color.isEmpty()&&!color.matches("#[a-fA-F0-9]{6}"))throw new IllegalArgumentException("Enter #RRGGBB or leave color empty");
        set(key("alias.",name),nick.strip());set(key("tint.",name),color);
    }
    public Dial.Point personalize(Dial.Point p){
        String name=p.name(),nick=alias(name),color=tint(name);
        boolean follow=!focusName().isEmpty()&&focusName().equalsIgnoreCase(name);
        if(nick.isEmpty()&&color.isEmpty()&&!follow)return p;
        return new Dial.Point(true,nick.isEmpty()?name:nick,p.x(),p.y(),p.z(),p.teamColor(),p.icon(),
            follow,color.isEmpty()?-1:Integer.parseInt(color.substring(1),16),name);
    }
    public boolean socialChanged(){
        return !friends.isEmpty()||!focusName().isEmpty()||Arrays.stream(SOCIAL).anyMatch(this::changed)
            ||values.keySet().stream().anyMatch(k->k.startsWith("alias.")||k.startsWith("tint."));
    }
    public void resetSocial(){
        friends("");follow("");for(var o:SOCIAL)reset(o);
        values.keySet().removeIf(k->k.startsWith("alias.")||k.startsWith("tint."));
    }
    public int defaultIcon(){return Arrays.asList(Waypoints.ICONS).indexOf(get("markIcon"));}
    public Settings(){for(var o:FIELDS.values())values.put(o.key,o.values[0]);}
    public Settings copy(){var s=new Settings();s.values.putAll(values);s.friends=friends;return s;}
    public String get(String key){return values.get(key);}
    public boolean is(String key,String value){return value.equals(get(key));}
    public boolean on(String key){return is(key,"On");}
    public int n(String key){return Integer.parseInt(get(key));}
    public void set(String key,String value){
        if(key.equals("followPlayer")||key.matches("(alias|tint)[.][a-z0-9_]{1,16}")){
            if(value.isEmpty())values.remove(key);
            else if(key.equals("followPlayer")?value.matches("[a-zA-Z0-9_]{1,16}"):
                key.startsWith("tint.")?value.matches("#[a-fA-F0-9]{6}"):
                value.length()<=20&&!value.contains("§")&&value.codePoints().noneMatch(c->Character.isISOControl(c)||Character.getType(c)==Character.FORMAT))
                values.put(key,value);
            return;
        }
        if(key.equals("friendNames")){try{friends(value);}catch(IllegalArgumentException ignored){}return;}
        if(key.equals("players")&&(value.equals("Team")||value.equals("Others")))value="All";
        if(key.equals("range")&&value.equals("Loaded"))value="No Limit";
        Opt o=FIELDS.get(key);
        if((key.equals("margin")||key.equals("offset"))&&value.matches("-?[0-9]{1,5}")&&(key.equals("offset")||!value.startsWith("-"))){values.put(key,value);return;}
        if(o!=null && (Arrays.asList(o.values).contains(value) ||
            o.values==SWATCHES && value.matches("#[A-Fa-f0-9]{6}")))values.put(key,value);
    }
    // Keep the stored default at values[0] while displaying numbers in ascending order.
    public static List<String> choices(Opt o){
        var list=new ArrayList<>(Arrays.asList(o.values));
        if(list.stream().anyMatch(v->v.matches("-?[0-9]+")))
            list.sort(Comparator.comparingInt(Settings::order));
        return list;
    }
    private static int order(String v){
        return switch(v){
            case "Off"->Integer.MIN_VALUE;
            case "Full","No Limit","All"->Integer.MAX_VALUE;
            default->Integer.parseInt(v);
        };
    }
    public String adjacent(Opt o,int by){
        var options=choices(o);
        String current=get(o.key);
        int i=options.indexOf(current);
        if(i<0&&(o.key.equals("margin")||o.key.equals("offset"))){
            int pos=-Collections.binarySearch(options,current,Comparator.comparingInt(Settings::order))-1;
            return options.get(Math.floorMod(by>0?pos:pos-1,options.size()));
        }
        if(i<0)i=by>0?-1:0;
        return options.get(Math.floorMod(i+by,options.size()));
    }
    public void step(Opt o,int by){set(o.key,adjacent(o,by));}
    public int changedCount(int page){
        int count=0;
        for(var opt:OPT[page])if(changed(opt))count++;
        if(page==PLAYERS&&socialChanged())count++;
        if(page==WAYPOINTS){
            for(var opt:GUIDE)if(changed(opt))count++;
            for(var opt:DISCOVERY)if(changed(opt))count++;
        }
        return count;
    }
    public void reset(int page){
        for(var opt:OPT[page])reset(opt);
        if(page==PLAYERS)resetSocial();
        if(page==WAYPOINTS){
            for(var opt:DISCOVERY)reset(opt);
            for(var opt:GUIDE)reset(opt);
        }
    }
    public void reset(Opt o){values.put(o.key,o.values[0]);}
    public boolean changed(Opt o){return !is(o.key,o.values[0]);}
    public String label(Opt o){return o.label+": "+display(o,get(o.key));}
    public static String display(Opt o,String v){
        if(o.values==SWATCHES&&v.equals("Theme"))v="Default";
        else if(v.matches("-?[0-9]+"))v+=switch(o.key){
            case "scale","opacity","idle"->"%";
            case "span","ticks","lookAngle"->"°";
            case "bossGap","minSize","width","size","offset","margin"->" px";
            case "smooth","lookDelay"->" ms";
            case "fade","delay","pingTime"->" s";
            case "recoveryRadius","near","shrink","radius","markRange","markArrival","recover","arrival","range","mapRange","threshold"->" m";
            default->"";
        };
        if(v.equals("Both"))v=switch(o.key){
            case "heading"->"Direction + °";
            case "playerLabel"->"Name + distance";
            case "mapLabel"->"Type + distance";
            default->v;
        };
        return v;
    }
    private static int index(String[] choices,String value){
        for(int i=0;i<choices.length;i++)if(choices[i].equals(value))return i;
        return -1;
    }
    public int rgb(String field,int slot){
        String value=get(field);
        if(value.startsWith("#"))return 0xff000000|Integer.parseInt(value,1,value.length(),16);
        int i=index(SWATCHES,value);
        int theme=index(APPEARANCE[0].values,get("theme"));
        return 0xff000000|(i<1?THEMES[theme][slot]:RGB[i]);
    }
    public static Settings read(Path file) {
        Settings s=new Settings();
        if(!Files.exists(file))return s;
        try{
            JsonObject obj=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            // 1.17 moves every two-row profile once, including explicit overrides.
            if(obj.remove("_rowsV117")==null&&obj.has("rows")&&obj.get("rows").isJsonPrimitive()
                &&obj.get("rows").getAsString().equals("2"))obj.remove("rows");
            // A saved baseline lets future releases migrate defaults without changing overrides.
            JsonObject previous=obj.has("_defaults")&&obj.get("_defaults").isJsonObject()
                ?obj.getAsJsonObject("_defaults"):new JsonObject();
            if(!obj.has("_defaults")){
                for(String k:List.of("screenArrow","beacon","smooth","deathLimit","pingSound"))previous.addProperty(k,"Off");
                previous.addProperty("rows","2");
            }
            for(var e:previous.entrySet()){
                String k=e.getKey();
                if(FIELDS.containsKey(k)&&e.getValue().equals(obj.get(k)))obj.remove(k);
            }
            // Older profiles used one rule for the six explorer-map destinations.
            if(obj.has("structures")&&obj.get("structures").isJsonPrimitive()){
                String legacy=obj.get("structures").getAsString();
                if(!legacy.equals("Ignore"))for(String key:List.of("villages","mansions","monuments","chambers","jungleTemples","huts"))s.set(key,legacy);
            }
            // The pre-1.13 cluster switch only governed count badges. Both values start Smart.
            obj.remove("cluster");
            obj.remove("pingRange");
            for(var e:obj.entrySet())if(e.getValue().isJsonPrimitive())s.set(e.getKey(),e.getValue().getAsString());
        }catch(Exception e){System.err.println("[TrailStripe] Using defaults. "+e);}
        return s;
    }
    private static final Set<String> VISUAL=Set.of(
        "scale","anchor","align","offset","margin","width","rows","size","edge","overlap","groupMode","stripIcons","lookDelay","lookAngle","groupRows","bossGap",
        "span","directions","ticks","heading","bearing","pointer","north","coords","infoLayout","biome","chunkInfo","dimInfo","orientation","line","smooth","fade",
        "playerIcon","playerLabel","playerTint","vertical","mapLabel","mapIcon","minSize","shrink",
        "theme","background","opacity","panel","text","red","accent","person","destination","shadow","labelBack","idle",
        "focusMode","focusLabel","markLabel","markIcon");
    // Only HUD Studio controls can cross the preset boundary.
    public Settings devPreset(){
        var draft=copy();
        try(var stream=Settings.class.getResourceAsStream("/dev-preset.json")){
            var preset=JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonObject("studio");
            for(var page:STUDIO)for(var opt:page){
                String v=preset.remove(opt.key()).getAsString();
                draft.set(opt.key(),v);
                if(!draft.is(opt.key(),v))throw new IllegalArgumentException(opt.key());
            }
            if(preset.size()!=0)throw new IllegalArgumentException("Unexpected preset keys");
        }catch(Exception e){throw new IllegalArgumentException("Invalid Dev's Preset",e);}
        return draft;
    }
    public String style(){
        var obj=new JsonObject();
        for(String k:values.keySet())if(VISUAL.contains(k))obj.addProperty(k,get(k));
        return "TS-STYLE-1 "+obj;
    }
    public Settings applyStyle(String text){
        if(text==null||text.length()>8192||!text.startsWith("TS-STYLE-1 "))throw new IllegalArgumentException();
        var obj=JsonParser.parseString(text.substring(11)).getAsJsonObject();
        // Styles exported by 1.5.0 inherit the receiver's current gap.
        if(!obj.has("bossGap"))obj.addProperty("bossGap",get("bossGap"));
        // Earlier presets had no placement or biome, chunk and dimension switches.
        for(String key:List.of("infoLayout","biome","chunkInfo","dimInfo"))
            if(!obj.has(key))obj.addProperty(key,get(key));
        // Old count badges and the old default (no badge) both upgrade to smart grouping.
        if(obj.remove("cluster")!=null){
            for(var opt:GROUPS)if(!obj.has(opt.key))obj.addProperty(opt.key,opt.values[0]);
        }
        if(!obj.keySet().equals(VISUAL))throw new IllegalArgumentException();
        var draft=copy();
        for(String k:VISUAL){
            String v=obj.getAsJsonPrimitive(k).getAsString();
            draft.set(k,v);
            if(!draft.is(k,v))throw new IllegalArgumentException();
        }
        return draft;
    }
    public boolean save(Path path){
        var json=new GsonBuilder().setPrettyPrinting().create();
        var profile=json.toJsonTree(values).getAsJsonObject();
        var defaults=new JsonObject();
        for(var opt:FIELDS.values())defaults.addProperty(opt.key,opt.values[0]);
        profile.add("_defaults",defaults);
        profile.addProperty("_rowsV117",true);
        return write(path,json.toJson(profile));
    }
    public static boolean write(Path path,String content){
        try{
            Files.createDirectories(path.getParent());
            Path tmp=Files.createTempFile(path.getParent(),"wayfinder-",".tmp");
            try{
                Files.writeString(tmp,content);
                try{Files.move(tmp,path,ATOMIC_MOVE,REPLACE_EXISTING);}
                catch(AtomicMoveNotSupportedException e){Files.move(tmp,path,REPLACE_EXISTING);}
            }finally{Files.deleteIfExists(tmp);}
            return true;
        }catch(IOException e){System.err.println("[TrailStripe] Could not save "+e);return false;}
    }
}

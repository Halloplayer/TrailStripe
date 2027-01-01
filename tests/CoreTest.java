package wayfinder;
import java.nio.file.*;
import java.util.*;

public class CoreTest implements Dial.Canvas {
    int w,h,n;
    Map<String,int[]> positions=new HashMap<>();
    List<String> texts=new ArrayList<>();
    public int width(){return w;}
    public int height(){return h;}
    public void rect(int x,int y,int width,int height,int argb){
        if(x<0||y<0||x+width>w||y+height>h)throw new AssertionError("Offscreen "+x+" "+y+" "+width+" "+height);
        n++;
    }
    public void text(String t,int x,int y,int c,boolean shadow){positions.put(t,new int[]{x,y});texts.add(t);rect(x,y,measure(t),8,c);}
    public int measure(String t){return t.length()*6;}
    public void icon(Object icon,boolean player,int x,int y,int size){rect(x,y,size,size,0);}
    static void checkSocial(Path path)throws Exception{
        var s=new Settings();
        s.friends("Alex, Steve");
        for(String mode:List.of("Friends","Team","Nobody","Everyone")){
            s.set("audience",mode);
            var wire=io.netty.buffer.Unpooled.buffer();
            s.audience().write(wire);
            var audience=PlayerSync.Audience.read(wire);
            assert audience.equals(s.audience())&&wire.readableBytes()==0;
            wire.release();
            assert audience.allows("ALEX",false)==(mode.equals("Everyone")||mode.equals("Friends"));
            assert audience.allows("Other",true)==(mode.equals("Everyone")||mode.equals("Team"));
            assert audience.allows("Other",false)==mode.equals("Everyone");
            if(!mode.equals("Friends"))assert audience.names().isEmpty();
        }
        s.set("audience","Everyone");
        var one=new PlayerSync.Audience("Friends",Set.of("alex"));
        for(var choice:List.of(one,s.waypointFriends(),s.audience())){
            var buf=io.netty.buffer.Unpooled.buffer();
            choice.write(buf);
            var decoded=PlayerSync.Audience.read(buf);
            assert s.audience().permitsShare(decoded,"Alex",false);
            assert s.audience().permitsShare(decoded,"Steve",false)==(choice!=one);
            assert s.audience().permitsShare(decoded,"Outsider",true)==choice.mode().equals("Everyone");
            buf.release();
        }
        s.set("audience","Team");
        assert !s.audience().permitsShare(one,"Alex",false);
        assert s.audience().permitsShare(one,"Alex",true);
        assert !s.audience().permitsShare(one,"Steve",true);
        s.set("audience","Nobody");
        s.set("sharePlayers","Off");assert !s.audience().allows("Alex",true);
        s.follow("Alex");s.customize("alex","Buddy","#12AB34");
        s.set("range","16");s.set("playerLabel","Off");s.set("edge","Hide");
        s.set("pingIcon","Heart");s.set("pingColor","Gold");
        Path file=path.resolve("social.json");
        assert s.save(file);
        s=Settings.read(file);
        var buddy=s.personalize(new Dial.Point(true,"Alex",0,64,-1000,0,"skin"));
        assert buddy.following()&&buddy.tint()==0x12ab34&&buddy.name().equals("Buddy");
        assert Dial.arrange(s,List.of(buddy),0,64,0,0).size()==1;
        s.set("players","Off");assert Dial.arrange(s,List.of(buddy),0,64,0,0).isEmpty();
        assert !s.style().contains("Buddy")&&!s.style().contains("alex");
        var stars=new Navigation.Pings();
        stars.put(1,2,3,15,0,s);
        var list=new ArrayList<Dial.Point>();stars.append(list,1);
        assert ((Waypoints.Mark)list.getFirst().icon()).icon()==9;
        stars.put(1,2,3,15,1);list.clear();stars.append(list,2);assert list.size()==1;
        s.reset(Settings.PLAYERS);assert !s.socialChanged();
        var a=new Waypoints.Mark("Farm",10,62,-200,0x112233,2,true).grouped("Bases");
        var b=new Waypoints.Mark("Home",12,null,28,0xffbb33,1,true).grouped("Bases");
        String dim="minecraft:overworld";
        String text=Navigation.Bundle.export(dim,"Bases",List.of(a,b,b.grouped("Other"),
            new Waypoints.Mark("Secret",3,null,5,0,1,false).grouped("Bases"),
            new Waypoints.Mark("Death",6,null,7,0,1,true,false,42).grouped("Bases")));
        assert !text.contains("Secret")&&!text.contains("Death");
        var batch=Navigation.Bundle.preview(text,dim);
        assert batch.equals(List.of(a,b));
        var target=new Waypoints.Book(path,"imports",dim);
        assert target.importGroup(batch)==2&&target.importGroup(batch)==0;
        assert new Waypoints.Book(path,"imports",dim).all().size()==2;
        for(String invalid:List.of(text+"\ninvalid",text.replace(dim,"minecraft:the_end"),"invalid")){
            try{Navigation.Bundle.preview(invalid,dim);throw new AssertionError();}
            catch(IllegalArgumentException expected){}
        }
    }
    static void checkArt(Path dir)throws Exception{
        var first=dir.resolve("sender");
        Waypoints.loadLocal(first);
        var bits=new int[]{0,0,273,443,511,511,511,0,0};
        assert Waypoints.iconName(9).equals("Heart")&&Waypoints.iconName(10).equals("Crown");
        assert java.util.Arrays.equals(bits,Waypoints.pixels(10,false));
        assert java.util.Arrays.stream(Waypoints.QUICK_ICONS).mapToObj(Waypoints::iconName).toList().equals(
            List.of("Home","Flag","Star","Pickaxe","Gem","Portal","Chest","Skull","Heart"));
        var seen=new java.util.HashSet<Integer>();
        var shapes=new java.util.HashSet<String>();
        for(var row:Waypoints.GALLERY){
            assert row.length==8;
            for(int id:row){
                assert seen.add(id);
                int[] pixels=Waypoints.pixels(id,true);
                assert pixels.length==9&&java.util.Arrays.stream(pixels).allMatch(v->v>=0&&v<=511);
                assert shapes.add(java.util.Arrays.toString(pixels));
                var marker=new Waypoints.Mark("Test",1,2,3,123,id,true);
                var wire=new Navigation.Share("minecraft:overworld",marker).text();
                assert Navigation.Share.parseText(wire).mark().equals(marker);
            }
        }
        assert seen.size()==Waypoints.ICONS.length;
        var settings=new Settings();
        settings.set("markIcon","Crown");settings.set("pingIcon","Crown");
        assert settings.defaultIcon()==10&&settings.is("pingIcon","Crown");
        var crown=new Waypoints.Mark("Capital",7,8,9,123,10,true);
        var share=new Navigation.Share("minecraft:overworld",crown);
        assert Navigation.Share.parseText(share.text()).mark().equals(crown);
        int id=Waypoints.createIcon(first,"Tiara",bits);
        Waypoints.loadLocal(first);
        var art=Waypoints.artwork(id);
        assert Waypoints.Artwork.parse(art.code()).equals(art);
        for(String bad:List.of("",art.code()+"!",art.code().replace("111","fff"),"[TSI1:"+"0".repeat(27)+":YQ]")){
            try{Waypoints.Artwork.parse(bad);throw new AssertionError(bad);}catch(IllegalArgumentException expected){}
        }
        var mark=new Waypoints.Mark("Camp",3,4,5,123,id,true);
        String dim="minecraft:overworld";
        String wire=new Navigation.Share(dim,mark).text();
        String group=Navigation.Bundle.export(dim,"Camp",List.of(mark.grouped("Camp")));
        var dest=dir.resolve("receiver");
        Waypoints.loadLocal(dest);
        int prior=Waypoints.createIcon(dest,"Tiara",new int[]{1,0,0,0,0,0,0,0,0});
        var received=PlayerSync.parseShare(wire,dim);
        assert received!=null&&received.mark().art().equals(art);
        assert Waypoints.libraryIds().size()==1;
        var book=new Waypoints.Book(dir,"world",dim);
        book.change(-1,received.mark().rename("Mine").forReview(true));
        var accepted=book.all().getFirst();
        assert !accepted.visible()&&accepted.art()==null&&accepted.iconLabel().equals("Tiara 2");
        assert java.util.Arrays.equals(bits,Waypoints.pixels(accepted.icon(),false));
        assert Waypoints.pixels(prior,false)[0]==1;
        assert book.importGroup(Navigation.Bundle.preview(group,dim))==1;
        assert Waypoints.libraryIds().size()==2;
        Waypoints.loadLocal(dest);
        assert Waypoints.iconName(accepted.icon()).equals("Tiara 2");
        var profile=dir.resolve("settings.json");
        for(int count:new int[]{0,1,2,3}){
            Files.writeString(profile,"{\"rows\":\""+count+"\",\"_defaults\":{\"rows\":\"3\"}}");
            assert Settings.read(profile).n("rows")==(count==2?3:count);
        }
    }
    static void checkBatch(Path dir)throws Exception{
        var book=new Waypoints.Book(dir,"here","minecraft:overworld");
        var a=new Waypoints.Mark("Camp",3,60,45,0xaceee1,10,true).grouped("North");
        var b=new Waypoints.Mark("Mine",7,20,45,0xff8844,3,false);
        var c=new Waypoints.Mark("Camp 2",14,67,50,123,9,true).until(System.currentTimeMillis()+60000);
        book.change(-1,c);book.change(-1,b);book.change(-1,a);
        book.focus(0);
        var targets=Set.of(0,2);
        var stale=book.all();
        book.batch(stale,targets,Waypoints.Book.Action.LOOT,"");
        assert book.target().looted()&&book.all().get(2).looted()&&!book.all().get(1).looted();
        var filter=new Waypoints.Book.Filter("Visible","Looted","Permanent",10);
        assert book.filtered("camp","North",Waypoints.Book.Order.PRIORITY,0,0,0,filter).equals(List.of(0));
        assert new Waypoints.Book.Filter("Hidden","Unlooted","Permanent",-1).matches(b);
        assert new Waypoints.Book.Filter("Any","Any","Temporary",-1).matches(c);
        try{book.batch(stale,targets,Waypoints.Book.Action.DELETE,"");throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        assert book.undoCount()==0&&book.all().size()==3;
        var settings=new Settings();
        assert !settings.on("hideLooted");
        settings.set("hideLooted","On");
        var pins=Dial.arrange(settings,book.points(),0,64,0,0);
        assert pins.size()==1&&pins.getFirst().point().icon()==book.target();
        book.batch(book.all(),targets,Waypoints.Book.Action.COLOR,"#11CC88");
        book.batch(book.all(),targets,Waypoints.Book.Action.GROUP,"Explored");
        assert book.target().rgb()==0x11cc88&&book.target().icon()==10&&book.target().group().equals("Explored");
        assert book.all().get(1).equals(b)&&book.all().get(2).expiresAt()==c.expiresAt();
        book.batch(book.all(),targets,Waypoints.Book.Action.HIDE,"");
        assert book.target()==null&&book.points().isEmpty();
        book.batch(book.all(),targets,Waypoints.Book.Action.SHOW,"");
        assert book.points().size()==2;
        book.batch(book.all(),targets,Waypoints.Book.Action.UNLOOT,"");
        var before=book.all();
        book.batch(before,targets,Waypoints.Book.Action.DELETE,"");
        assert book.all().equals(List.of(b))&&book.undoCount()==2;
        assert book.undoDelete(0)==2&&book.all().equals(before);
        book.change(1,null);book.change(-1,a);
        assert book.undoDelete(0)==1&&book.all().contains(a)&&book.all().contains(b);
        assert new Waypoints.Book(dir,"here","minecraft:overworld").all().equals(book.all());
        book.change(book.all().indexOf(b),null);book.change(-1,b);
        assert book.undoDelete(0)==0&&book.undoCount()==0;
        book.change(book.all().size()-1,null);
        assert book.undoDelete(Long.MAX_VALUE)==0;
    }
    public static void main(String[] args)throws Exception{
        checkBatch(Files.createTempDirectory("batch"));
        checkArt(Files.createTempDirectory("shared-icons"));

        var originalProfile=new Settings();
        originalProfile.set("coords","XYZ");originalProfile.set("pingSound","Off");originalProfile.friends("Buddy");
        originalProfile.set("scale","150");
        var presetPreview=originalProfile.devPreset();
        assert originalProfile.n("scale")==150;
        var studioKeys=new java.util.HashSet<String>();
        Settings reference=null;
        if(args.length>0){
            assert Files.isRegularFile(Path.of(args[0]));
            reference=Settings.read(Path.of(args[0]));
        }
        for(var section:Settings.STUDIO)for(var opt:section){
            studioKeys.add(opt.key());
            if(reference!=null)assert reference.get(opt.key()).equals(presetPreview.get(opt.key())):"Refresh Dev's Preset: "+opt.key();
        }
        for(var key:Settings.FIELDS.keySet())if(!studioKeys.contains(key))assert originalProfile.get(key).equals(presetPreview.get(key));
        assert originalProfile.friendNames().equals(presetPreview.friendNames());
        if(reference!=null)System.out.println("Verified Dev's Preset against local Studio settings");
        CoreTest c=new CoreTest();c.w=320;c.h=240;
        var s=new Settings();
        for(var page:Settings.OPT) for(var opt:page){
            assert !s.changed(opt)&&s.label(opt).startsWith(opt.label()+": ");
            s.step(opt,1);
            assert s.changed(opt)&&s.label(opt).startsWith(opt.label()+": ");
            s.reset(opt);assert !s.changed(opt);
        }
        var hideDistances=List.of("Off","2","4","5","8","10","16","32","64");
        for(String key:List.of("arrival","markArrival")){
            var setting=Settings.FIELDS.get(key);
            assert Settings.choices(setting).equals(hideDistances);
            assert s.is(key,"Off");
        }
        // All settings screens share the same ordered choices, directions and reset semantics.
        for(var opt:Settings.FIELDS.values()){
            var choices=Settings.choices(opt);
            if(Settings.iconOption(opt))assert choices.size()==Waypoints.ICONS.length&&choices.containsAll(java.util.Arrays.asList(Waypoints.ICONS));
            else assert choices.size()<=21 : "Value picker needs another page: "+opt.key();
            assert new HashSet<>(choices).size()==choices.size();
            int last=Integer.MIN_VALUE;
            for(int i=0;i<choices.size();i++){
                String choice=choices.get(i);
                if(choice.matches("-?[0-9]+")){
                    assert Integer.parseInt(choice)>last:opt.key();
                    last=Integer.parseInt(choice);
                }
                s.set(opt.key(),choice);
                assert s.label(opt).equals(opt.label()+": "+Settings.display(opt,choice));
                assert s.adjacent(opt,1).equals(choices.get((i+1)%choices.size()));
                s.step(opt,-1);
                assert s.get(opt.key()).equals(choices.get(Math.floorMod(i-1,choices.size())));
                s.step(opt,1);
                assert s.is(opt.key(),choice);
            }
            s.reset(opt);assert !s.changed(opt)&&s.is(opt.key(),opt.values()[0]);
        }
        // Exercise both panel layouts at the column breakpoint and across GUI scales.
        for(int width:new int[]{320,356,357,386,465,466,480,640,854,1280})
            for(int height=240;height<=1080;height++){
                for(int rows:new int[]{UiLayout.PAGE_ROWS,7,10,11,12}){
                    var panel=UiLayout.panel(width,height,rows);
                    assert panel.width()<=width-12&&panel.top()>=2;
                    assert panel.tabs()-panel.top()>=(rows<=7?74:25)&&panel.pitch()>=(rows<=7?16:14);
                    assert panel.footer()==panel.tabs()+22+rows*panel.pitch();
                    assert panel.footer()+19<=height;
                    assert panel.width()/panel.columns()-3-82>=140;
                }
                var area=UiLayout.waypoints(height);
                assert area.capacity()>=9&&area.top()+area.footer()+19<=height;
                assert area.footer()>=46+area.capacity()*UiLayout.ROW+17;
            }
        assert Settings.PAGES.length==Settings.OPT.length;
        assert !Arrays.asList(Settings.PAGES).contains("Style");
        var controls=new HashSet<String>();
        for(var sections:List.of(Settings.OPT,Settings.STUDIO,new Settings.Opt[][]{Settings.DISCOVERY,Settings.GUIDE,Settings.SOCIAL}))
            for(var section:sections)for(var opt:section)assert controls.add(opt.key()):opt.key();
        assert controls.size()==129&&!controls.contains("pingRange");
        assert controls.equals(Settings.FIELDS.keySet());
        var tabs=new Settings();
        tabs.set("discover","On");tabs.set("beds","Ignore");tabs.set("beacon","Off");
        tabs.friends("Alex");
        assert tabs.changedCount(Settings.WAYPOINTS)==3&&tabs.changedCount(2)==1;
        tabs.reset(Settings.WAYPOINTS);
        assert tabs.changedCount(Settings.WAYPOINTS)==0&&tabs.changedCount(2)==1;
        tabs.reset(2);
        assert tabs.friendNames().isEmpty()&&tabs.changedCount(2)==0;
        var marker=Waypoints.create("Camp","-13","78","-80","#ffaa00",1,true);
        var data=List.of(new Dial.Point(true,"Alex",9,85,-10,0x5577aa,"skin"),new Dial.Point(false,"Trial Chambers",-20,0,-12,-1,"sprite"),marker.point());
        var path=Files.createTempDirectory("wayfinder-test");
        var profile=path.resolve("legacy-profile.json");
        assert new Settings().is("pingSound","All");
        Files.writeString(profile,"""
            {"pingSound":"Off","_defaults":{"pingSound":"Off"}}
            """);
        assert Settings.read(profile).is("pingSound","All");
        Files.writeString(profile,"""
            {"pingSound":"Received","_defaults":{"pingSound":"Off"}}
            """);
        assert Settings.read(profile).is("pingSound","Received");
        Files.writeString(profile,"""
            {"pingSound":"Off","beacon":"Beam","screenArrow":"Off","smooth":"Off","deathLimit":"Off","rows":"2","scale":"80"}
            """);
        var migratedDefaults=Settings.read(profile);
        assert migratedDefaults.is("pingSound","All");
        migratedDefaults.set("pingSound","Off");
        assert migratedDefaults.is("beacon","Icon")&&migratedDefaults.on("screenArrow")&&migratedDefaults.n("smooth")==50;
        assert migratedDefaults.n("deathLimit")==5&&migratedDefaults.n("rows")==3&&migratedDefaults.n("scale")==80;
        migratedDefaults.set("smooth","Off");migratedDefaults.set("screenArrow","Off");migratedDefaults.set("beacon","Off");
        migratedDefaults.set("deathLimit","Off");migratedDefaults.set("rows","2");assert migratedDefaults.save(profile);
        var chosen=Settings.read(profile);
        assert chosen.is("pingSound","Off");
        assert chosen.is("smooth","Off")&&!chosen.on("screenArrow")&&chosen.is("beacon","Off");
        assert chosen.is("deathLimit","Off")&&chosen.n("rows")==2;
        var vault=new Waypoints.Book(path.resolve("loot"),"vault","minecraft:overworld");
        vault.change(-1,marker.rename("Ancient City (Looted)").grouped("Finds").until(System.currentTimeMillis()+900000));
        vault=new Waypoints.Book(path.resolve("loot"),"vault","minecraft:overworld");
        var relic=vault.all().getFirst();
        assert relic.name().equals("Ancient City")&&relic.looted()&&relic.group().equals("Finds")&&relic.expiresAt()>0;
        assert relic.focus(true).toggle().looted()&&!relic.looted(false).looted();
        assert vault.filtered("looted",null,Waypoints.Book.Order.PRIORITY,0,0,0).size()==1;
        for(int death=0;death<7;death++)vault.death(death,90,3,5);
        assert vault.all().size()==6&&vault.latestDeath().x()==6&&vault.all().get(4).x()==2;
        vault.focus(0);
        assert vault.target().deathTime()>0&&vault.target().project("minecraft:overworld").icon()==7;
        assert vault.target().project("minecraft:overworld").name().startsWith("Overworld");
        vault.clearFocus();assert vault.target()==null;
        var moving=new Journey();
        for(int step=0;step<6;step++)moving.sample(new Waypoints.Mark("Scout",100+step,64,0,1,1,true),"Scout",step*3,64,0,step*300000000L);
        assert !moving.eta.isBlank();
        moving.sample(marker,"",0,64,0,2000000000L);assert moving.eta.isEmpty();
        checkSocial(Files.createDirectory(path.resolve("social")));
        var icons=path.resolve("icons");
        int[] originalArt=Waypoints.pixels(1,true);
        int[] art=originalArt.clone();art[0]^=1;
        assert !Waypoints.savePixels(icons,1,new int[9]);
        assert Waypoints.savePixels(icons,1,art);
        art[1]=0;
        assert Waypoints.pixels(1,false)[1]==originalArt[1];
        Waypoints.loadLocal(icons);
        assert Waypoints.edited(1)&&Waypoints.pixels(1,false)[0]==(originalArt[0]^1);
        assert Waypoints.savePixels(icons,1,originalArt);
        Waypoints.loadLocal(icons);
        assert !Waypoints.edited(1)&&Arrays.equals(originalArt,Waypoints.pixels(1,false));
        Files.writeString(icons.resolve("flag.txt"),"bad data");
        Waypoints.loadLocal(icons);assert !Waypoints.edited(1);
        var paletteTest=new Settings();
        assert Settings.THEMES.length==Settings.APPEARANCE[0].values().length;
        for(String theme:Settings.APPEARANCE[0].values()){
            paletteTest.set("theme",theme);
            for(int i=0;i<6;i++)assert (paletteTest.rgb(Settings.COLORS[i].key(),i)>>>24)==255;
            assert new Settings().applyStyle(paletteTest.style()).is("theme",theme);
        }
        var settings=new Settings();
        var look=new Dial.Look();
        var crowded=List.of(new Dial.Point(true,"Rin",0,64,-82,-1,"skin"),
            new Dial.Point(true,"Kai",0,64,-85,-1,"skin2"),
            new Waypoints.Mark("Home",0,null,-84,0xffcf70,1,true).point(),
            new Waypoints.Mark("Portal",0,null,-870,0xce90ff,5,true).point());
        assert settings.n("rows")==3;
        for(int r=0;r<=10;r++){
            settings.set("rows",""+r);
            assert settings.n("rows")==r;
        }
        settings.set("rows","0");
        // Adjacent strip icons are 15 pixels apart on the default 240px compass.
        // Looking ten degrees off the true bearing must still hit a displaced icon.
        for(var orientation:List.of("North","Player")){
            var strip=new Settings();
            strip.set("orientation",orientation);
            strip.set("rows","0");
            for(int offset:new int[]{-10,10}){
                var dwell=new Dial.Look();
                for(int ms:new int[]{0,300}){
                    c.texts.clear();
                    Dial.render(strip,c,0,64,0,180+offset,crowded,-1,dwell,ms*1_000_000L);
                    assert c.texts.contains("Rin 82m")== (ms==300):c.texts;
                }
            }
        }
        // A displayed slot, including an aliased player, stays targetable across toggles.
        for(var mode:List.of("Smart","Strip"))for(var rotation:List.of("North","Player"))
        for(var priority:List.of("Players","Waypoints")){
            var options=new Settings();
            options.set("orientation",rotation);options.set("groupMode",mode);options.set("overlap",priority);
            options.customize("Guest","Scout","");
            var guest=new Dial.Point(true,"Guest",0,64,-50,-1,"skin");
            var home=new Waypoints.Mark("Home",0,null,-75,0xffcf70,1,true);
            var dwell=new Dial.Look();
            boolean playerSlot=priority.equals("Waypoints");
            long tick=1_000_000_000L;
            for(boolean on:new boolean[]{false,true,false}){
                options.follow(on&&playerSlot?"Guest":"");
                var pair=List.of(options.personalize(guest),home.focus(on&&!playerSlot).point());
                Dial.render(options,c,0,64,0,190,pair,-1,dwell,tick);
                var hit=dwell.hovered(tick);
                assert hit!=null && (playerSlot?hit.playerName().equals("Guest"):hit.mark().equals(home.focus(on))):hit;
                assert dwell.hovered(tick+300_000_000L)==null;
                tick+=100_000_000L;
            }
            Dial.render(options,c,0,64,0,170,crowded,-1,dwell,tick);
            assert dwell.hovered(tick)!=null;
            Dial.render(options,c,0,64,0,170,List.of(),-1,dwell,tick+1);
            assert dwell.hovered(tick+1)==null;
        }
        var homes=crowded.subList(2,4);
        var houseLook=new Dial.Look();
        for(int ms:new int[]{0,300}){
            c.texts.clear();
            Dial.render(settings,c,0,64,0,190,homes,-1,houseLook,ms*1_000_000L);
            assert c.texts.contains("Portal 870m")==(ms==300):c.texts;
        }
        for(int ms:new int[]{0,299,300,330,460}){
            c.texts.clear();
            Dial.render(settings,c,0,64,0,ms>300?220:180,crowded,-1,look,ms*1_000_000L);
            assert c.texts.contains("Rin 82m")== (ms==300||ms==330):c.texts;
            if(ms==300)assert c.texts.contains("Portal 870m")&&c.texts.contains("Kai 85m"):c.texts;
        }
        settings.set("lookDelay","0");settings.set("groupRows","2");
        for(String anchor:List.of("Top","Bottom"))for(String mode:List.of("Off","Strip","Smart")){
            settings.set("groupMode",mode);settings.set("anchor",anchor);
            c.texts.clear();
            Dial.render(settings,c,0,64,0,180,crowded,-1,look,800000000L);
            assert c.texts.stream().anyMatch(t->t.endsWith("m …"))==mode.equals("Smart"):c.texts;
            assert !c.texts.contains("4");
        }
        settings.set("anchor","Top");
        settings.set("groupRows","5");
        settings.set("orientation","North");
        settings.set("overlap","Players");
        settings.set("rows","1");
        settings.set("playerLabel","Both");
        settings.set("groupMode","Strip");
        c.texts.clear();
        Dial.render(settings,c,0,64,0,180,crowded,-1,look,900000000L);
        assert c.texts.contains("Rin 82m")&&!c.texts.contains("Kai 85m"):c.texts;
        settings.set("groupMode","Smart");
        var withFocus=new ArrayList<>(crowded);
        withFocus.add(new Waypoints.Mark("Goal",0,null,-88,0xffff88,1,true).focus(true).point());
        c.texts.clear();
        Dial.render(settings,c,0,64,0,180,withFocus,-1,look,950000000L);
        assert c.positions.get("Goal 88m")[1]>c.positions.get("Rin 82m")[1]:c.texts;
        settings.set("focusMode","Solo");
        c.texts.clear();
        Dial.render(settings,c,0,64,0,180,withFocus,-1,look,990000000L);
        assert c.texts.contains("Goal 88m")&&!c.texts.contains("Rin 82m"):c.texts;
        settings.set("players","Off");
        c.texts.clear();
        Dial.render(settings,c,0,64,0,180,crowded,-1,look,1000000000L);
        assert !c.texts.contains("Rin 82m")&&c.texts.contains("Portal 870m"):c.texts;
        var oldConfig=path.resolve("previous.json");
        Files.writeString(oldConfig,"{\"theme\":\"Orchid\",\"background\":\"Subtitle black\",\"opacity\":\"55\",\"scale\":\"125\",\"text\":\"#ABCDEF\",\"offset\":\"-17\"}");
        for(String badge:List.of("On","Off")){
            Path legacy=path.resolve("legacy-"+badge+".json");
            Files.writeString(legacy,"{\"cluster\":\""+badge+"\",\"overlap\":\"Players\",\"rows\":\"0\"}");
            var migrated=Settings.read(legacy);
            assert migrated.is("groupMode","Smart")&&migrated.is("overlap","Players")&&migrated.n("rows")==0;
            migrated.set("groupMode","Strip");
            assert migrated.save(legacy)&&Settings.read(legacy).is("groupMode","Strip");
            assert migrated.applyStyle(migrated.style()).is("groupMode","Strip");
        }
        var previous=Settings.read(oldConfig);
        assert previous.is("theme","Orchid")&&previous.is("text","#ABCDEF")&&previous.n("scale")==125;
        assert previous.n("opacity")==55&&previous.n("offset")==-17&&previous.is("background","Subtitle black");
        var restored=new Settings().applyStyle(previous.style());
        var oldStyle=com.google.gson.JsonParser.parseString(previous.style().substring(11)).getAsJsonObject();
        for(String key:List.of("infoLayout","biome","chunkInfo","dimInfo"))oldStyle.remove(key);
        oldStyle.addProperty("cluster","Off");
        for(var opt:Settings.GROUPS)if(!opt.key().equals("overlap"))oldStyle.remove(opt.key());
        var upgraded=new Settings();
        upgraded.set("infoLayout","Swapped");upgraded.set("biome","On");
        upgraded.set("groupMode","Off");
        var presetUpgrade=upgraded.applyStyle("TS-STYLE-1 "+oldStyle);
        assert presetUpgrade.is("groupMode","Smart");
        assert presetUpgrade.is("infoLayout","Swapped")&&presetUpgrade.on("biome")&&presetUpgrade.is("theme","Orchid");
        for(var section:Settings.STUDIO)for(var opt:section)
            assert restored.is(opt.key(),previous.get(opt.key()));
        previous.reset(0);
        assert previous.n("scale")==125&&previous.is("theme","Orchid");
        var book=new Waypoints.Book(path,"singleplayer","overworld");
        book.change(-1,marker);
        assert new Waypoints.Book(path,"singleplayer","overworld").all().equals(List.of(marker));
        assert new Waypoints.Book(path,"singleplayer","nether").points().isEmpty();
        assert new Waypoints.Book(path,"server","overworld").points().isEmpty();
        assert Waypoints.create("Tower","8","","-5","aaffff",3,true).y()==null;
        book.change(0,marker.toggle());assert book.points().isEmpty();
        book.change(0,null);assert book.all().isEmpty();
        var travel=new Waypoints.Book(path,"route","minecraft:overworld");
        travel.change(-1,marker);
        travel.focus(0);
        assert travel.target().focused();
        var projected=travel.target().project(travel.dimension);
        assert projected.x()==-2&&projected.z()==-10&&projected.y()==null;
        assert projected.project("minecraft:the_nether").x()==-16;
        assert projected.project("minecraft:the_end")==null;
        var q=travel.quick(100,50,100);
        assert travel.quick(100,50,100).equals(q)&&travel.all().size()==2;
        travel.focus(0);
        travel=new Waypoints.Book(path,"route","minecraft:overworld");
        assert travel.target().name().equals(q.name())&&!travel.all().get(1).focused();
        travel.death(12,56,1,0);assert travel.all().size()==2;
        travel.death(12,56,1,2);travel.death(18,56,1,2);travel.death(28,56,1,2);
        assert travel.all().size()==4&&travel.all().get(1).x()==18;
        travel.recover(28,100,1,4);assert travel.all().size()==4;
        travel.recover(28,56,1,4);assert travel.all().size()==3;
        travel.change(0,marker);travel.recover(-13,78,-80,16);
        assert travel.all().size()==3&&!travel.hasDeaths();
        var focusConfig=new Settings();
        focusConfig.set("edge","Hide");focusConfig.set("rows","0");focusConfig.set("focusMode","Solo");
        Dial.render(focusConfig,c,0,50,0,180,travel.points(),-1);
        assert c.texts.stream().anyMatch(t->t.contains("Mark 100"));
        travel.focus(1);assert travel.target()==null;
        Files.writeString(travel.file,"[{'name':'Legacy','x':3,'z':6,'visible':true}]".replace((char)39,(char)34));
        var legacy=new Waypoints.Book(path,"route","minecraft:overworld");
        assert legacy.all().size()==1&&!legacy.hasDeaths()&&legacy.target()==null;
        for(String invalid:List.of("","word","30000001","-2147483648")){
            try{Waypoints.create("Test",invalid,"","-55","#aabb00",0,true);throw new AssertionError(invalid);}
            catch(IllegalArgumentException expected){}
        }
        Dial.render(s,c,0,64,0,180,List.of(),-1);
        assert c.texts.contains("N 0°")&&c.n>20;
        assert Dial.bearing(10,0,0)==-90&&Dial.bearing(0,-10,179)==1&&Dial.bearing(0,-10,-179)==-1;
        assert !Dial.accept(s,true,true,false,false,false);
        assert !Dial.accept(s,false,true,false,true,false);
        assert !Dial.accept(s,false,true,true,false,false);
        assert Dial.accept(s,false,true,false,false,true);
        s.set("hideSneaking","On");
        assert !Dial.accept(s,false,true,false,false,true);
        assert Dial.accept(s,false,true,false,false,false);
        var range=new Settings();
        var distant=List.of(new Dial.Point(true,"Guest",1200,64,2000,0x55ff55,null));
        assert range.is("range","No Limit")&&Dial.arrange(range,distant,0,64,0,0).size()==1;
        range.set("range","512");
        assert Dial.arrange(range,distant,0,64,0,0).isEmpty();
        range.set("range","Loaded");
        assert range.is("range","No Limit");
        range.set("hideSneaking","Off");
        assert Dial.accept(range,false,true,false,false,true);
        assert !Dial.accept(range,false,true,false,true,true);
        range.set("range","16");range.reset(2);
        assert range.is("range","No Limit")&&!range.on("hideSneaking");
        for(String legacyFilter:List.of("Team","Others")){
            s.set("players","Friends");s.set("audience","Team");
            s.set("players",legacyFilter);
            assert s.is("players","All")&&s.is("audience","Team");
        }
        s.set("audience","Everyone");
        s.set("source","Off");s.set("person","#12A4bc");
        s.set("players","Off");
        c.texts.clear();
        Dial.render(s,c,0,64,0,180,data,-1);
        assert c.texts.stream().anyMatch(t->t.startsWith("Camp "));
        assert Dial.arrange(s,data,0,64,0,180).size()==1;
        Path file=Path.of("core-test/config.json");
        s.set("arrival","4");
        s.set("markArrival","64");
        assert s.save(file);
        var saved=Settings.read(file);
        assert saved.is("arrival","4") && saved.is("markArrival","64");
        assert Settings.read(file).is("source","Off")&&Settings.read(file).rgb("person",4)==0xff12a4bc;
        s=new Settings();
        assert KeyLabels.scan("key.keyboard.j")==36&&KeyLabels.scan("key.keyboard.n")==49;
        assert KeyLabels.scan("key.keyboard.y")==21&&KeyLabels.scan("key.mouse.left")==0;
        assert KeyLabels.label("key.keyboard.j","J",0).equals("J");
        var guest=new PlayerSync.Distant(UUID.randomUUID(),"Guest",4230.5,-25,-9512,0xaabbcc,true,false,false,true,false);
        var frame=new PlayerSync.Frame("minecraft:overworld",List.of(guest));
        var packet=io.netty.buffer.Unpooled.buffer();
        try{
            frame.write(packet);
            assert PlayerSync.Frame.read(packet).equals(frame)&&!packet.isReadable();
            packet.clear().writeShort(0).writeShort(PlayerSync.LIMIT+1);
            try{PlayerSync.Frame.read(packet);throw new AssertionError("oversized marker list");}
            catch(IllegalArgumentException expected){}
        }finally{packet.release();}
        Object level=new Object();
        var received=new PlayerSync.Received(level,frame,10);
        assert received.current(level,11)&&!received.current(new Object(),11)&&!received.current(level,3000000010L);
        var sorted=new Waypoints.Book(path,"sort","minecraft:overworld");
        for(int i=4;i>=1;i--)sorted.change(-1,new Waypoints.Mark("Test "+i,i,null,0,123,1,i!=1));
        sorted.focus(3);
        var order=Waypoints.Book.Order.PRIORITY;
        assert sorted.filtered("",null,order,0,0,0).equals(List.of(3,1,2,0));
        assert sorted.filtered("",null,order,8,0,0).equals(List.of(3,2,1,0));
        sorted.change(-1,new Waypoints.Mark("Hidden",7,null,0,123,1,false));
        assert sorted.filtered("",null,order,8,0,0).equals(List.of(4,3,2,0,1));
        sorted.change(0,null);
        assert sorted.filtered("Test",null,order.next(),3.5,0,.5).equals(List.of(2,1,3,0));
        assert sorted.filtered("",null,order.next().next(),0,0,0).equals(List.of(0,1,2,3));
        assert order.next().next().next()==order;
        var sharing=new Waypoints.Book(path,"share","minecraft:overworld");
        var tower=Waypoints.create("Keep | West","-252","","19","#ffee00",5,true);
        var shared=new Navigation.Share(sharing.dimension,tower);
        assert new Settings().on("receiveShares");
        assert Settings.OPT[Settings.PLAYERS].length+1<=2*UiLayout.PAGE_ROWS;
        assert Settings.OPT[Settings.WAYPOINTS].length+2<=2*UiLayout.PAGE_ROWS;
        var roster=new Settings();
        roster.setFriend("GuEsT",true);roster.setFriend("guest",true);
        assert roster.friendNames().equals("guest");
        roster.setFriend("GUEST",false);
        assert roster.friendNames().isEmpty();
        var shareBoxRoot=Files.createTempDirectory("shares");
        var remoteBook=new Waypoints.Book(shareBoxRoot,"test","minecraft:the_nether");
        var hereBook=new Waypoints.Book(shareBoxRoot,"test","minecraft:overworld");
        remoteBook.change(-1,Waypoints.create("Fortress","0","70","100","#ff1100",2,true));
        var toggleCfg=new Settings();
        int aimed=remoteBook.all().indexOf(remoteBook.aimedMarker(toggleCfg,List.of(),.5,70,.5,0).icon());
        assert aimed==0&&hereBook.all().isEmpty();
        remoteBook.focus(aimed);
        var remembered=remoteBook.target();
        assert remembered!=null;
        remoteBook.change(-1,Waypoints.create("Camp","100","70","0","#ff1100",2,true));
        assert remoteBook.aimedMarker(toggleCfg,List.of(),.5,70,.5,-90).icon().equals(remoteBook.all().get(0));
        assert remoteBook.aimedMarker(toggleCfg,List.of(),.5,70,.5,180)==null;
        remoteBook.focus(0);
        assert remoteBook.target().name().equals("Camp");
        remoteBook.focus(0);
        assert remoteBook.target()==null&&remoteBook.restorableIndex(remembered)==1;
        remoteBook.change(0,null);
        remoteBook.focus(remoteBook.restorableIndex(remembered));
        var nearPlayer=new Dial.Point(true,"Guest",0,64,5,-1,new Object());
        var farPlayer=new Dial.Point(true,"Scout",0,64,40,-1,new Object());
        var pair=List.of(farPlayer,nearPlayer);
        var high=new Dial.Point(true,"Ridge",5,160,50,-1,new Object());
        assert remoteBook.aimedMarker(toggleCfg,List.of(high),.5,70,.5,0).icon() instanceof Waypoints.Mark;
        assert remoteBook.aimedMarker(toggleCfg,List.of(high),.5,70,.5,-5).name().equals("Ridge");
        assert hereBook.aimedMarker(toggleCfg,pair,0,64,0,4).name().equals("Guest");
        assert hereBook.aimedMarker(toggleCfg,pair,0,64,0,11)==null;
        assert Guide.aimedPlayer(pair,null,0,65.6,0,0,0).equals("Guest");
        assert Guide.aimedPlayer(pair,farPlayer.icon(),0,65.6,0,0,0).equals("Scout");
        assert Guide.aimedPlayer(pair,null,0,65.6,0,90,0).isEmpty();
        assert Guide.aimedPlayer(pair,null,0,65.6,0,0,-60).isEmpty();
        toggleCfg.set("range","16");
        assert Dial.eligiblePlayers(toggleCfg,pair,0,64,0).equals(List.of(nearPlayer));
        assert new Waypoints.Book(shareBoxRoot,"test",remoteBook.dimension).target()!=null;
        remoteBook.change(0,null);
        assert remoteBook.target()==null&&hereBook.all().isEmpty();
        var shareBox=new ShareInbox(shareBoxRoot,"world");
        assert !shareBox.receive("Alex","junk"+shared.text(),sharing,1);
        assert !shareBox.receive("Alex",new Navigation.Share("minecraft:the_end",tower).text(),sharing,1);
        assert !shareBox.receive("bad sender",shared.text(),sharing,1);
        assert PlayerSync.parseShare(new Navigation.Share("minecraft:the_nether",tower).text(),sharing.dimension)!=null;
        assert PlayerSync.parseShare(new Navigation.Share("invalid:unknown",tower).text(),sharing.dimension)==null;
        assert shareBox.receive("Alex",shared.text(),sharing,2);
        assert !shareBox.receive("Alex",shared.text(),sharing,3);
        assert shareBox.recent(3).share().equals(shared);
        assert shareBox.recent(8_000_000_002L)==null;
        assert new ShareInbox(shareBoxRoot,"other").entries().isEmpty();
        shareBox=new ShareInbox(shareBoxRoot,"world");
        assert shareBox.entries().size()==1&&shareBox.recent(4)==null;
        assert shareBox.remove(shareBox.entries().getFirst());
        assert new ShareInbox(shareBoxRoot,"world").entries().isEmpty();
        assert Navigation.Share.parseText("<Alex> "+shared.text()).equals(shared);
        assert Navigation.Share.parseText(new Navigation.Share(sharing.dimension,marker).text()).mark().equals(marker);
        for(var bad:List.of("","/op Alex",shared.text()+"\n/invalid",shared.text().replace("-252","30000001"),
                shared.text().replace("Portal","Bad"),shared.text().replace("minecraft:overworld","wrong"),"a".repeat(513))){
            try{Navigation.Share.parseText(bad);throw new AssertionError(bad);}catch(IllegalArgumentException expected){}
        }
        sharing.change(-1,tower.grouped("Bases"));
        sharing.change(-1,marker.grouped("Forests"));
        assert sharing.duplicate(tower);
        assert sharing.filtered("portal","bases",Waypoints.Book.Order.PRIORITY,0,0,0).equals(List.of(1));
        assert sharing.filtered("",null,Waypoints.Book.Order.NEAREST,-252,54,19).equals(List.of(1,0));
        sharing.focus(1);sharing.showGroup("Bases",false);
        assert sharing.target()==null&&sharing.points().size()==1;
        sharing.showGroup("bases",true);
        var reload=new Waypoints.Book(path,"share","minecraft:overworld");
        assert reload.all().get(1).group().equals("Bases")&&reload.points().size()==2;
        String before=Files.readString(sharing.file);
        var pings=new Navigation.Pings();
        var targetPing=new PlayerSync.Target("minecraft:overworld",43,62,-99);
        var encodedPing=io.netty.buffer.Unpooled.buffer();
        try{
            targetPing.write(encodedPing);
            assert PlayerSync.Target.read(encodedPing).equals(targetPing)&&!encodedPing.isReadable();
        }finally{encodedPing.release();}
        assert targetPing.valid()&&new PlayerSync.Target("test",10000,64,-10000).valid();
        assert Navigation.pickReach(24,384)>Math.hypot(24*16*Math.sqrt(2),384);
        assert !new PlayerSync.Target("test",Integer.MIN_VALUE,1,1).valid();
        var wire="[TS1] minecraft:overworld | 43, 62, -99 | #56E7B8 | Star | Ping";
        var pingReceived=Navigation.Share.parseText("<Alex> "+wire);
        assert !pings.receive(pingReceived,"minecraft:the_nether",5,0);
        assert !pings.receive(shared,shared.dimension(),5,0);
        assert pings.receive(pingReceived,"minecraft:overworld",5,0);
        pings.clear();
        pings.put(1,2,3,5,0);pings.put(1,2,3,5,1);
        var live=new ArrayList<Dial.Point>();pings.append(live,5_000_000_000L);assert live.size()==1;
        live.clear();pings.append(live,5_000_000_001L);assert live.isEmpty();
        for(int i=0;i<10;i++)pings.put(i,1,1,1,0);
        pings.append(live,2);assert live.size()==8;
        pings.clear();live.clear();pings.append(live,3);assert live.isEmpty()&&before.equals(Files.readString(sharing.file));
        var opts=new Settings();opts.friends("Alex, Steve, alex");opts.set("players","Friends");
        assert opts.friend("ALEX")&&!opts.friend("Alice")&&opts.friendNames().equals("alex, steve");
        assert opts.save(path.resolve("options.json"));
        assert Settings.read(path.resolve("options.json")).friend("Steve");
        var draft=opts.copy();draft.friends("");assert opts.friend("alex")&&!draft.friend("alex");
        opts.set("markRange","128");assert Dial.arrange(opts,List.of(tower.point()),0,0,0,0).isEmpty();
        assert Dial.arrange(opts,List.of(tower.focus(true).point()),0,0,0,0).size()==1;
        opts.set("accent","#BB7700");opts.set("margin","333");opts.set("offset","-286");
        String style=opts.style();
        assert !style.contains("alex")&&!style.contains("friendNames")&&!style.contains("hideSneaking")&&!style.contains("server");
        var dest=new Settings();dest.friends("Sam");
        var imported=dest.applyStyle(style);
        assert imported.friend("sam")&&imported.is("accent","#BB7700")&&imported.n("offset")==-286&&imported.n("margin")==333;
        for(String bad:List.of("{}",style.replace("#BB7700","invalid"),style.replace("accent","friendNames"))){
            try{dest.applyStyle(bad);throw new AssertionError();}catch(RuntimeException expected){}
        }
        var motion=new Motion();
        dest.set("smooth","100");dest.set("fade","2");dest.set("alert","Both");
        long now=1_000_000_000L;
        motion.heading(dest,179,0,0,0,now);
        for(int i=1;i<40;i++)assert Math.abs(motion.heading(dest,i%2==1?-179:179,0,0,0,now+i*50_000_000L))>=179;
        assert motion.alpha(dest,now*6)<.36f;
        assert !motion.arrive(dest,tower,0,0,0,now);
        assert motion.arrive(dest,tower,-252,54,19,now*2);
        assert !motion.arrive(dest,tower,0,0,0,now*3);
        assert !motion.arrive(dest,tower,-252,54,19,now*4);
        dest.set("shrink","128");
        assert Dial.diameter(dest,500)==6&&Dial.diameter(dest,0)==10;
        c.texts.clear();
        Dial.render(dest,c,0,64,0,180,List.of(marker.point(),marker.focus(true).point()),-1);
        assert !c.texts.contains("2")&&c.texts.stream().anyMatch(t->t.startsWith("Camp "));
        Waypoints.pattern(1,("#########"+System.lineSeparator()).repeat(9));assert Waypoints.packed(1);
        Waypoints.pattern(1,".bad.");assert !Waypoints.packed(1);
        var layout=new Settings();
        var gui=new Object();
        BossBars.begin(gui);BossBars.record(gui,12);BossBars.record(gui,31);
        int end=BossBars.consume(gui);
        assert end==36&&BossBars.consume(gui)==0;
        var promptSettings=new Settings();
        for(String anchor:List.of("Top","Bottom"))for(int bosses:new int[]{0,17,36,55}){
            promptSettings.set("anchor",anchor);
            int promptY=UiLayout.suggestionY(promptSettings,320,240,bosses);
            assert promptY>=bosses+5&&promptY<=140;
            var bounds=Dial.frame(promptSettings,320,240);
            int barY=BossBars.place(promptSettings,bounds,240,1f,bosses);
            assert promptY+12<=barY||promptY>=barY+bounds.height()+2;
        }
        BossBars.begin(gui);BossBars.record(gui,12);assert BossBars.consume(new Object())==0;
        for(float scale:new float[]{.5f,.8f,1f,1.5f,2f}){
            var box=Dial.frame(layout,320,240);
            int top=BossBars.place(layout,box,240,scale,end);
            assert top*scale>=40&&top*scale<40+scale;
            assert BossBars.place(layout,box,240,scale,0)==8;
            assert BossBars.place(layout,box,240,scale,500)+box.height()<=240;
        }
        layout.set("bossGap","Off");
        assert BossBars.place(layout,Dial.frame(layout,320,240),240,1,end)==8;
        layout.set("bossGap","12");layout.set("margin","64");
        assert BossBars.place(layout,Dial.frame(layout,320,240),240,1,end)==64;
        layout.set("anchor","Bottom");
        var bottom=Dial.frame(layout,320,240);
        assert BossBars.place(layout,bottom,240,1,160)==bottom.top();
        assert layout.applyStyle(layout.style().replace("\"bossGap\":\"12\",","")).is("bossGap","12");
        var route=new Journey();
        var goal=new Waypoints.Mark("Finish",1000,null,0,1,1,true).focus(true);
        for(int speed:new int[]{4,6,9,36}){
            route.sample(null,0,0,0,0);
            for(int i=0;i<=8;i++)route.sample(goal,.5+i*speed*.25,64,.5,i*250000000L);
            long seconds=Math.round(1000d/speed-2);
            assert route.eta.equals(seconds/60+":"+(seconds%60<10?"0":"")+seconds%60);
            route.sample(goal,.5+speed*2,64,.5,2250000000L);assert route.eta.isEmpty();
            route.sample(goal,900,64,.5,2500000000L);assert route.eta.isEmpty();
            route.sample(goal,899,64,.5,2750000000L);assert route.eta.isEmpty();
        }
        var legacyFile=path.resolve("legacy-discovery.json");
        Files.writeString(legacyFile,"{\"structures\":\"Auto-save\"}");
        var migrated=Settings.read(legacyFile);
        assert migrated.is("villages","Auto-save")&&migrated.is("huts","Auto-save")&&migrated.is("mines","Suggest");
        Files.writeString(legacyFile,"{\"structures\":\"Ignore\"}");
        assert !Settings.read(legacyFile).on("mapSuggestions");
        var siteBook=new Waypoints.Book(path,"exploration","minecraft:overworld");
        var rules=new Settings();
        var sites=new Journey.Discoveries();
        sites.visit(rules,siteBook,"minecraft:ancient_city",0,-40,0);
        assert sites.pending.isEmpty();
        rules.set("discover","On");
        assert Settings.SITES.size()==22;
        String vanilla=System.getProperty("trailstripe.structures","");
        if(!vanilla.isEmpty())for(String id:vanilla.split(","))assert Settings.knownSite("minecraft:"+id):id;
        assert !Settings.knownSite("custom:trail_ruins");
        int siteX=0;
        for(var site:Settings.SITES){
            siteX+=200;
            for(String id:site.ids()){
                assert Settings.BY_ID.get("minecraft:"+id)==site;
                sites.visit(rules,siteBook,"minecraft:"+id,siteX,72,5);
            }
            assert sites.pending.size()==1&&sites.pending.getFirst().name().equals(site.name());
            assert sites.pending.getFirst().y()==72;
            sites.pending.clear();
            rules.set(site.key(),"Ignore");
            sites.visit(rules,siteBook,"minecraft:"+site.ids()[0],siteX,80,40);
            assert sites.pending.isEmpty();
            rules.set(site.key(),"Auto-save");
            sites.visit(rules,siteBook,"minecraft:"+site.ids()[0],siteX,80,40);
        }
        assert sites.flush(siteBook)==Settings.SITES.size()&&siteBook.all().size()==Settings.SITES.size();
        rules.set("villages","Suggest");
        rules.set("explore","Off");
        sites.visit(rules,siteBook,"minecraft:village_plains",11,72,22);
        assert !rules.on("mapSuggestions");
        sites.structure(rules,siteBook,"minecraft:village_plains",11,22);
        assert sites.pending.isEmpty();
        Files.writeString(legacyFile,"{\"mapDiscovery\":\"On\"}");
        assert !Settings.read(legacyFile).on("mapSuggestions");
        rules.set("mapSuggestions","On");
        assert rules.save(legacyFile)&&Settings.read(legacyFile).on("mapSuggestions");
        sites.structure(rules,siteBook,"other:village_plains",11,22);
        assert sites.pending.isEmpty();
        sites.structure(rules,siteBook,"minecraft:village_plains",11,22);
        assert sites.pending.size()==1&&sites.pending.getFirst().y()==null;
        rules.set("mapSuggestions","Off");
        sites.structure(rules,siteBook,"minecraft:village_taiga",55,22);
        sites.block(rules,siteBook,"minecraft:bell",55,66,33);
        sites.block(rules,siteBook,"minecraft:trial_spawner",77,66,33);
        assert sites.pending.size()==3;
        var reviewBook=new Waypoints.Book(path,"hidden-review","minecraft:overworld");
        var suggestion=new Waypoints.Mark("Ruined Portal",17,60,21,0xc088ff,5,true);
        assert suggestion.forReview(false).visible();
        reviewBook.change(-1,suggestion.forReview(true));
        var reloadedReview=new Waypoints.Book(path,"hidden-review","minecraft:overworld");
        assert reloadedReview.all().getFirst().equals(suggestion.toggle())&&reloadedReview.points().isEmpty();
        assert reloadedReview.all().getFirst().toggle().equals(suggestion);
        var known=new Waypoints.Book(path,"repeats","minecraft:overworld");
        known.change(-1,new Waypoints.Mark("Trial Chambers #2",20,-32,41,123,6,false));
        known.change(-1,new Waypoints.Mark("Home exit",100,70,100,123,0,true));
        var repeat=new Journey.Discoveries();
        var detect=new Settings();
        detect.set("discover","On");
        repeat.visit(detect,known,"minecraft:trial_chambers",22,-31,39);
        detect.set("mapSuggestions","On");
        repeat.structure(detect,known,"minecraft:trial_chambers",20,41);
        repeat.block(detect,known,"minecraft:nether_portal",102,71,99);
        assert repeat.pending.isEmpty();
        detect.set("chambers","Auto-save");
        repeat.visit(detect,known,"minecraft:trial_chambers",20,-32,41);
        assert repeat.flush(known)==0;
        repeat.block(detect,known,"minecraft:nether_portal",102,90,99);
        assert repeat.pending.size()==1;
        var rejected=repeat.pending.getFirst();
        var exclusions=new Waypoints.Book(path,"exclusions","minecraft:overworld");
        assert exclusions.ignoreDiscovery(rejected,5);
        var reopened=new Waypoints.Book(path,"exclusions","minecraft:overworld");
        assert reopened.all().isEmpty()&&reopened.ignoredDiscovery(rejected);
        assert !new Waypoints.Book(path,"exclusions","minecraft:the_nether").ignoredDiscovery(rejected);
        assert !new Waypoints.Book(path,"another","minecraft:overworld").ignoredDiscovery(rejected);
        assert !reopened.ignoredDiscovery(rejected.rename("Bed"));
        var fresh=new Journey.Discoveries();
        fresh.block(detect,reopened,"minecraft:nether_portal",103,91,99);
        assert fresh.pending.isEmpty();
        fresh.block(detect,reopened,"minecraft:nether_portal",118,91,99);
        assert fresh.pending.size()==1;
        repeat.suggest(10);
        known.change(-1,new Waypoints.Mark("Upper exit",102,90,99,123,5,true));
        repeat.prune(known,5);
        assert repeat.pending.isEmpty()&&repeat.recentIndex(11)==-1;
        var inbox=new Journey.Discoveries();
        var pref=new Settings();assert !pref.on("discover");pref.set("discover","On");
        var places=new Waypoints.Book(path,"route160","minecraft:overworld");
        inbox.block(pref,places,"minecraft:red_bed",0,64,0);
        inbox.block(pref,places,"minecraft:white_bed",1,64,0);
        assert inbox.pending.isEmpty();
        inbox.useBlock("minecraft:red_bed",0,64,0,1);
        inbox.checkBed(pref,places);assert inbox.pending.isEmpty();
        inbox.spawnSet(6_000_000_001L);inbox.checkBed(pref,places);assert inbox.pending.isEmpty();
        inbox.useBlock("minecraft:respawn_anchor",0,64,0,1);
        inbox.spawnSet(2);inbox.checkBed(pref,places);assert inbox.pending.isEmpty();
        inbox.useBlock("minecraft:red_bed",0,64,0,1);
        inbox.spawnSet(2);inbox.checkBed(pref,places);assert inbox.pending.size()==1;
        inbox.pending.clear();inbox.slept(0,64,0);inbox.checkBed(pref,places);inbox.awake();
        pref.set("stones","Ignore");inbox.block(pref,places,"minecraft:lodestone",20,64,0);
        assert inbox.pending.isEmpty();
        inbox.radius=1;inbox.slept(4,64,0);inbox.checkBed(pref,places);
        pref.set("mapSuggestions","On");
        inbox.structure(pref,places,"minecraft:monument",82,-48);assert inbox.pending.size()==2;
        inbox.suggest(100);
        assert inbox.recentIndex(101)==1;
        inbox.pending.removeFirst();
        assert inbox.recentIndex(8_000_000_099L)==0;
        assert inbox.recentIndex(8_000_000_100L)==-1&&inbox.pending.size()==1;
        inbox.suggest(102);inbox.clearPrompt();assert inbox.recentIndex(103)==-1;
        pref.set("portals","Auto-save");
        inbox.block(pref,places,"minecraft:nether_portal",60,80,40);
        inbox.block(pref,places,"minecraft:nether_portal",61,80,40);
        assert inbox.flush(places)==1&&places.all().getFirst().group().equals("Discovered");
        places.change(0,null);inbox.block(pref,places,"minecraft:nether_portal",60,80,40);
        assert inbox.flush(places)==0;
        pref.set("discover","Off");inbox.block(pref,places,"minecraft:end_portal",0,10,0);
        assert inbox.flush(places)==0;
        Path folder=Files.createDirectory(path.resolve("dim%-1"));
        Path xaero=folder.resolve("waypoints.txt");
        String raw="waypoint:Camp:C:24:75:-15:12:false:0:gui.xaero_default:false:0"+System.lineSeparator()+"waypoint:broken";
        Files.writeString(xaero,raw);
        Files.writeString(folder.resolve("j.json"),"{'name':'Home','x':2,'y':70,'z':-9,'r':5,'g':9,'b':255,'icon':'custom','dimensions':[0]}".replace((char)39,(char)34));
        Files.writeString(folder.resolve("bad.json"),"{}");
        var preview=WaypointFiles.read(folder.toString(),places.dimension);
        assert preview.rows().size()==2&&preview.invalid()==2;
        assert preview.rows().get(1).dim().equals("minecraft:the_nether")&&preview.rows().get(1).mark().rgb()==0xff5555;
        var incoming=preview.rows().getFirst();
        assert incoming.dim().equals(places.dimension)&&incoming.mark().rgb()==0x0509ff&&!incoming.warning().isBlank();
        places.change(-1,goal);String prior=Files.readString(places.file);
        places.importOne(incoming.mark());
        try{places.importOne(incoming.mark());throw new AssertionError();}catch(java.io.IOException expected){}
        try(var stream=Files.list(path)){
            var backup=stream.filter(f->f.toString().endsWith(".bak")).findFirst().orElseThrow();
            assert Files.readString(backup).equals(prior);
        }
        assert Files.readString(xaero).equals(raw);
        var polish=new Settings();
        polish.set("margin","37");polish.step(Settings.FIELDS.get("margin"),-1);assert polish.n("margin")==36;
        polish.set("offset","-91");polish.step(Settings.FIELDS.get("offset"),1);assert polish.n("offset")==-64;
        polish.set("coords","XYZ");polish.set("align","Right");polish.set("width","140");
        c.w=160;c.h=120;
        Dial.render(polish,c,-29999999,320,-29999999,0,List.of(),-1);
        assert c.texts.contains("-29999999 320 -29999999");
        var misc=new Settings();
        misc.set("coords","XYZ");
        for(String k:List.of("biome","dimInfo","chunkInfo"))misc.set(k,"On");
        c.texts.clear();
        Dial.render(misc,c,-0.2,70,-16.1,0,List.of(),-1);
        assert c.texts.containsAll(List.of("Plains  ·  Overworld","Chunk -1, -2","-1, 70, -17")):c.texts;
        misc.set("width","420");c.w=560;c.h=240;c.texts.clear();
        Dial.render(misc,c,2791,64,4509,0,List.of(),-1);
        assert c.texts.containsAll(List.of("Plains  ·  Overworld","2791, 64, 4509  ·  Chunk 174, 281")):c.texts;
        String region="Plains  ·  Overworld";
        assert c.positions.get(region)[0]<c.w/2;
        misc.set("infoLayout","Swapped");
        Dial.render(misc,c,2791,64,4509,0,List.of(),-1);
        assert c.positions.get(region)[0]>c.w/2;
        misc.set("infoLayout","Own row");misc.set("heading","Direction");
        Dial.render(misc,c,2791,64,4509,0,List.of(),-1);
        assert c.positions.get(region)[1]<c.positions.get("S")[1];
        misc.reset(Arrays.asList(Settings.PAGES).indexOf("Misc"));
        assert misc.is("coords","Off")&&!misc.on("biome");
        try{WaypointFiles.read("  ",places.dimension);throw new AssertionError();}catch(java.io.IOException expected){}
        var guide=new Guide();
        var trip=new Waypoints.Book(path,"guide-test","minecraft:overworld");
        long expiry=System.currentTimeMillis()+900000;
        var camp=marker.until(expiry);
        assert camp.toggle().toggle().focus(true).grouped("Route").expiresAt()==expiry;
        trip.change(-1,camp);trip.change(-1,goal);
        trip=new Waypoints.Book(path,"guide-test","minecraft:overworld");
        assert trip.all().contains(camp);
        trip.death(12,65,21,2);guide.recover(trip.latestDeath());
        assert guide.target(trip).deathTime()>0;
        var pins=new ArrayList<Dial.Point>();guide.append(trip,pins);
        assert pins.stream().filter(Dial::focused).count()==1&&trip.target().equals(goal);
        guide.recover(null);
        assert guide.target(trip).equals(goal);
        assert trip.expire(expiry-1)==0&&trip.expire(expiry)==1;
        assert new Settings().on("chatLinks");
        trip.change(-1,marker.focus(true));
        assert trip.all().stream().filter(Waypoints.Mark::focused).count()==1;
        assert !new Waypoints.Book(path,"guide-test","minecraft:overworld").all().contains(camp);
        assert !Guide.project(320,240,0,0,100,0,0,70).outside();
        assert Guide.project(320,240,0,0,-100,0,0,70).outside();
        assert Guide.project(320,240,100,0,0,0,0,70).left()<20;
        var nav=new Settings();nav.set("screenArrow","On");nav.set("beacon","Icon");
        var lootedSite=new Waypoints.Mark("Temple",0,64,146,0xffcf69,6,true).looted(true);
        assert lootedSite.project("minecraft:overworld").looted();
        var sample=new CoreTest();
        sample.w=480;sample.h=270;
        Waypoints.paintMark(sample,5,5,11,lootedSite.looted(false),lootedSite.rgb());
        int normal=sample.n;
        sample.n=0;
        Waypoints.paintMark(sample,5,5,11,lootedSite,lootedSite.rgb());
        assert sample.n==normal+3;
        Guide.beacon(sample,nav,lootedSite,0,64,0,0,0,70,"",0);
        assert sample.texts.stream().anyMatch(t->t.startsWith("Looted / Temple"));
        sample.texts.clear();
        Guide.beacon(sample,nav,lootedSite.looted(false),0,64,0,0,0,70,"",0);
        assert sample.texts.stream().anyMatch(t->t.startsWith("Temple "));
        for(int yaw=-180;yaw<180;yaw+=5)for(int pitch=-90;pitch<=90;pitch+=5)
            Guide.beacon(c,nav,goal,0,64,0,yaw,pitch,70,"",pitch>0?52:0);
        Random rng=new Random(234);
        for(int i=0;i<12000;i++){
            for(var o:Settings.FIELDS.values())s.set(o.key(),o.values()[rng.nextInt(o.values().length)]);
            c.w=(i%2==0?320:853);c.h=(i%2==0?240:480);
            try{
                Dial.render(s,c,0,64,0,rng.nextDouble()*720-360,data,-1);
                s.set("groupMode","Smart");s.set("lookDelay","0");
                Dial.render(s,c,0,64,0,180,crowded,-1,look,i*1_000_000L);
            }
            catch(Throwable t){throw new AssertionError("iteration "+i,t);}
        }
        System.out.println("PASS: "+Settings.FIELDS.size()+" settings, compass, filters, config, 12000 random HUD layouts plus 12000 crowded layouts");
    }
}
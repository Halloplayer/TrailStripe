package wayfinder;
import java.nio.file.*;
import java.util.*;

public class CoreTest implements Dial.Canvas {
    int w,h,n;
    List<String> texts=new ArrayList<>();
    public int width(){return w;}
    public int height(){return h;}
    public void rect(int x,int y,int width,int height,int argb){
        if(x<0||y<0||x+width>w||y+height>h)throw new AssertionError("Offscreen "+x+" "+y+" "+width+" "+height);
        n++;
    }
    public void text(String t,int x,int y,int c,boolean shadow){texts.add(t);rect(x,y,measure(t),8,c);}
    public int measure(String t){return t.length()*6;}
    public void icon(Object icon,boolean player,int x,int y,int size){rect(x,y,size,size,0);}
    public static void main(String[] args)throws Exception{
        CoreTest c=new CoreTest();c.w=320;c.h=240;
        var s=new Settings();
        for(var page:Settings.OPT) for(var opt:page){
            assert !s.changed(opt)&&s.label(opt).startsWith(opt.label()+": ");
            s.step(opt,1);
            assert s.changed(opt)&&s.label(opt).startsWith(opt.label()+": ");
            s.reset(opt);assert !s.changed(opt);
        }
        var marker=Waypoints.create("Camp","-13","78","-80","#ffaa00",1,true);
        var data=List.of(new Dial.Point(true,"Alex",9,85,-10,0x5577aa,"skin"),new Dial.Point(false,"Trial Chambers",-20,0,-12,-1,"sprite"),marker.point());
        var path=Files.createTempDirectory("wayfinder-test");
        var book=new Waypoints.Book(path,"singleplayer","overworld");
        book.change(-1,marker);
        assert new Waypoints.Book(path,"singleplayer","overworld").all().equals(List.of(marker));
        assert new Waypoints.Book(path,"singleplayer","nether").points().isEmpty();
        assert new Waypoints.Book(path,"server","overworld").points().isEmpty();
        assert Waypoints.create("Tower","8","","-5","aaffff",3,true).y()==null;
        book.change(0,marker.toggle());assert book.points().isEmpty();
        book.change(0,null);assert book.all().isEmpty();
        for(String invalid:List.of("","word","30000001","-2147483648")){
            try{Waypoints.create("Test",invalid,"","-55","#aabb00",0,true);throw new AssertionError(invalid);}
            catch(IllegalArgumentException expected){}
        }
        Dial.render(s,c,0,64,0,180,List.of(),-1);
        assert c.texts.contains("N 0°")&&c.n>20;
        assert Dial.bearing(10,0,0)==-90&&Dial.bearing(0,-10,179)==1&&Dial.bearing(0,-10,-179)==-1;
        assert !Dial.accept(s,true,true,false,false,false,false);
        assert !Dial.accept(s,false,true,false,true,false,false);
        assert !Dial.accept(s,false,true,true,false,false,false);
        assert !Dial.accept(s,false,true,false,false,true,false);
        assert Dial.accept(s,false,true,false,false,false,false);
        s.set("players","Team");
        assert !Dial.accept(s,false,true,false,false,false,false)&&Dial.accept(s,false,true,false,false,false,true);
        s.set("source","Off");s.set("person","#12A4bc");
        s.set("players","Off");
        c.texts.clear();
        Dial.render(s,c,0,64,0,180,data,-1);
        assert c.texts.stream().anyMatch(t->t.startsWith("Camp "));
        assert Dial.arrange(s,data,0,64,0,180).size()==1;
        Path file=Path.of("core-test/config.json");
        assert s.save(file);
        assert Settings.read(file).is("source","Off")&&Settings.read(file).rgb("person",4)==0xff12a4bc;
        s=new Settings();
        Random rng=new Random(234);
        for(int i=0;i<12000;i++){
            for(var page:Settings.OPT)for(var o:page)s.set(o.key(),o.values()[rng.nextInt(o.values().length)]);
            c.w=(i%2==0?320:853);c.h=(i%2==0?240:480);
            try{Dial.render(s,c,0,64,0,rng.nextDouble()*720-360,data,-1);}
            catch(Throwable t){throw new AssertionError("iteration "+i,t);}
        }
        System.out.println("PASS: "+Settings.FIELDS.size()+" settings, compass, filters, config, 12000 HUD layouts");
    }
}

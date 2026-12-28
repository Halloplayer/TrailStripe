package wayfinder;

import java.util.*;
import wayfinder.Waypoints.*;

public final class Guide {
    private Mark recovery;
    public void recover(Mark m){recovery=m;}
    public boolean recovering(){return recovery!=null;}
    public static boolean same(Mark a,Mark b){
        return a==b||a!=null&&b!=null&&a.x()==b.x()&&a.z()==b.z()&&Objects.equals(a.y(),b.y())
            &&a.name().equals(b.name())&&a.deathTime()==b.deathTime();
    }
    private List<Mark> cached;
    private Mark requested,resolved;
    private Mark resolve(Book book,Mark stop){
        if(book.all()==cached&&stop==requested)return resolved;
        cached=book.all();requested=stop;resolved=null;
        for(var m:book.all())if(m.visible()&&same(m,stop))return resolved=m;
        return null;
    }
    public Mark target(Book book){
        if(recovery!=null){
            recovery=resolve(book,recovery);
            if(recovery!=null)return recovery;
        }
        return book.target();
    }
    public void append(Book book,List<Dial.Point> out){
        var m=target(book);
        if(!recovering()){out.addAll(book.points());return;}
        for(var point:book.points()){
            var old=(Mark)point.icon();
            out.add((old==m)==old.focused()?point:old.focus(old==m).point());
        }
    }

    // Use the actual entity hit at close range. Beyond interaction reach, test
    // the camera ray against the body of eligible player markers.
    public static String aimedPlayer(List<Dial.Point> players,Object hit,double x,double y,double z,double yaw,double pitch){
        double a=Math.toRadians(yaw),b=Math.toRadians(pitch);
        double vx=-Math.sin(a)*Math.cos(b),vy=-Math.sin(b),vz=Math.cos(a)*Math.cos(b);
        double best=Double.POSITIVE_INFINITY;
        String name="";
        for(var p:players){
            if(hit!=null&&p.icon()==hit)return p.name();
            double dx=p.x()-x,dz=p.z()-z;
            double height=Math.clamp(y+(dx*vx+dz*vz)*vy/Math.max(1e-10,vx*vx+vz*vz),p.y(),p.y()+1.8);
            double dy=height-y,t=dx*vx+dy*vy+dz*vz;
            if(t<=0||t>=best)continue;
            double miss=dx*dx+dy*dy+dz*dz-t*t;
            if(miss<=.30*.30){best=t;name=p.name();}
        }
        return name;
    }
    public static Mark playerMark(Dial.Point p,int rgb){
        if(!Double.isFinite(p.x()+p.y()+p.z())||Math.abs(p.x())>30000000||Math.abs(p.y())>30000000||Math.abs(p.z())>30000000)return null;
        String name=p.name();
        if(name.isBlank()||name.length()>32||name.chars().anyMatch(Character::isISOControl))return null;
        return new Mark(name,(int)Math.floor(p.x()),(int)Math.floor(p.y()),(int)Math.floor(p.z()),rgb&0xffffff,2,true);
    }
    public record Aim(int left,int top,boolean outside,double angle){}
    public static Aim project(int w,int h,double dx,double dy,double dz,double yaw,double pitch,double fov){
        double a=Math.toRadians(yaw),b=Math.toRadians(pitch);
        double forward=dz*Math.cos(a)-dx*Math.sin(a);
        double right=-dx*Math.cos(a)-dz*Math.sin(a);
        double up=dy*Math.cos(b)+forward*Math.sin(b);
        double depth=forward*Math.cos(b)-dy*Math.sin(b);
        double lens=h*.5/Math.tan(Math.toRadians(Math.clamp(fov,20,150))*.5);
        double rx=right*lens/Math.max(.001,depth),ry=-up*lens/Math.max(.001,depth);
        if(depth<=0&&Math.abs(rx)+Math.abs(ry)<.01)rx=w;
        double limit=Math.max(Math.abs(rx)/(w*.5-14),Math.abs(ry)/(h*.5-28));
        boolean outside=depth<=0||limit>1;
        if(outside){rx/=limit;ry/=limit;}
        return new Aim((int)Math.round(w*.5+rx),(int)Math.round(h*.5+ry),outside,Math.atan2(ry,rx));
    }
    public static void beacon(Dial.Canvas g,Settings s,Mark m,double cx,double cy,double cz,double yaw,double pitch,double fov,String progress,int bossEnd){
        beacon(g,s,m,cx,cy,cz,yaw,pitch,fov,progress,bossEnd,null);
    }
    public static void beacon(Dial.Canvas g,Settings s,Mark m,double cx,double cy,double cz,double yaw,double pitch,double fov,String progress,int bossEnd,Dial.Point player){
        if(m==null||g.width()<100||g.height()<100)return;
        double dx=m.x()+.5-cx,dz=m.z()+.5-cz,dy=m.y()==null?0:m.y()+.5-cy;
        if(player!=null){dx=player.x()-cx;dy=player.y()+1.8-cy;dz=player.z()-cz;}
        var aim=project(g.width(),g.height(),dx,dy,dz,yaw,pitch,fov);
        if(aim.outside&&!s.on("screenArrow"))return;
        if(!aim.outside&&s.is("beacon","Off"))return;
        int x=aim.left,y=aim.top,ink=0xff000000|m.rgb();
        float scale=s.n("scale")/100f;
        int scaledHeight=(int)(g.height()/scale);
        var box=Dial.frame(s,(int)(g.width()/scale),scaledHeight);
        int start=Math.round(BossBars.place(s,box,scaledHeight,scale,bossEnd)*scale);
        int end=start+Math.round(box.height()*scale);
        boolean above=false;
        boolean aligned=Math.abs(x-box.center()*scale)<=box.width()*scale/2+90;
        if(aligned&&y>=start-24&&y<=end+9){
            above=s.is("anchor","Bottom");
            y=above?start-10:end+10;
            if(y<26||y>g.height()-26)return;
        }
        if(aim.outside){
            double a=aim.angle;
            for(int i=0;i<7;i++)for(int sign=-1;sign<=1;sign+=2){
                double ox=(4-i)*Math.cos(a)-sign*i*Math.sin(a);
                double oy=(4-i)*Math.sin(a)+sign*i*Math.cos(a);
                g.rect(x+(int)Math.round(ox)-1,y+(int)Math.round(oy)-1,3,3,ink);
            }
        }else{
            g.rect(x-7,y-7,15,15,0xd0121721);
            if(player!=null&&player.icon()!=null)g.icon(player.icon(),true,x-5,y-5,11);
            else Waypoints.paintMark(g,x-5,y-5,11,m,ink);
        }
        String distance=Math.round(player==null?m.distance(cx,cy,cz):Math.sqrt(dx*dx+dy*dy+dz*dz))+"m";
        String suffix=distance+(s.on("eta")&&!g.eta().isEmpty()?" · ETA "+g.eta():"");
        String label=progress+(m.looted()?"Looted / ":"")+m.name()+"  "+suffix;
        if(g.measure(label)>g.width()-10)label=suffix;
        if(g.measure(label)>g.width()-10)label=distance;
        int width=g.measure(label);
        int left=Math.clamp(x-width/2,4,g.width()-width-4);
        int top=above||(y>g.height()-44&&y-24>end)?y-22:y+11;
        g.rect(left-3,top-2,width+6,12,0xd0121721);
        g.text(label,left,top,0xffffffff,true);
    }
}

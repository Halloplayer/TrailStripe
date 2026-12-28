package wayfinder;

public final class Motion {
    private double angle,raw,x,y,z;
    private long last,active,nextSound;
    private Waypoints.Mark target;
    private boolean inside;
    private String tracking="";
    public double heading(Settings s,double yaw,double px,double py,double pz,long now){
        long dt=now-last;
        boolean reset=last==0||dt>1_000_000_000L||dt<0;
        if(reset||Math.abs(Dial.wrap(yaw-raw))>.02||Math.abs(x-px)+Math.abs(y-py)+Math.abs(z-pz)>.001)active=now;
        x=px;y=py;z=pz;last=now;raw=yaw;
        angle=reset||s.is("smooth","Off")?yaw:Dial.wrap(angle+Dial.wrap(yaw-angle)*(1-Math.exp(-dt/(1e6*s.n("smooth")))));
        return angle;
    }
    public float alpha(Settings s,long now){
        if(s.is("fade","Off"))return 1;
        double t=Math.clamp(((now-active)/1e9-s.n("fade"))*2,0,1);
        return (float)(1-t*(1-s.n("idle")/100.0));
    }
    public boolean arrive(Settings s,Waypoints.Mark mark,double px,double py,double pz,long now){
        return arrive(s,mark,"",px,py,pz,now);
    }
    public boolean arrive(Settings s,Waypoints.Mark mark,String player,double px,double py,double pz,long now){
        boolean near=mark!=null&&mark.distance(px,py,pz)<=s.n("radius");
        boolean trigger=near&&!inside&&(player.isEmpty()?tracking.isEmpty()&&mark.equals(target):player.equals(tracking)&&target!=null)&&now>=nextSound&&!s.is("alert","Off");
        tracking=player;target=mark;inside=near;
        if(trigger){nextSound=now+s.n("delay")*1_000_000_000L;active=now;}
        return trigger;
    }
}

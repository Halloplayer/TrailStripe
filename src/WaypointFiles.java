package wayfinder;

import java.util.*;
import java.nio.file.*;
import java.io.*;
import com.google.gson.*;
import wayfinder.Waypoints.*;

public final class WaypointFiles {
    public record Row(Mark mark,String dim,String warning){}
    public record Preview(List<Row> rows,int invalid){}
    private static final int[] COLORS={0,0xaa,0xaa00,0xaaaa,0xaa0000,0xaa00aa,0xffaa00,0xaaaaaa,
        0x555555,0x5555ff,0x55ff55,0x55ffff,0xff5555,0xff55ff,0xffff55,0xffffff};
    static String dimension(String id){
        return switch(id){
            case "0","overworld","dim%0","dim0"->"minecraft:overworld";
            case "-1","the_nether","dim%-1","dim-1"->"minecraft:the_nether";
            case "1","the_end","dim%1","dim1"->"minecraft:the_end";
            default->id;
        };
    }
    static int number(JsonObject o,String key){return Integer.parseInt(o.get(key).getAsString());}
    static int channel(JsonObject o,String key){
        int n=number(o,key);
        if(n<0||n>255)throw new IllegalArgumentException();
        return n;
    }
    static Row journey(JsonObject o,String current){
        String dim="";
        if(o.has("dimensions")){
            var dims=o.getAsJsonArray("dimensions");
            if(dims.size()>32)throw new IllegalArgumentException();
            for(var item:dims){
                dim=dimension(item.getAsString());
                if(dim.equals(current))break;
            }
        }else if(o.has("dimension"))dim=dimension(o.get("dimension").getAsString());
        if(dim.isBlank())throw new IllegalArgumentException();
        int rgb=(channel(o,"r")<<16)|(channel(o,"g")<<8)|channel(o,"b");
        String icon=o.has("icon")&&!o.get("icon").isJsonNull()?o.get("icon").getAsString():"";
        int idx=1;
        String note=icon.isBlank()?"":"Icon → Flag";
        for(int i=0;i<Waypoints.ICONS.length;i++)if(icon.equalsIgnoreCase(Waypoints.ICONS[i])){idx=i;note="";}
        return new Row(new Mark(o.get("name").getAsString(),number(o,"x"),number(o,"y"),number(o,"z"),rgb,idx,
            !o.has("enable")||o.get("enable").getAsBoolean()).grouped("JourneyMap"),dim,note);
    }
    static Row xaero(String line,Path file,String current){
        String[] parts=line.split(":",-1);
        String folder=file.getParent().getFileName().toString().toLowerCase(Locale.ROOT);
        String dim=dimension(folder);
        boolean assumed=dim.equals(folder)&&!dim.contains(":");
        if(assumed&&(folder.startsWith("dim%")||folder.startsWith("dim$")))throw new IllegalArgumentException();
        int color=Integer.parseInt(parts[6]);
        if(!Set.of("true","false").contains(parts[7]))throw new IllegalArgumentException();
        var mark=new Mark(parts[1],Integer.parseInt(parts[3]),parts[4].equals("~")?null:Integer.valueOf(parts[4]),
            Integer.parseInt(parts[5]),COLORS[color],1,parts[7].equals("false")).grouped("Xaero");
        return new Row(mark,assumed?current:dim,(assumed?"Assumed dimension. ":"")+(parts[2].isBlank()?"":"Icon → Flag"));
    }
    static boolean supported(Path file){
        String name=file.getFileName().toString().toLowerCase(Locale.ROOT);
        return (name.endsWith(".json")||name.endsWith(".txt"))&&Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS);
    }
    public static Preview read(String input,String current)throws IOException{
        String clean=input.strip().replaceAll("^\"|\"$","");
        if(clean.isBlank())throw new IOException("Paste a file or folder path first");
        Path path=Path.of(clean).toAbsolutePath().normalize();
        if(path.toString().startsWith("\\\\")||path.getFileName()==null)throw new IOException("Local paths only");
        List<Path> files;
        if(Files.isDirectory(path,LinkOption.NOFOLLOW_LINKS)){
            try(var stream=Files.list(path)){files=stream.filter(WaypointFiles::supported).limit(513).sorted().toList();}
        }else if(supported(path))files=List.of(path);
        else throw new IOException("Choose a .txt or .json file");
        if(files.size()>512)throw new IOException("Too many files");
        var rows=new ArrayList<Row>();
        int bad=0,total=0;
        for(var f:files){
            byte[] data;
            try(var in=Files.newInputStream(f)){data=in.readNBytes(1048577);}
            total+=data.length;
            if(data.length>1048576||total>4194304)throw new IOException("Input too large");
            String raw=new String(data,java.nio.charset.StandardCharsets.UTF_8).replace("\uFEFF","");
            if(f.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json")){
                try{rows.add(journey(JsonParser.parseString(raw).getAsJsonObject(),current));}
                catch(RuntimeException e){bad++;}
            }else{
                for(String line:raw.lines().filter(l->l.startsWith("waypoint:")).limit(1025).toList()){
                    try{rows.add(xaero(line,f,current));}catch(RuntimeException e){bad++;}
                    if(rows.size()+bad>1024)throw new IOException("Too many rows");
                }
            }
        }
        if(rows.size()+bad>1024)throw new IOException("Too many rows");
        return new Preview(List.copyOf(rows),bad);
    }
}

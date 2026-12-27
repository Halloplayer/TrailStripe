package wayfinder;

import com.google.gson.Gson;
import java.nio.file.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

/** Separate from saved waypoints. One bounded review queue per world or server. */
public final class ShareInbox {
    public record Item(String sender,String wire){
        public Navigation.Share share(){return Navigation.Share.parseText(wire);}
    }
    private final Path file;
    private final List<Item> items=new ArrayList<>();
    private boolean readOnly;
    private long receivedAt;
    private Item latest;
    public ShareInbox(Path root,String scope){
        file=root.resolve("inbox").resolve(UUID.nameUUIDFromBytes(scope.getBytes(StandardCharsets.UTF_8))+".json");
        if(Files.exists(file))try{
            if(Files.size(file)>512*1024)throw new IllegalArgumentException();
            for(var item:new Gson().fromJson(Files.readString(file),Item[].class)){
                if(items.size()>=64||!valid(item.sender())||!item.share().text().equals(item.wire()))
                    throw new IllegalArgumentException();
                items.add(item);
            }
        }catch(Exception e){items.clear();readOnly=true;}
    }
    private static boolean valid(String name){return name!=null&&name.matches("[A-Za-z0-9_]{1,16}");}
    public List<Item> entries(){return List.copyOf(items);}
    public Item recent(long now){return now-receivedAt<8_000_000_000L?latest:null;}
    public void clearPrompt(){latest=null;}
    public boolean receive(String sender,String text,Waypoints.Book book,long now){
        if(readOnly||!valid(sender))return false;
        var share=PlayerSync.parseShare(text,book.dimension);
        if(share==null||!share.dimension().equals(book.dimension)||book.duplicate(share.mark()))return false;
        for(var item:items)if(item.wire().equals(text))return false;
        var next=new ArrayList<>(items);
        var item=new Item(sender,text);
        next.addFirst(item);
        if(next.size()>64)next.removeLast();
        if(!commit(next))return false;
        latest=item;
        receivedAt=now;
        return true;
    }
    public boolean remove(Item item){
        var next=new ArrayList<>(items);
        if(next.remove(item)&&!commit(next))return false;
        if(item.equals(latest))clearPrompt();
        return true;
    }
    private boolean commit(List<Item> next){
        if(!Settings.write(file,new Gson().toJson(next)))return false;
        items.clear();items.addAll(next);
        return true;
    }
}

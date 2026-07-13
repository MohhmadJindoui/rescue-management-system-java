package rescue;

import java.util.ArrayList;
import java.util.HashMap;

public class Registry <K,T extends Identifiable<K>>{
    private HashMap<K,T> items;

    public Registry(){
        this.items=new HashMap<>();
    }
    public boolean add(T item){
        if(items.containsKey(item.getKey())){
            return false;
        }
        else {
            items.put(item.getKey(), item);
            return true;
        }
    }
    public boolean removeByKey(K key){
        if (!items.containsKey(key)) {
            return false;
        }

        items.remove(key);
        return true;
    }
    public boolean containsKey(K key){
        return items.containsKey(key);
    }
    public int size(){
        return items.size();
    }

    public HashMap<K, T> getItems() {
        return items;
    }

    public T  get(K key) {
        return items.get(key);
    }

    public ArrayList<T> getAll(){
        ArrayList<T> arrayList=new ArrayList<>();

        for(T o:items.values()){
            arrayList.add(o);
        }
        return arrayList;
    }
    public void clear(){
        items.clear();
    }
}


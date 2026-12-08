package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K,V> implements IDictionary<K,V> {
    private final HashMap<K,V> hashMap = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return hashMap.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key does not exist");

        return hashMap.get(key);
    }

    @Override
    public synchronized void put(K key, V value) throws ADTException {
        if (isDefined(key))
            throw new ADTException("Key already exists");

        hashMap.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key does not exist");

        hashMap.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!isDefined(key))
            throw new ADTException("Key does not exist");

        hashMap.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(hashMap);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> dictionary = new MyDictionary<>();
        dictionary.hashMap.putAll(this.hashMap);
        return dictionary;
    }

    @Override
    public synchronized String toString(){
        return hashMap.toString();
    }
}

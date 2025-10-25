package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    private final Map<String, String> storage = new ConcurrentHashMap<>();

    public Map<String, String> getAll() {
        return new ConcurrentHashMap<>(storage);
    }

    public String get(String id) {
        return storage.get(id);
    }

    public boolean create(String id, String value) {
        if (storage.containsKey(id)) {
            return false;
        }
        storage.put(id, value);
        return true;
    }

    public boolean update(String id, String value) {
        if (!storage.containsKey(id)) {
            return false;
        }
        storage.put(id, value);
        return true;
    }

    public boolean delete(String id) {
        return storage.remove(id) != null;
    }

    public boolean exists(String id) {
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }
}

package app.novyra.moroor;

/** Tiny key/value store so the save layer can be tested off-device. */
public interface Store {
    String get(String key,String def);
    void put(String key,String value);

    final class Memory implements Store {
        private final java.util.HashMap<String,String> m=new java.util.HashMap<>();
        public String get(String k,String d){ String v=m.get(k); return v==null?d:v; }
        public void put(String k,String v){ if(v==null) m.remove(k); else m.put(k,v); }
    }
}

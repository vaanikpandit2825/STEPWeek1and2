package Week1and2;

import java.util.*;

class MultiLevelCache {

    class LRUCache<K,V> extends LinkedHashMap<K,V> {
        private int capacity;

        LRUCache(int capacity) {
            super(capacity,0.75f,true);
            this.capacity = capacity;
        }

        protected boolean removeEldestEntry(Map.Entry<K,V> e) {
            return size() > capacity;
        }
    }

    private LRUCache<String,String> l1;
    private LRUCache<String,String> l2;
    private Map<String,String> l3;

    private int l1Hits=0,l2Hits=0,l3Hits=0;
    private int l1Req=0,l2Req=0,l3Req=0;

    public MultiLevelCache() {
        l1 = new LRUCache<>(10000);
        l2 = new LRUCache<>(100000);
        l3 = new HashMap<>();
    }

    public void addToDatabase(String id,String data){
        l3.put(id,data);
    }

    public String getVideo(String id){
        l1Req++;
        if(l1.containsKey(id)){
            l1Hits++;
            return "L1 HIT → "+l1.get(id);
        }

        l2Req++;
        if(l2.containsKey(id)){
            l2Hits++;
            String data=l2.get(id);
            l1.put(id,data);
            return "L1 MISS → L2 HIT → Promoted to L1";
        }

        l3Req++;
        if(l3.containsKey(id)){
            l3Hits++;
            String data=l3.get(id);
            l2.put(id,data);
            return "L1 MISS → L2 MISS → L3 HIT → Added to L2";
        }

        return "Video Not Found";
    }

    public String getStatistics(){
        double l1Rate = l1Req==0?0:(l1Hits*100.0/l1Req);
        double l2Rate = l2Req==0?0:(l2Hits*100.0/l2Req);
        double l3Rate = l3Req==0?0:(l3Hits*100.0/l3Req);

        return "L1 Hit Rate: "+l1Rate+"%\n"+
               "L2 Hit Rate: "+l2Rate+"%\n"+
               "L3 Hit Rate: "+l3Rate+"%";
    }

    public static void main(String[] args){
        MultiLevelCache cache=new MultiLevelCache();

        cache.addToDatabase("video_123","VideoData123");
        cache.addToDatabase("video_999","VideoData999");

        System.out.println(cache.getVideo("video_123"));
        System.out.println(cache.getVideo("video_123"));
        System.out.println(cache.getVideo("video_999"));

        System.out.println(cache.getStatistics());
    }
}


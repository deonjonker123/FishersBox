package com.misterd.fishersbox.data;

import java.util.List;
import java.util.Map;

public final class CatchableCache {
    private static Map<BaitType, List<CatchEntry>> catches = Map.of();
    private static int version = 0;
    private static Runnable listener = () -> {
    };

    private CatchableCache() {
    }

    public static List<CatchEntry> get(BaitType bait) {
        return catches.getOrDefault(bait, List.of());
    }

    public static int getVersion() {
        return version;
    }

    public static void set(Map<BaitType, List<CatchEntry>> newCatches) {
        catches = Map.copyOf(newCatches);
        version++;
        listener.run();
    }

    public static void setListener(Runnable newListener) {
        listener = newListener;
    }

    public static void clearListener() {
        listener = () -> {
        };
    }
}
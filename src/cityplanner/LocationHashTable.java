package cityplanner;

import java.util.ArrayList;
import java.util.List;

public class LocationHashTable {
    private static class Entry {
        final String key;
        final Location location;
        Entry next;

        Entry(String key, Location location, Entry next) {
            this.key = key;
            this.location = location;
            this.next = next;
        }
    }

    private final Entry[] table;
    private int size;
    private int collisions;

    public LocationHashTable(int capacity) {
        this.table = new Entry[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Polynomial rolling hash function for strings
    private int hash(String key) {
        long hashValue = 0;
        long prime = 31;
        for (int i = 0; i < key.length(); i++) {
            hashValue = (hashValue * prime + key.charAt(i)) % table.length;
        }
        return (int) Math.abs(hashValue);
    }

    public boolean put(Location location) {
        int bucketIndex = hash(location.getName());
        Entry current = table[bucketIndex];

        while (current != null) {
            if (current.key.equals(location.getName())) {
                return false; // Duplicate location name
            }
            current = current.next;
        }

        if (table[bucketIndex] != null) {
            collisions++;
        }

        table[bucketIndex] = new Entry(location.getName(), location, table[bucketIndex]);
        size++;
        return true;
    }

    public Location get(String name) {
        int bucketIndex = hash(name);
        Entry current = table[bucketIndex];

        while (current != null) {
            if (current.key.equals(name)) {
                return current.location;
            }
            current = current.next;
        }
        return null;
    }

    public boolean remove(String name) {
        int bucketIndex = hash(name);
        Entry current = table[bucketIndex];
        Entry previous = null;

        while (current != null) {
            if (current.key.equals(name)) {
                if (previous == null) {
                    table[bucketIndex] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public List<Location> getAllLocations() {
        List<Location> list = new ArrayList<>();
        for (Entry head : table) {
            Entry current = head;
            while (current != null) {
                list.add(current.location);
                current = current.next;
            }
        }
        return list;
    }

    public double getLoadFactor() {
        return (double) size / table.length;
    }

    public void displayTable() {
        System.out.println("\n--- Location Hash Table (Separate Chaining) ---");
        for (int i = 0; i < table.length; i++) {
            System.out.print("Bucket [" + i + "]: ");
            Entry current = table[i];
            if (current == null) {
                System.out.println("EMPTY");
            } else {
                while (current != null) {
                    System.out.print(current.location.getName()
                            + " (" + current.location.getType()
                            + ", idx=" + current.location.getIndex() + ")");
                    if (current.next != null) {
                        System.out.print(" -> ");
                    }
                    current = current.next;
                }
                System.out.println();
            }
        }
        System.out.println("Total Locations: " + size);
        System.out.println("Collisions: " + collisions);
        System.out.printf("Load Factor: %.2f%n", getLoadFactor());
    }
}
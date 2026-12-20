package cityplanner;

public class Location {
    private final int index;
    private final String name;
    private final char type; // 'H' for hospital, 'N' for normal

    public Location(int index, String name, char type) {
        this.index = index;
        this.name = name;
        this.type = type;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public char getType() {
        return type;
    }

    public boolean isHospital() {
        return type == 'H';
    }
}
package wbe.acuaticLostWealth.config;

public class TrophyRarity {

    private String id;

    private String name;

    private double weight;

    private String broadcast;

    private int pity;

    private String color;

    private boolean hideLocked;

    public static double totalWeight;

    public TrophyRarity(String id, String name, double weight, String color, boolean hideLocked) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.color = color;
        this.hideLocked = hideLocked;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getBroadcast() {
        return broadcast;
    }

    public void setBroadcast(String broadcast) {
        this.broadcast = broadcast;
    }

    public int getPity() {
        return pity;
    }

    public void setPity(int pity) {
        this.pity = pity;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isHideLocked() {
        return hideLocked;
    }

    public void setHideLocked(boolean hideLocked) {
        this.hideLocked = hideLocked;
    }
}

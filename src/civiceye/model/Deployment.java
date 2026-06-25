package civiceye.model;

public class Deployment implements Comparable<Deployment> {
    public String teamId;
    public int start;
    public int end;
    public String sector;

    public Deployment(String teamId, int start, int end, String sector) {
        this.teamId = teamId;
        this.start = start;
        this.end = end;
        this.sector = sector;
    }

    @Override
    public int compareTo(Deployment other) {
        return Integer.compare(this.end, other.end);
    }

    @Override
    public String toString() {
        return String.format("[Team:%s | Sector:%s | Start:%d | End:%d]", teamId, sector, start, end);
    }
}

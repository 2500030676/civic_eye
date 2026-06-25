package civiceye.model;

public class Incident implements Comparable<Incident> {
    public int id;
    public String sector;
    public String description;
    public String status;
    public int severity;      // 1 (low) to 5 (high)
    public long timestamp;
    public String location;
    public String assignedTo;

    public Incident(int id, String sector, String description, int severity, String location) {
        this.id = id;
        this.sector = sector;
        this.description = description;
        this.severity = severity;
        this.location = location;
        this.status = "OPEN";
        this.timestamp = System.currentTimeMillis();
        this.assignedTo = "UNASSIGNED";
    }

    @Override
    public int compareTo(Incident other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return String.format("[ID:%d | %s | %s | Sev:%d | Status:%s | %s]",
                id, sector, description, severity, status, location);
    }
}

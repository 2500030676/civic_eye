package civiceye.model;

public class Complaint implements Comparable<Complaint> {
    public int complaintId;
    public String citizenId;
    public String sector;
    public String description;
    public String status;
    public int priority;       // 1 (low) to 5 (high)
    public long filedAt;
    public String location;

    public Complaint(int complaintId, String citizenId, String sector, String description, int priority, String location) {
        this.complaintId = complaintId;
        this.citizenId = citizenId;
        this.sector = sector;
        this.description = description;
        this.priority = priority;
        this.location = location;
        this.status = "PENDING";
        this.filedAt = System.currentTimeMillis();
    }

    @Override
    public int compareTo(Complaint other) {
        return Integer.compare(this.complaintId, other.complaintId);
    }

    @Override
    public String toString() {
        return String.format("[CID:%d | Citizen:%s | %s | %s | Pri:%d | Status:%s]",
                complaintId, citizenId, sector, description, priority, status);
    }
}

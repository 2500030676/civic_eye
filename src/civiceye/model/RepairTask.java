package civiceye.model;

public class RepairTask {
    public String name;
    public int cost;
    public int value;   // impact/priority score

    public RepairTask(String name, int cost, int value) {
        this.name = name;
        this.cost = cost;
        this.value = value;
    }

    @Override
    public String toString() {
        return String.format("[Task: %s | Cost: %d | Value: %d]", name, cost, value);
    }
}

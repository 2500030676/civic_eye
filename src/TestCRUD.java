import civiceye.model.*;
import civiceye.util.*;

public class TestCRUD {
    public static void main(String[] args) throws Exception {

        // INCIDENT
        IncidentDAO iDao = new IncidentDAO();
        iDao.insert(new Incident(0, "East", "Flooding reported", 4, "Lake Road"));
        iDao.getAll();
        iDao.updateStatus(1, "IN_PROGRESS");
        iDao.delete(1);

        // DEPLOYMENT
        DeploymentDAO dDao = new DeploymentDAO();
        dDao.insert(new Deployment("TEAM_A", 1, 5, "South"));
        dDao.getAll();
        dDao.updateSector("TEAM_A", "North");
        dDao.delete("TEAM_A");

        // REPAIR TASK
        RepairTaskDAO rDao = new RepairTaskDAO();
        rDao.insert(new RepairTask("Fix Pipe", 500, 8));
        rDao.getAll();
        rDao.update(1, 600, 9);
        rDao.delete(1);
    }
}
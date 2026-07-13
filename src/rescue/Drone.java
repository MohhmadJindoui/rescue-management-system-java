package rescue;

public class Drone extends Responder implements DroneParticipant {
    private double workNoCharge;
    private int reportedFailures;

    public Drone(int id, ClearanceLevel clearance, boolean busy, double workNoCharge, int reportedFailures) {
        super(id, clearance, busy);
        setId(id);
        setReportedFailures(reportedFailures);
        setWorkNoCharge(workNoCharge);
    }

    @Override
    public void setId(int id) {
        if (String.valueOf(id).length() != 5) {
            throw new IllegalArgumentException("Drone id must have 5 digits!");
        }
        super.setId(id);
    }

    public double getWorkNoCharge() {
        return workNoCharge;
    }

    public void setWorkNoCharge(double workNoCharge) {
        if (workNoCharge < 0) {
            throw new IllegalArgumentException("Invalid workNoCharge!");
        }
        this.workNoCharge = workNoCharge;
    }

    public void setWorkNoCharge() {
        this.workNoCharge = NationalRescueAuthority.getDroneWorkNoCharge();
    }

    public int getReportedFailures() {
        return reportedFailures;
    }

    public void setReportedFailures(int reportedFailures) {
        if (reportedFailures < 0) {
            throw new IllegalArgumentException("Invalid reportedFailures!");
        }
        this.reportedFailures = reportedFailures;
    }

    public void addAFailure() {
        this.reportedFailures++;
    }

    @Override
    public void didWork(double hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        this.workNoCharge -= hours;
    }

    @Override
    public boolean canWorkHours(double hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        return workNoCharge >= hours;
    }

    public void retreatToChargingStation() {
        System.out.println("Drone " + getId() + ": Returning to charging station");
    }

    @Override
    public void collectEvidence() {
        System.out.println("Drone " + getId() + ": Important evidence collected!");
    }

    @Override
    public void shareLocation() {
        System.out.println("Drone " + getId() + ": I’m sending my exact location now!");
    }

    @Override
    public String toString() {
        return super.toString() +
                ", workNoCharge=" + workNoCharge +
                ", reportedFailures=" + reportedFailures;
    }
}
package rescue;

import java.io.Serial;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class Incident implements Identifiable<String>{
    private String type;
    private int serialNumber;
    private ClearanceLevel clearance;
    private double hours;
    private ArrayList<Responder> contributors;
    private DispatcherAssignment controlRoom;
    private FieldAssignment inField;

    public Incident(String type, int serialNumber, ClearanceLevel clearance,
                    double hours, int numDispatchers, int room,
                    int numMedics, int numDrones) {
        setType(type);
        setSerialNumber(serialNumber);
        setClearance(clearance);
        setHours(hours);

        this.contributors = new ArrayList<>();
        this.controlRoom = new DispatcherAssignment(numDispatchers, room);
        this.inField = new FieldAssignment(numMedics, numDrones);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Invalid type!");
        }
        this.type = type;
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(int serialNumber) {
        if (serialNumber <= 0) {
            throw new IllegalArgumentException("Invalid serial number!");
        }
        this.serialNumber = serialNumber;
    }

    public ClearanceLevel getClearance() {
        return clearance;
    }

    public void setClearance(ClearanceLevel clearance) {
        if (clearance == null) {
            throw new IllegalArgumentException("Invalid clearance!");
        }
        this.clearance = clearance;
    }

    public double getHours() {
        return hours;
    }

    public void setHours(double hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        this.hours = hours;
    }

    public ArrayList<Responder> getContributors() {
        return contributors;
    }

    public DispatcherAssignment getControlRoom() {
        return controlRoom;
    }

    public FieldAssignment getInField() {
        return inField;
    }

    public void setContributors() {
        contributors.clear();

        for (Dispatcher d : controlRoom.getDispatchers()) {
            contributors.add(d);
        }

        for (FieldParticipant fp : inField.getFieldParticipants()) {
            contributors.add((Responder) fp);
        }
    }

    public void assignAll(ArrayList<Responder> responders) throws IncidentException {
        if (responders == null) {
            throw new IllegalArgumentException("Responders list is null!");
        }

        controlRoom.assignAllDispatchers(hours, clearance, responders);
        inField.assignAllFieldParticipants(hours, clearance, responders);
        setContributors();

    }
    @Override
    public String getKey(){
        return type+ "-"+ getSerialNumber();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Incident)) return false;
        Incident other = (Incident) obj;
        return this.serialNumber == other.serialNumber &&
                this.type.equals(other.type);
    }

    @Override
    public String toString() {
        return "Incident{" +
                "type='" + type + '\'' +
                ", serialNumber=" + serialNumber +
                ", clearance=" + clearance +
                ", hours=" + hours +
                '}';
    }
}
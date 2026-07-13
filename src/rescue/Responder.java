package rescue;

import java.util.Objects;

public abstract class Responder implements Identifiable<Integer> {
    private int id;
    private ClearanceLevel clearance;
    private boolean busy;

    public Responder(int id, ClearanceLevel clearance, boolean busy) {
        setId(id);
        setClearance(clearance);
        setBusy(busy);
    }

    public boolean isBusy() {
        return busy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid id!");
        }
        this.id = id;
    }

    public ClearanceLevel getClearance() {
        return clearance;
    }

    public void setClearance(ClearanceLevel clearance) {
        if (clearance == null) {
            throw new IllegalArgumentException("Clearance cannot be null!");
        }
        this.clearance = clearance;
    }

    public boolean getBusy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    public boolean canWork(Incident in) {
        if (in == null) {
            throw new IllegalArgumentException("Incident is null!");
        }

        if (busy) {
            return false;
        }

        if (!canWorkHours(in.getHours())) {
            return false;
        }

        if (this.clearance.ordinal() < in.getClearance().ordinal()) {
            return false;
        }

        return true;
    }

    public void work(Incident in) {
        if (in == null) {
            throw new IllegalArgumentException("Incident is null!");
        }

        if (!canWork(in)) {
            throw new IllegalArgumentException("Responder cannot work on this incident!");
        }

        this.busy = true;
        didWork(in.getHours());
    }

    public abstract void didWork(double hours);

    public abstract boolean canWorkHours(double hours);

    @Override
    public Integer getKey(){
        return getId();
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Responder)) return false;
        Responder other = (Responder) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Responder{" +
                "id=" + id +
                ", clearance=" + clearance +
                ", busy=" + busy +
                '}';
    }
}
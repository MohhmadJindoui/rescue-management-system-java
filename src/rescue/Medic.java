package rescue;

public class Medic extends Human implements MedicParticipant {
    private Specialization specialization;

    public Medic(int id, ClearanceLevel clearance, boolean busy, String name, Specialization specialization) {
        super(id, clearance, busy, name);
        setSpecialization(specialization);
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        if (specialization == null) {
            throw new IllegalArgumentException("Invalid specialization!");
        }
        this.specialization = specialization;
    }

    @Override
    public void setSalary(double salary) {
        if (salary < NationalRescueAuthority.getMinSalaryMedic()) {
            throw new IllegalArgumentException("Unacceptably low salary!");
        }
        super.setSalary(salary);
    }

    @Override
    public boolean canWorkHours(double hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        return getWorkHours() + hours <= NationalRescueAuthority.getMedicMaxWork();
    }

    @Override
    public void retreatToAmbulance() {
        System.out.println("Medic " + getName() + ": Returning to ambulance");
    }

    @Override
    public void collectEvidence() {
        System.out.println("Medic " + getName() + ": Important evidence collected");
    }

    @Override
    public void shareLocation() {
        System.out.println("Medic " + getName() + ": I’m sending my exact location now!");
    }

    @Override
    public String toString() {
        return super.toString() + ", specialization=" + specialization;
    }
}
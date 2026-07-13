package rescue;

public abstract class Human extends Responder {
    private String name;
    private double workHours;
    private double salary;

    public Human(int id, ClearanceLevel clearance, boolean busy, String name) {
        super(id, clearance, busy);
        setName(name);
        this.salary = 0;
        this.workHours = 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid name!");
        }
        this.name = name;
    }

    public double getWorkHours() {
        return workHours;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (salary > this.salary) {
            this.salary = salary;
        } else {
            throw new IllegalArgumentException("Won't accept a demotion!");
        }
    }

    public void setZeroWorkHours() {
        this.workHours = 0;
    }

    @Override
    public void didWork(double hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        this.workHours += hours;
    }

    public abstract boolean canWorkHours(double hours);

    @Override
    public String toString() {
        return super.toString() +
                ", name='" + name + '\'' +
                ", workHours=" + workHours +
                ", salary=" + salary;
    }
}
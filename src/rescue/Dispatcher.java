package rescue;

public class Dispatcher extends Human implements Comparable<Dispatcher> {
    private int experience;
    private DrinkPreference drink;

    public Dispatcher(int id, ClearanceLevel clearance, boolean busy, String name,
                      double salary, int experience, DrinkPreference drink) {
        super(id, clearance, busy, name);
        setExperience(experience);
        setDrink(drink);
        setSalary(salary);
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        if (experience < 0) {
            throw new IllegalArgumentException("Invalid experience!");
        }
        this.experience = experience;
    }

    public DrinkPreference getDrink() {
        return drink;
    }

    public void setDrink(DrinkPreference drink) {
        if (drink == null) {
            throw new IllegalArgumentException("Invalid drink preference!");
        }
        this.drink = drink;
    }

    @Override
    public void setSalary(double salary) {
        if (salary < NationalRescueAuthority.getMinSalaryDispatcher()) {
            throw new IllegalArgumentException("Unacceptably low salary!");
        }
        super.setSalary(salary);
    }

    @Override
    public boolean canWorkHours(double hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Invalid hours!");
        }
        return getWorkHours() + hours <= NationalRescueAuthority.getDispatcherMaxWork();
    }

    @Override
    public int compareTo(Dispatcher other) {
        if (other == null) {
            throw new IllegalArgumentException("Dispatcher is null!");
        }
        return Integer.compare(this.experience, other.experience);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", experience=" + experience +
                ", drink=" + drink;
    }
}
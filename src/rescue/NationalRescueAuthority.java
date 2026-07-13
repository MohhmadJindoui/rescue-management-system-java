package rescue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Collections;
import java.util.Comparator;

public class NationalRescueAuthority {

    private static int medicMaxWork;
    private static int dispatcherMaxWork;
    private static double minSalaryDispatcher;
    private static double minSalaryMedic;
    private static int droneWorkNoCharge;

    private Registry<Integer, Responder> responders;
    private Registry<String, Incident> incidents;

    public NationalRescueAuthority(int medicMaxWork, int dispatcherMaxWork,
                                   int droneWorkNoCharge,
                                   double minSalaryMedic,
                                   double minSalaryDispatcher) {
        setMedicMaxWork(medicMaxWork);
        setDispatcherMaxWork(dispatcherMaxWork);
        setDroneWorkNoCharge(droneWorkNoCharge);
        setMinSalaryMedic(minSalaryMedic);
        setMinSalaryDispatcher(minSalaryDispatcher);
        responders = new Registry<>();
        incidents = new Registry<>();
    }

    public static int getMedicMaxWork() { return medicMaxWork; }
    public void setMedicMaxWork(int medicMaxWork) {
        if (medicMaxWork < 0) throw new IllegalArgumentException("Invalid medic max work!");
        NationalRescueAuthority.medicMaxWork = medicMaxWork;
    }

    public static int getDispatcherMaxWork() { return dispatcherMaxWork; }
    public void setDispatcherMaxWork(int dispatcherMaxWork) {
        if (dispatcherMaxWork < 0) throw new IllegalArgumentException("Invalid dispatcher max work!");
        NationalRescueAuthority.dispatcherMaxWork = dispatcherMaxWork;
    }

    public static double getMinSalaryDispatcher() { return minSalaryDispatcher; }
    public void setMinSalaryDispatcher(double minSalaryDispatcher) {
        if (minSalaryDispatcher < 0) throw new IllegalArgumentException("Invalid minimum dispatcher salary!");
        NationalRescueAuthority.minSalaryDispatcher = minSalaryDispatcher;
    }

    public static double getMinSalaryMedic() { return minSalaryMedic; }
    public void setMinSalaryMedic(double minSalaryMedic) {
        if (minSalaryMedic < 0) throw new IllegalArgumentException("Invalid minimum medic salary!");
        NationalRescueAuthority.minSalaryMedic = minSalaryMedic;
    }

    public static int getDroneWorkNoCharge() { return droneWorkNoCharge; }
    public void setDroneWorkNoCharge(int droneWorkNoCharge) {
        if (droneWorkNoCharge < 0) throw new IllegalArgumentException("Invalid drone work no charge!");
        NationalRescueAuthority.droneWorkNoCharge = droneWorkNoCharge;
    }


    public void newWeek() {
        for (Responder r : responders.getAll()) {
            r.setBusy(false);
            if (r instanceof Human) ((Human) r).setZeroWorkHours();
            if (r instanceof Drone) ((Drone) r).setWorkNoCharge();
        }
    }


    public boolean addResponder(Responder r) {
        if (r == null) return false;
        return responders.add(r);
    }

    public boolean removeResponder(Responder r) {
        if (r == null) return false;
        return responders.removeByKey(r.getId());
    }

    public Responder getResponderById(int id) {
        return responders.get(id);
    }

    public ArrayList<Responder> getAllResponders() {
        return responders.getAll();
    }
    public ArrayList<Responder> getResponders() {
        return responders.getAll();
    }

    public boolean addIncident(Incident in) {
        if (in == null) return false;
        return incidents.add(in);
    }

    public boolean removeIncident(Incident in) {
        if (in == null) return false;
        return incidents.removeByKey(in.getKey());
    }

    public Incident getIncidentByKey(String key) {
        return incidents.get(key);
    }

    public ArrayList<Incident> getAllIncidents() {
        return incidents.getAll();
    }


    public ArrayList<Incident> getIncidents() {
        return incidents.getAll();
    }


    public ArrayList<Responder> getRespondersByType(String type) {
        ArrayList<Responder> result = new ArrayList<>();

        if (type == null) return result;

        for (Responder r : responders.getAll()) {
            if (type.equals("MEDIC") && r instanceof Medic) result.add(r);
            else if (type.equals("DISPATCHER") && r instanceof Dispatcher) result.add(r);
            else if (type.equals("DRONE") && r instanceof Drone) result.add(r);
        }

        if (type.equals("MEDIC")) {
            Collections.sort(result, new Comparator<Responder>() {
                public int compare(Responder r1, Responder r2) {
                    return Integer.compare(r1.getId(), r2.getId());
                }
            });
        } else if (type.equals("DISPATCHER")) {
            Collections.sort(result, new Comparator<Responder>() {
                public int compare(Responder r1, Responder r2) {
                    Dispatcher d1 = (Dispatcher) r1;
                    Dispatcher d2 = (Dispatcher) r2;
                    int cmp = Integer.compare(d1.getExperience(), d2.getExperience());
                    if (cmp != 0) return cmp;
                    return Integer.compare(d1.getId(), d2.getId());
                }
            });
        } else if (type.equals("DRONE")) {
            Collections.sort(result, new Comparator<Responder>() {
                public int compare(Responder r1, Responder r2) {
                    Drone d1 = (Drone) r1;
                    Drone d2 = (Drone) r2;
                    int cmp = Double.compare(d1.getWorkNoCharge(), d2.getWorkNoCharge());
                    if (cmp != 0) return cmp;
                    return Integer.compare(d1.getId(), d2.getId());
                }
            });
        } else {
            result.clear();
        }

        return result;
    }

    public ArrayList<Incident> getAllIncidentsSorted() {
        ArrayList<Incident> result = incidents.getAll();

        Collections.sort(result, new Comparator<Incident>() {
            public int compare(Incident i1, Incident i2) {
                int cmp = i1.getType().compareTo(i2.getType());
                if (cmp != 0) return cmp;
                return Integer.compare(i1.getSerialNumber(), i2.getSerialNumber());
            }
        });

        return result;
    }

    public void assignAll() {
        ArrayList<Incident> sortedIncidents = getAllIncidentsSorted();


        HashSet<String> assignedKeys = new HashSet<>();

        for (Incident in : sortedIncidents) {
            if (in.getContributors().size() > 0 || assignedKeys.contains(in.getKey())) continue;

            try {
                in.assignAll(responders.getAll());
                assignedKeys.add(in.getKey());
            } catch (Exception e) {
                FileManager.logAssignError(in.getKey(), e.getMessage());
            }
        }
    }

    public void exportReport(String path) {
        try {
            File file = new File(path);
            if (file.getParentFile() != null) file.getParentFile().mkdirs();

            FileWriter fw = new FileWriter(file);
            ArrayList<Incident> sortedIncidents = getAllIncidentsSorted();

            int assigned = 0, unassigned = 0;
            for (Incident in : sortedIncidents) {
                if (in.getContributors().size() > 0) assigned++;
                else unassigned++;
            }

            fw.write("PROJECT_RESCUE_REPORT\n");
            fw.write("RESPONDERS_COUNT=" + responders.size() + "\n");
            fw.write("INCIDENTS_COUNT=" + incidents.size() + "\n");
            fw.write("ASSIGNED_INCIDENTS_COUNT=" + assigned + "\n");
            fw.write("UNASSIGNED_INCIDENTS_COUNT=" + unassigned + "\n");
            fw.write("\n");
            fw.write("RESPONDERS\n");
            writeRespondersByType(fw, "MEDIC");
            writeRespondersByType(fw, "DISPATCHER");
            writeRespondersByType(fw, "DRONE");
            fw.write("\n");
            fw.write("INCIDENTS\n");
            for (Incident in : sortedIncidents) {
                String status = in.getContributors().size() > 0 ? "ASSIGNED" : "UNASSIGNED";
                fw.write("INCIDENT," +
                        in.getType() + "," +
                        in.getSerialNumber() + "," +
                        in.getClearance() + "," +
                        String.format("%.1f", in.getHours()) + "," +
                        status + "," +
                        in.getContributors().size() + "\n");
            }
            fw.write("\n");
            fw.write("END_REPORT\n");
            fw.close();

        } catch (IOException e) {
            FileManager.logError(path, 0, "Cannot write file");
        }
    }

    private void writeRespondersByType(FileWriter fw, String type) throws IOException {
        for (Responder r : getRespondersByType(type)) {
            if (r instanceof Medic) {
                Medic m = (Medic) r;
                fw.write("MEDIC," + m.getId() + "," + m.getName() + "," +
                        m.getClearance() + "," + m.getSpecialization() + "," +
                        String.format("%.1f", m.getWorkHours()) + "," +
                        String.format("%.1f", m.getSalary()) + "," +
                        m.getBusy() + "\n");
            } else if (r instanceof Dispatcher) {
                Dispatcher d = (Dispatcher) r;
                fw.write("DISPATCHER," + d.getId() + "," + d.getName() + "," +
                        d.getClearance() + "," + d.getExperience() + "," +
                        d.getDrink() + "," +
                        String.format("%.1f", d.getWorkHours()) + "," +
                        String.format("%.1f", d.getSalary()) + "," +
                        d.getBusy() + "\n");
            } else if (r instanceof Drone) {
                Drone d = (Drone) r;
                fw.write("DRONE," + d.getId() + "," + d.getClearance() + "," +
                        String.format("%.1f", d.getWorkNoCharge()) + "," +
                        d.getReportedFailures() + "," +
                        d.getBusy() + "\n");
            }
        }
    }
}
package rescue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class FieldAssignment {

    private int numMedics;
    private int numDrones;
    private ArrayList<FieldParticipant> fieldParticipants;

    public FieldAssignment(int numMedics, int numDrones) {
        this.numMedics = numMedics;
        this.numDrones = numDrones;
        this.fieldParticipants = new ArrayList<>();
    }

    public ArrayList<FieldParticipant> getFieldParticipants() {
        return fieldParticipants;
    }

    public void assignAllFieldParticipants(double hours, ClearanceLevel clearance,
                                           ArrayList<Responder> responders)
            throws AssignFieldException {

        if (hours <= 0 || clearance == null || responders == null) {
            throw new IllegalArgumentException("Invalid parameter!");
        }

        fieldParticipants.clear();

        assignMedics(responders, hours, clearance);
        assignDrones(responders, hours, clearance);
    }

    private void assignMedics(ArrayList<Responder> responders, double hours, ClearanceLevel clearance)
            throws AssignFieldException {

        if (numMedics == 0) return;

        ArrayList<Medic> paramedics = new ArrayList<>();
        ArrayList<Medic> navigators = new ArrayList<>();
        ArrayList<Medic> searchers  = new ArrayList<>();
        ArrayList<Medic> trainees   = new ArrayList<>();

        for (Responder r : responders) {
            if (!r.getBusy()
                    && r.canWorkHours(hours)
                    && r.getClearance().ordinal() >= clearance.ordinal()
                    && r instanceof Medic) {

                Medic m = (Medic) r;
                switch (m.getSpecialization()) {
                    case PARAMEDIC -> paramedics.add(m);
                    case NAVIGATOR -> navigators.add(m);
                    case SEARCHER  -> searchers.add(m);
                    case TRAINEE   -> trainees.add(m);
                }
            }
        }

        Collections.sort(paramedics, (m1, m2) -> Integer.compare(m1.getId(), m2.getId()));
        Collections.sort(navigators, (m1, m2) -> Integer.compare(m1.getId(), m2.getId()));
        Collections.sort(searchers,  (m1, m2) -> Integer.compare(m1.getId(), m2.getId()));
        Collections.sort(trainees,   (m1, m2) -> Integer.compare(m1.getId(), m2.getId()));

        ArrayList<Medic> chosen = new ArrayList<>();

        if (numMedics == 1) {
            if (clearance == ClearanceLevel.HIGH) {
                if (!paramedics.isEmpty()) {
                    chosen.add(paramedics.remove(0));
                } else if (!trainees.isEmpty()) {
                    chosen.add(trainees.remove(0));
                } else if (!searchers.isEmpty()) {
                    chosen.add(searchers.remove(0));
                } else if (!navigators.isEmpty()) {
                    chosen.add(navigators.remove(0));
                }
            } else {
                if (!trainees.isEmpty()) {
                    chosen.add(trainees.remove(0));
                } else if (!searchers.isEmpty()) {
                    chosen.add(searchers.remove(0));
                } else if (!paramedics.isEmpty()) {
                    chosen.add(paramedics.remove(0));
                } else if (!navigators.isEmpty()) {
                    chosen.add(navigators.remove(0));
                }
            }

        } else {
            int paramedicCount = Math.min(2, Math.min(paramedics.size(), numMedics));
            for (int i = 0; i < paramedicCount; i++) {
                chosen.add(paramedics.remove(0));
            }

            if (chosen.size() < numMedics && !chosen.isEmpty() && !navigators.isEmpty()) {
                chosen.add(navigators.remove(0));
            }

            int left = numMedics - chosen.size();
            while (left > 0) {
                if (!searchers.isEmpty() && !trainees.isEmpty() && left >= 2) {
                    chosen.add(searchers.remove(0));
                    chosen.add(trainees.remove(0));
                    left -= 2;
                } else if (!trainees.isEmpty()) {
                    chosen.add(trainees.remove(0));
                    left--;
                } else if (!searchers.isEmpty()) {
                    chosen.add(searchers.remove(0));
                    left--;
                } else if (!paramedics.isEmpty()) {
                    chosen.add(paramedics.remove(0));
                    left--;
                } else if (!navigators.isEmpty()) {
                    chosen.add(navigators.remove(0));
                    left--;
                } else {
                    break;
                }
            }
        }

        if (chosen.size() < numMedics)
            throw new AssignFieldException("Not enough medics");

        for (Medic m : chosen) {
            fieldParticipants.add(m);
            m.setBusy(true);
            m.didWork(hours);
        }
    }

    private void assignDrones(ArrayList<Responder> responders, double hours, ClearanceLevel clearance) {

        if (numDrones == 0) return;

        ArrayList<Drone> drones = new ArrayList<>();

        for (Responder r : responders) {
            if (!r.getBusy()
                    && r.canWorkHours(hours)
                    && r.getClearance().ordinal() >= clearance.ordinal()
                    && r instanceof Drone) {
                drones.add((Drone) r);
            }
        }

        if (drones.isEmpty()) return;

        Collections.sort(drones, (d1, d2) -> {
            int cmp = Integer.compare(d1.getReportedFailures(), d2.getReportedFailures());
            if (cmp != 0) return cmp;
            return Integer.compare(d1.getId(), d2.getId());
        });


        int allowedSize = (drones.size() + 1) / 2;
        int startIndex = drones.size() - allowedSize;
        ArrayList<Drone> allowed = new ArrayList<>(drones.subList(startIndex, drones.size()));

        for (int i = 0; i < numDrones; i++) {

            Drone best = null;

            for (Drone d : allowed) {
                if (d.getWorkNoCharge() >= hours) {
                    if (best == null || d.getWorkNoCharge() < best.getWorkNoCharge()) {
                        best = d;
                    }
                }
            }

            if (best != null) {
                best.didWork(hours);
                best.setBusy(true);
                fieldParticipants.add(best);
                allowed.remove(best);
            }
        }
    }
}
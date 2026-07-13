package rescue;

import java.util.ArrayList;
import java.util.Collections;

public class DispatcherAssignment {
    private int numDispatchers;
    private ArrayList<Dispatcher> dispatchers;
    private int room;

    public DispatcherAssignment(int numDispatchers, int room) {
        setNumDispatchers(numDispatchers);
        setRoom(room);
        this.dispatchers = new ArrayList<>();
    }

    public int getNumDispatchers() {
        return numDispatchers;
    }

    public void setNumDispatchers(int numDispatchers) {
        if (numDispatchers < 0) {
            throw new IllegalArgumentException("Invalid numDispatchers!");
        }
        this.numDispatchers = numDispatchers;
    }

    public ArrayList<Dispatcher> getDispatchers() {
        return dispatchers;
    }

    public int getRoom() {
        return room;
    }

    public void setRoom(int room) {
        if (room < 0) {
            throw new IllegalArgumentException("Invalid room!");
        }
        this.room = room;
    }

    public void assignAllDispatchers(double hours, ClearanceLevel clearance, ArrayList<Responder> responders)
            throws AssignDispatcherException {
        if (hours <= 0 || clearance == null || responders == null) {
            throw new IllegalArgumentException("Invalid parameter!");
        }

        dispatchers.clear();

        ArrayList<Dispatcher> dispatchersNotBusy = new ArrayList<>();

        for (Responder responder : responders) {
            if (responder instanceof Dispatcher) {
                Dispatcher dispatcher = (Dispatcher) responder;

                if (!dispatcher.getBusy()
                        && dispatcher.canWorkHours(hours)
                        && dispatcher.getClearance().ordinal() >= clearance.ordinal()) {
                    dispatchersNotBusy.add(dispatcher);
                }
            }
        }

        Collections.sort(dispatchersNotBusy);

        if (dispatchersNotBusy.size() < this.numDispatchers) {
            throw new AssignDispatcherException("Not enough dispatchers");
        }

        int high = (this.numDispatchers + 1) / 2;
        int low = this.numDispatchers / 2;

        for (int i = 0; i < high; i++) {
            Dispatcher d = dispatchersNotBusy.get(dispatchersNotBusy.size() - 1 - i);
            d.didWork(hours);
            d.setBusy(true);
            dispatchers.add(d);
        }

        for (int i = 0; i < low; i++) {
            Dispatcher d = dispatchersNotBusy.get(i);
            d.didWork(hours);
            d.setBusy(true);
            dispatchers.add(d);
        }

    }

    @Override
    public String toString() {
        return "DispatcherAssignment{" +
                "numDispatchers=" + numDispatchers +
                ", dispatchers=" + dispatchers +
                ", room=" + room +
                '}';
    }
}
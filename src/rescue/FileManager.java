package rescue;

import java.io.*;
import java.util.Scanner;

public class FileManager {

    private static ClearanceLevel parseClearance(String val, String path, int line) {
        try {
            return ClearanceLevel.valueOf(val.trim());
        } catch (IllegalArgumentException e) {
            logError(path, line, "Invalid clearance");
            return null;
        }
    }

    public static void loadResponders(String path, NationalRescueAuthority system) {
        File file = new File(path);

        if (!file.canRead()) {
            logError(path, 0, "Cannot read file");
            return;
        }

        try {
            Scanner scanner = new Scanner(file);
            int lineNumber = 0;

            if (scanner.hasNextLine()) {
                scanner.nextLine();
                lineNumber++;
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                lineNumber++;

                String[] parts = line.split(",", -1);

                if (parts.length != 10) {
                    logError(path, lineNumber, "Invalid row format");
                    continue;
                }

                String type = parts[0].trim();

                if (type.equals("MEDIC")) {
                    parseMedic(parts, path, lineNumber, system);
                } else if (type.equals("DISPATCHER")) {
                    parseDispatcher(parts, path, lineNumber, system);
                } else if (type.equals("DRONE")) {
                    parseDrone(parts, path, lineNumber, system);
                } else {
                    logError(path, lineNumber, "Invalid type");
                }
            }

            scanner.close();

        } catch (IOException e) {
            logError(path, 0, "Cannot read file");
        }
    }

    public static void loadIncidents(String path, NationalRescueAuthority system) {
        File file = new File(path);

        if (!file.canRead()) {
            logError(path, 0, "Cannot read file");
            return;
        }

        try {
            Scanner scanner = new Scanner(file);
            int lineNumber = 0;

            if (scanner.hasNextLine()) {
                scanner.nextLine();
                lineNumber++;
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                lineNumber++;

                String[] parts = line.split(",", -1);

                if (parts.length != 8) {
                    logError(path, lineNumber, "Invalid row format");
                    continue;
                }

                parseIncident(parts, path, lineNumber, system);
            }

            scanner.close();

        } catch (IOException e) {
            logError(path, 0, "Cannot read file");
        }
    }

    public static void processCommands(String path, NationalRescueAuthority system) {
        File file = new File(path);

        try {
            Scanner scanner = new Scanner(file);
            int lineNumber = 0;

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                lineNumber++;

                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }

                String[] parts = line.trim().split("\\s+");
                String command = parts[0];

                if (command.equals("LOAD_DATA")) {
                    if (parts.length != 3) {
                        logError("commands", lineNumber, "Invalid command format");
                        continue;
                    }
                    loadResponders(parts[1], system);
                    loadIncidents(parts[2], system);

                } else if (command.equals("ASSIGN_ALL")) {
                    if (parts.length != 1) {
                        logError("commands", lineNumber, "Invalid command format");
                        continue;
                    }
                    system.assignAll();

                } else if (command.equals("EXPORT_REPORT")) {
                    if (parts.length != 2) {
                        logError("commands", lineNumber, "Invalid command format");
                        continue;
                    }
                    system.exportReport(parts[1]);

                } else {
                    logError("commands", lineNumber, "Unknown command");
                }
            }

            scanner.close();

        } catch (IOException e) {
            logError(path, 0, "Cannot read file");
        }
    }

    public static void logError(String fileName, int lineNumber, String message) {
        try {
            File file = new File("output/errors.log");
            file.getParentFile().mkdirs();
            FileWriter fw = new FileWriter(file, true);
            fw.write("ERROR," + fileName + "," + lineNumber + "," + message + "\n");
            fw.close();
        } catch (IOException e) {
            System.err.println("Cannot write to errors.log");
        }
    }

    public static void logAssignError(String incidentKey, String message) {
        try {
            File file = new File("output/errors.log");
            file.getParentFile().mkdirs();
            FileWriter fw = new FileWriter(file, true);
            fw.write("ERROR,ASSIGN_ALL," + incidentKey + "," + message + "\n");
            fw.close();
        } catch (IOException e) {
            System.err.println("Cannot write to errors.log");
        }
    }
    public static void clearErrorLog() {
        try {
            File file = new File("output/errors.log");
            file.getParentFile().mkdirs();
            FileWriter fw = new FileWriter(file, false);
            fw.close();
        } catch (IOException e) {
            System.err.println("Cannot clear errors.log");
        }
    }

    private static void parseMedic(String[] parts, String path, int line, NationalRescueAuthority system) {

        int id;
        try {
            id = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid id");
            return;
        }
        if (String.valueOf(id).length() != 9) {
            logError(path, line, "Invalid id");
            return;
        }

        String name = parts[2].trim();

        ClearanceLevel clearance = parseClearance(parts[3].trim(), path, line);
        if (clearance == null) return;

        Specialization spec;
        try {
            spec = Specialization.valueOf(parts[4].trim());
        } catch (IllegalArgumentException e) {
            logError(path, line, "Invalid specialization");
            return;
        }


        if (!parts[5].trim().isEmpty()) { logError(path, line, "Invalid experience"); return; }
        if (!parts[6].trim().isEmpty()) { logError(path, line, "Invalid drink"); return; }
        if (!parts[7].trim().isEmpty()) { logError(path, line, "Invalid work no charge"); return; }
        if (!parts[8].trim().isEmpty()) { logError(path, line, "Invalid failures"); return; }

        double salary;
        try {
            salary = Double.parseDouble(parts[9].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid salary");
            return;
        }

        try {
            Medic m = new Medic(id, clearance, false, name, spec);
            m.setSalary(salary);
            if (!system.addResponder(m)) {
                logError(path, line, "Duplicate responder");
            }
        } catch (IllegalArgumentException e) {
            logError(path, line, "Invalid salary");
        }
    }

    private static void parseDispatcher(String[] parts, String path, int line, NationalRescueAuthority system) {

        int id;
        try {
            id = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid id");
            return;
        }
        if (String.valueOf(id).length() != 9) {
            logError(path, line, "Invalid id");
            return;
        }


        String name = parts[2].trim();


        ClearanceLevel clearance = parseClearance(parts[3].trim(), path, line);
        if (clearance == null) return;


        if (!parts[4].trim().isEmpty()) { logError(path, line, "Invalid specialization"); return; }


        int experience;
        try {
            experience = Integer.parseInt(parts[5].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid experience");
            return;
        }


        DrinkPreference drink;
        try {
            drink = DrinkPreference.valueOf(parts[6].trim());
        } catch (IllegalArgumentException e) {
            logError(path, line, "Invalid drink");
            return;
        }


        if (!parts[7].trim().isEmpty()) { logError(path, line, "Invalid work no charge"); return; }
        if (!parts[8].trim().isEmpty()) { logError(path, line, "Invalid failures"); return; }


        double salary;
        try {
            salary = Double.parseDouble(parts[9].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid salary");
            return;
        }

        try {
            Dispatcher d = new Dispatcher(id, clearance, false, name, salary, experience, drink);
            if (!system.addResponder(d)) {
                logError(path, line, "Duplicate responder");
            }
        } catch (IllegalArgumentException e) {
            logError(path, line, "Invalid salary");
        }
    }

    private static void parseDrone(String[] parts, String path, int line, NationalRescueAuthority system) {

        int id;
        try {
            id = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid id");
            return;
        }


        if (!parts[2].trim().isEmpty()) { logError(path, line, "Invalid name"); return; }


        ClearanceLevel clearance = parseClearance(parts[3].trim(), path, line);
        if (clearance == null) return;


        if (!parts[4].trim().isEmpty()) { logError(path, line, "Invalid specialization"); return; }
        if (!parts[5].trim().isEmpty()) { logError(path, line, "Invalid experience"); return; }
        if (!parts[6].trim().isEmpty()) { logError(path, line, "Invalid drink"); return; }


        double workNoCharge;
        try {
            workNoCharge = Double.parseDouble(parts[7].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid work no charge");
            return;
        }

        int failures;
        try {
            failures = Integer.parseInt(parts[8].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid failures");
            return;
        }

        if (!parts[9].trim().isEmpty()) { logError(path, line, "Invalid salary"); return; }

        try {
            Drone d = new Drone(id, clearance, false, workNoCharge, failures);
            if (!system.addResponder(d)) {
                logError(path, line, "Duplicate responder");
            }
        } catch (IllegalArgumentException e) {
            logError(path, line, e.getMessage());
        }
    }


    private static void parseIncident(String[] parts, String path, int line, NationalRescueAuthority system) {

        String type = parts[0].trim();
        if (type.isEmpty()) { logError(path, line, "Invalid incident type"); return; }


        int serial;
        try {
            serial = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid serial");
            return;
        }
        if (serial <= 0) { logError(path, line, "Invalid serial"); return; }


        ClearanceLevel clearance = parseClearance(parts[2].trim(), path, line);
        if (clearance == null) return;


        double hours;
        try {
            hours = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid hours");
            return;
        }
        if (hours <= 0) { logError(path, line, "Invalid hours"); return; }


        int dispatchers;
        try {
            dispatchers = Integer.parseInt(parts[4].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid dispatchers");
            return;
        }
        if (dispatchers < 0) { logError(path, line, "Invalid dispatchers"); return; }


        int room;
        try {
            room = Integer.parseInt(parts[5].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid room");
            return;
        }
        if (room <= 0) { logError(path, line, "Invalid room"); return; }


        int medics;
        try {
            medics = Integer.parseInt(parts[6].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid medics");
            return;
        }
        if (medics < 0) { logError(path, line, "Invalid medics"); return; }


        int drones;
        try {
            drones = Integer.parseInt(parts[7].trim());
        } catch (NumberFormatException e) {
            logError(path, line, "Invalid drones");
            return;
        }
        if (drones < 0) { logError(path, line, "Invalid drones"); return; }

        Incident incident = new Incident(type, serial, clearance, hours, dispatchers, room, medics, drones);
        if (!system.addIncident(incident)) {
            logError(path, line, "Duplicate incident");
        }
    }
}
package rescue;

import java.io.File;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("ERROR: Missing commands file");
            return;
        }

        if (args.length > 1) {
            System.out.println("ERROR: Invalid arguments");
            return;
        }

        File commandsFile = new File(args[0]);
        if (!commandsFile.exists() || !commandsFile.canRead()) {
            System.out.println("ERROR: Cannot read commands file");
            return;
        }

        FileManager.clearErrorLog();

        NationalRescueAuthority system = new NationalRescueAuthority(
                40,   // medicMaxWork
                45,   // dispatcherMaxWork
                20,   // droneWorkNoCharge
                7000, // minSalaryMedic
                6000  // minSalaryDispatcher
        );

        FileManager.processCommands(args[0], system);
    }
}
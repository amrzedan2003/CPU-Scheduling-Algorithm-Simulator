
/*
 * Name: Amr Zedan
 * Student ID: 1210239
 * Section: S.3, Dr.Bashar Tahayna
 */

import java.util.Scanner;

public class Main {
    public static final int MAX_TIME = 200;

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println(":::::::::::::: Scheduling Algorithms ::::::::::::::");
        System.out.println("===================================================");
        System.out.println("Select the scheduling algorithm:\n");
        System.out.println("(1) First Come First Serve Scheduling");
        System.out.println("(2) Shortest Job First Scheduling");
        System.out.println("(3) Shortest Remaining Time First Scheduling");
        System.out.println("(4) Round Robin Scheduling");
        System.out.println("(5) Preemptive Priority Scheduling");
        System.out.println("(6) Non-Preemptive Priority Scheduling");

        while (true) {
            Scanner scanner = new Scanner(System.in);

            System.out.print("\nEnter the algorithm number from the menu (OR enter 7 to exit): ");
            int select = scanner.nextInt();
            System.out.println();

            Process[] processes = initializeProcesses();
            Algorithms algorithm = new Algorithms(processes, MAX_TIME);

            if (select == 1)
                algorithm.FCFS();
            else if (select == 2)
                algorithm.SJF();
            else if (select == 3)
                algorithm.SRTF();
            else if (select == 4)
                algorithm.RoundRobin();
            else if (select == 5)
                algorithm.PreemptivePriority();
            else if (select == 6)
                algorithm.NonPreemptivePriority();
            else if (select == 7) {
                scanner.close();
                System.out.println("Exiting program ...");
                System.exit(0);
            } else
                System.out.println("Invalid Input, Try Again!");
        }
    }

    public static Process[] initializeProcesses() {
        return new Process[] {
                new Process(1, 0, 10, 2, 0),
                new Process(2, 1, 8, 4, 0),
                new Process(3, 3, 14, 6, 0),
                new Process(4, 4, 7, 8, 0),
                new Process(5, 6, 5, 3, 0),
                new Process(6, 7, 4, 6, 0),
                new Process(7, 8, 6, 9, 0)
        };
    }
}
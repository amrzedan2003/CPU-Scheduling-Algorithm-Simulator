import java.util.*;

public class Algorithms {
    public Process[] processes;
    public Process runningProcess;
    public Queue<Process> readyQueue;
    public LinkedList<Process> waitingQueue;
    public int maxTime;

    public Algorithms(Process[] processes, int maxTime) {
        this.processes = Arrays.copyOf(processes, processes.length);
        this.maxTime = maxTime;
    }

    public void printQueue(Queue<Process> queue) {
        for (int i = 0; i < queue.size(); i++) {
            Process process = (Process) queue.toArray()[i];
            System.out.print("P" + process.getPid() + " ");
        }
    }

    public void printGanttEntry(Process process, int currentTime) {
        int startTime = process.getReleaseTime();
        int finishTime = currentTime;
        System.out.printf("%-3s |%s| %-3s \t", startTime, "P" + process.getPid(), finishTime);
    }

    public void printAvgCalculations(Process[] processes) {
        double avgWaiting = avgWaitingTime(processes);
        double avgTurnaround = avgTurnaroundTime(processes);

        System.out.println("\nAverage waiting time: " + avgWaiting);
        System.out.println("Average turnaround time: " + avgTurnaround);
        System.out.println("\n================================================================");
    }

    public static double avgWaitingTime(Process[] processes) {
        int sumWaiting = 0;
        System.out.println("");
        for (int i = 0; i < processes.length; i++) {
            if (processes[i].isExecuted) {
                sumWaiting += processes[i].waitingQueueTime;
            }
        }

        return (double) sumWaiting / countExecuted(processes);
    }

    public static double avgTurnaroundTime(Process[] processes) {
        int sumTurnaround = 0;
        for (int i = 0; i < processes.length; i++) {
            if (processes[i].isExecuted) {
                sumTurnaround += processes[i].interruptTime - processes[i].arrivalTime;
            }
        }
        return (double) sumTurnaround / countExecuted(processes);
    }

    public static int countExecuted(Process[] processes) {
        int count = 0;
        for (int i = 0; i < processes.length; i++) {
            if (processes[i].isExecuted) {
                count++;
            }
        }
        return count;
    }

    public void FCFS() {
        readyQueue = new LinkedList<>();
        waitingQueue = new LinkedList<>();

        runningProcess = processes[0];
        processes[0].setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(FSFS) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                // If a process arrives, add it to the ready queue and set its ready queue time
                if (processes[i].arrivalTime == time) {
                    readyQueue.offer(processes[i]);
                    processes[i].setReadyQueueTime(time);
                    break;
                }
            }

            // Check for processes returning from the waiting queue
            scanForComebackFCFS(waitingQueue, readyQueue, time);

            // If the running process is completed ==> update finish & interrupt times
            if (runningProcess.getRemainingTime() == 0) {
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                // Switch to next process in ready queue
                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.isExecuted = true;
                runningProcess.setReleaseTime(time);
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackFCFS(LinkedList<Process> waitingQueue, Queue<Process> readyQueue, int time) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                // Reset the remaining time of the process to its original burst time
                process.setRemainingTime(process.burstTime);
                // Add the process to the ready queue and set its ready queue time
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void SJF() {
        readyQueue = new PriorityQueue<>(processes.length, Comparator.comparing(Process::getBurstTime));
        waitingQueue = new LinkedList<>();

        runningProcess = processes[0];
        processes[0].setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(SJF) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                if (processes[i].arrivalTime == time) {
                    readyQueue.offer(processes[i]);
                    processes[i].setReadyQueueTime(time);
                    break;
                }
            }

            scanForComebackSJF(waitingQueue, readyQueue, time);

            // If the running process is completed ==> update finish & interrupt times
            if (runningProcess.getRemainingTime() == 0) {
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                // Switch to next process in ready queue
                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.setReadyQueueTime(time);
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackSJF(LinkedList<Process> waitingQueue, Queue<Process> readyQueue, int time) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                // Reset the remaining time of the process to its original burst time
                process.setRemainingTime(process.burstTime);
                // Add the process to the ready queue and set its ready queue time
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void SRTF() {
        // Priority queue for ready processes, sorted by remaining & arrival times
        readyQueue = new PriorityQueue<>(processes.length,
                Comparator.comparing(Process::getRemainingTime).thenComparing(Process::getReadyQueueTime));
        waitingQueue = new LinkedList<>();

        runningProcess = processes[0];
        runningProcess.setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(SRTF) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                if (processes[i].arrivalTime == time) {
                    readyQueue.offer(processes[i]);
                    processes[i].setReadyQueueTime(time);
                    break;
                }
            }

            scanForComebackSRTF(waitingQueue, readyQueue, time);

            // If the running process is completed ==> update finish & interrupt times
            if (runningProcess.getRemainingTime() == 0) {
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);
                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
            }

            // If the next process in the ready queue has shorter remaining time than the
            // running process
            else if (readyQueue.peek().getRemainingTime() < runningProcess.getRemainingTime()) {
                Process tempProcess = runningProcess;
                runningProcess.interruptTime = time;
                runningProcess.setReadyQueueTime(time);

                printGanttEntry(runningProcess, time);
                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                // Update release time and set the process as executed
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
                readyQueue.offer(tempProcess);
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackSRTF(LinkedList<Process> waitingQueue, Queue<Process> readyQueue, int time) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                process.setReadyQueueTime(time);
                process.setRemainingTime(process.burstTime);
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void RoundRobin() {
        readyQueue = new LinkedList<>();
        waitingQueue = new LinkedList<>();
        int timeQuantum = 5;

        runningProcess = processes[0];
        runningProcess.setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(Round Robin) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            boolean interruptProcess = true;
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                if (processes[i].arrivalTime == time) {
                    readyQueue.offer(processes[i]);
                    processes[i].setReadyQueueTime(time);
                    break;
                }
            }

            scanForComebackFCFS(waitingQueue, readyQueue, time);

            if (runningProcess.getRemainingTime() == 0) {
                interruptProcess = false; // To prevent interruption of the new process that is to be chosen
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
            }

            if (interruptProcess) {
                if ((time - runningProcess.getReleaseTime()) % timeQuantum == 0) {
                    Process tempProcess = runningProcess;
                    runningProcess.setReadyQueueTime(time);
                    runningProcess.interruptTime = time;
                    printGanttEntry(tempProcess, time);

                    count++;

                    if (count % 5 == 0) {
                        System.out.println();
                    }

                    runningProcess = readyQueue.poll();
                    runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                    runningProcess.setReleaseTime(time);
                    runningProcess.isExecuted = true;
                    readyQueue.offer(tempProcess);
                }
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackRR(LinkedList<Process> waitingQueue, Queue<Process> readyQueue, int time) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                process.setRemainingTime(process.burstTime);
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void NonPreemptivePriority() {
        // Priority queue for ready processes, sorted by remaining & arrival times
        readyQueue = new PriorityQueue<>(processes.length,
                Comparator.comparing(Process::getPriority).thenComparing(Process::getReadyQueueTime));
        waitingQueue = new LinkedList<>();
        int timeAging = 5;
        int priorities[] = new int[processes.length];

        // To store initial priorities of processes
        for (int i = 0; i < priorities.length; i++) {
            priorities[i] = processes[i].getPriority();
        }

        runningProcess = processes[0];
        runningProcess.setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(Non Preemptive Priority) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();
            decreasePriority(time, timeAging);

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                if (processes[i].arrivalTime == time) {
                    processes[i].setReadyQueueTime(time);
                    readyQueue.offer(processes[i]);
                    break;
                }
            }

            scanForComebackNonPreemptive(waitingQueue, readyQueue, time, priorities);

            if (runningProcess.getRemainingTime() == 0) {
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.isExecuted = true;
                runningProcess.setReleaseTime(time);
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackNonPreemptive(LinkedList<Process> waitingQueue, Queue<Process> readyQueue,
            int time, int priorities[]) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                process.setReadyQueueTime(time);
                process.setRemainingTime(process.burstTime);
                process.setPriority(priorities[process.getPid() - 1]);
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void PreemptivePriority() {
        // Priority queue for ready processes, sorted by remaining & arrival times
        readyQueue = new PriorityQueue<>(processes.length,
                Comparator.comparing(Process::getPriority).thenComparing(Process::getReadyQueueTime));
        waitingQueue = new LinkedList<>();
        int timeAging = 5;
        int priorities[] = new int[processes.length];

        // To store initial priorities of processes
        for (int i = 0; i < priorities.length; i++) {
            priorities[i] = processes[i].getPriority();
        }

        runningProcess = processes[0];
        runningProcess.setReleaseTime(0);
        runningProcess.isExecuted = true;

        System.out.println("(Preemptive Priority) Gantt Chart:");

        int count = 0; // Track the number of printed entries
        for (int time = 1; time < maxTime; time++) {
            runningProcess.incrementExecutionTime();
            runningProcess.decrementRemainingTime();

            decreasePriority(time, timeAging);

            // Scan for Arrival Process
            for (int i = 1; i < processes.length; i++) {
                // If a process with higher priority arrives, preempt the current running
                // process
                if ((processes[i].arrivalTime == time)
                        && (processes[i].getPriority() < runningProcess.getPriority())) {
                    Process tempProcess = runningProcess;
                    printGanttEntry(tempProcess, time);

                    count++;

                    if (count % 5 == 0) {
                        System.out.println();
                    }

                    // Switch to the arriving process with higher priority
                    runningProcess = processes[i];
                    runningProcess.isExecuted = true;
                    readyQueue.offer(tempProcess);
                    tempProcess.setReadyQueueTime(time);
                    runningProcess.setReleaseTime(time);
                    break;
                }
                // If a process arrives with priority lower than or equal to the current running
                // process
                else if (processes[i].arrivalTime == time) {
                    processes[i].setReadyQueueTime(time);
                    readyQueue.offer(processes[i]);
                    break;
                }
            }

            // Check for processes returning from waiting queue
            scanForComebackPreemptive(waitingQueue, readyQueue, time, priorities);

            // If the running process is completed
            if (runningProcess.getRemainingTime() == 0) {
                runningProcess.setFinishTime(time);
                runningProcess.setInterruptTime(time);
                waitingQueue.addLast(runningProcess);
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }

                // Switch to the process with the highest priority in the ready queue
                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
            }

            // If the next process in the ready queue has higher priority than the running
            // process
            if (readyQueue.peek().getPriority() < runningProcess.getPriority()) {
                printGanttEntry(runningProcess, time);

                count++;

                if (count % 5 == 0) {
                    System.out.println();
                }
                Process tempProcess = runningProcess;
                tempProcess.setReadyQueueTime(time);
                runningProcess = readyQueue.poll();
                runningProcess.waitingQueueTime += time - runningProcess.getReadyQueueTime();
                runningProcess.setReleaseTime(time);
                runningProcess.isExecuted = true;
                readyQueue.offer(tempProcess);
            }
        }

        // For the last process
        runningProcess.setFinishTime(maxTime);
        runningProcess.setInterruptTime(maxTime);
        printGanttEntry(runningProcess, maxTime);

        printAvgCalculations(processes);
    }

    public void scanForComebackPreemptive(LinkedList<Process> waitingQueue, Queue<Process> readyQueue,
            int time, int priorities[]) {
        for (int i = 0; i < waitingQueue.size(); i++) {
            Process process = waitingQueue.get(i);
            if ((process.getComeBack() + process.getFinishTime()) == time) {
                process.setReadyQueueTime(time);// Set ready queue time
                process.setRemainingTime(process.burstTime); // Reset remaining time to original burst time
                // Set priority based on initial priority of the process
                process.setPriority(priorities[process.getPid() - 1]);
                readyQueue.offer(process);
                process.setReadyQueueTime(time);
                waitingQueue.remove(i);
                i--;
            }
        }
    }

    public void decreasePriority(int time, int timeAging) {
        // Processes that need to be removed from the ready queue
        List<Process> processesToRemove = new ArrayList<>();

        for (Iterator<Process> iterator = readyQueue.iterator(); iterator.hasNext();) {
            Process process = iterator.next();
            // Check if the time elapsed since the process entered the ready queue is a
            // multiple of the time aging
            if ((time - process.getReadyQueueTime()) % timeAging == 0) {
                process.decrementPriority();
                iterator.remove();
                processesToRemove.add(process);
            }
        }
        // Add low priority processes to the ready queue
        readyQueue.addAll(processesToRemove);
    }
}
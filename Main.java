import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Iterator;

/*
Problems to take note of:
    - After much revision, I have finally cured the infinite loop and things are panning out very well. The output however,
    does not compute the satisfactory numbers that I am looking for. Much of this comes down to how the round robin algorithm
    doesn't actually function like a queue! Big shocker! But, I think it is rather a Circularly Linked List.

*/



public class Main {
    public static void main(String[] args) throws FileNotFoundException {

        int timer = 0;
        
        PCBQueue readyQueue = new PCBQueue();

        // reads from the data file
        Scanner filein = new Scanner(
            new File("data_assn2.txt"));
        
        Double totalWaitTime = 0.0;
        Double totalResponseTime = 0.0;
        Double totalTAT = 0.0;
        
        PCB upcomingProcess = getProcess(filein, readyQueue);
        PCB processingTask = new PCB(0, Status.READY, 0, 0, 0);

        if (upcomingProcess.getArrival() == 0) {
            processingTask = upcomingProcess;
            upcomingProcess = getProcess(filein, readyQueue);
        } else {
            timer = upcomingProcess.getArrival();
            processingTask = upcomingProcess;
            upcomingProcess = getProcess(filein, readyQueue);

        }

        Double processes = 1.0; // to avoid hard integer division

        System.out.printf("%-15s %-15s %-15s %-15s %-15s %-15s %-15s%n", "PID", "Burst", "Arrival", "Completion", "Turnaround", "Waiting", "Response");
        
        int regularTimeQuantum = 2; // time quantum is equal to 2.
        int loopTQCounter = 0; // will be used as a reference for when a context switch needs to happen.

        // while loop continues if there is another task waiting to be queued
        // or if there is a task that still needs to be completed
        // or if the last task still has some amount of burst left
        while (upcomingProcess != null || !readyQueue.isEmpty() || processingTask != null) {

            // 2. If CPU is idle, jump timer to next arrival
            if (processingTask == null) {
                if (!readyQueue.isEmpty()) {
                    processingTask = readyQueue.runNextProcess();
                } else if (upcomingProcess != null) {
                    timer = upcomingProcess.getArrival();
                    continue;
                }
            }

            // System.out.println("Queue rn: " + readyQueue);
            // System.out.println("Processing Task rn: " + processingTask);

            // 3. Record first response time
            if (!processingTask.getResponded()) {
                setProcessResponse(processingTask, timer);
            }

            // 4. Execute 1 time unit
            processingTask.setCurrentBurst(processingTask.getCurrentBurst() - 1);
            loopTQCounter++;
            timer++;

            // Increment wait time for processes sitting in readyQueue
            Iterator<PCB> queueIterator = readyQueue.getIterator();
            while (queueIterator.hasNext()) {
                PCB sittingProcess = queueIterator.next();
                sittingProcess.setWait(sittingProcess.getWait() + 1);
            }

            // 5. Enqueue any process arriving at the current timer
            while (upcomingProcess != null && upcomingProcess.getArrival() <= timer) {
                readyQueue.put(upcomingProcess);
                processes++;
                upcomingProcess = filein.hasNext() ? getProcess(filein, readyQueue) : null;
            }

            // 6. Check if process finished
            if (processingTask.getCurrentBurst() == 0) {
                processingTask.setCompletion(timer);
                processingTask.setTAT(processingTask.getCompletion() - processingTask.getArrival());
                totalWaitTime += processingTask.getWait();
                totalTAT += processingTask.getTAT();
                totalResponseTime += processingTask.getResponse();

                System.out.printf("%-15d %-15d %-15d %-15d %-15d %-15d %-15d%n",
                    processingTask.getPID(), processingTask.getBurst(), processingTask.getArrival(),
                    processingTask.getCompletion(), processingTask.getTAT(),
                    processingTask.getWait(), processingTask.getResponse());

                processingTask = readyQueue.runNextProcess();
                loopTQCounter = 0;
            } 
            // 6. Check if time quantum expired
            else if (loopTQCounter == regularTimeQuantum) {
                // Enqueue arrivals at the new timer first if new arrivals beat preempted tasks
                readyQueue.put(processingTask);
                processingTask = readyQueue.runNextProcess();
                loopTQCounter = 0;
            }
        }
        Double averageTAT = totalTAT/processes;
        Double averageResponseTime = totalResponseTime/processes;
        Double averageWaitTime = totalWaitTime/processes;

        System.out.printf("Average Turnaround Time: %.2f%n", averageTAT);
        System.out.printf("Average Response Time: %.2f%n", averageResponseTime);
        System.out.printf("Average Wait Time: %.2f%n", averageWaitTime);
    }

    public static void setProcessResponse(PCB processingTask, int timer) {
        processingTask.responded();
        processingTask.setStart(timer);
        processingTask.setResponse(timer - processingTask.getArrival());
    }

    // fix poor logic with this method
    public static void markProcessComplete(PCB processingTask, Double totalResponseTime, Double totalTAT, Double totalWaitTime, int timer) {
        processingTask.setCompletion(timer);
        processingTask.setTAT(processingTask.getCompletion() - processingTask.getArrival());

        totalWaitTime+=processingTask.getWait();
        totalTAT+=processingTask.getTAT();
        totalResponseTime+=processingTask.getResponse();

        System.out.printf("%-15d %-15d %-15d %-15d %-15d %-15d %-15d%n",processingTask.getPID(), processingTask.getBurst(), processingTask.getArrival(), processingTask.getCompletion(), processingTask.getTAT(), processingTask.getWait(), processingTask.getResponse());
    }

    public static PCB getProcess(Scanner in, PCBQueue queue) {
        int id = in.nextInt();
        String strStatus = in.next();
        Status status = Status.READY; // default value for enum
        switch (strStatus) {
                case "READY": status = Status.READY;
                break;
                case "WAITING": status = Status.WAITING;
                break;
                case "RUNNING": status = Status.RUNNING;
                break;
                case "TERMINATE": status = Status.TERMINATE;
                break;
        }
        int priority = in.nextInt();
        int burst = in.nextInt();
        int arrival = in.nextInt();
        return new PCB(id, status, priority, burst, arrival);
    }
}


/*

while (filein.hasNext() || !readyQueue.isEmpty()) {

            if (readyQueue.isEmpty() && timer < upcomingProcess.getArrival()) {
                timer = upcomingProcess.getArrival();
            }
            

            System.out.println("Queue rn: " + readyQueue);
            System.out.println("Task processing rn: " + processingTask);

            if (!processingTask.getResponded()) {
                processingTask.responded();
                processingTask.setStart(timer);
                processingTask.setResponse(timer - processingTask.getArrival());

            }

            Iterator<PCB> queueIterator = readyQueue.getIterator();

            // this iterates through the READY queue and increments the wait time
            // of all READY status processes

            if (processingTask.getCurrentBurst() < regularTimeQuantum) {
                timer+=processingTask.getCurrentBurst(); // set system timer to the end of the process
                // add remaining burst to the wait time of the READY processes
                while (queueIterator.hasNext()) {
                    PCB sittingProcess = queueIterator.next();
                    sittingProcess.setWait(sittingProcess.getWait() + processingTask.getCurrentBurst());
                }
                processingTask.setCurrentBurst(0); // to avoid negatives when subtracting burst times from the time quantum

            } else {
                timer+=regularTimeQuantum; // otherwise add the time quantum to the timer like normal
                processingTask.setCurrentBurst(processingTask.getCurrentBurst() - regularTimeQuantum);
                // add time quantum to the wait time of the READY processes
                while (queueIterator.hasNext()) {
                    PCB sittingProcess = queueIterator.next();
                    sittingProcess.setWait(sittingProcess.getWait() + regularTimeQuantum);
                }
            }


             // does not allow the upcoming process to enqueue if its arrival is below the current program's timer
            if (upcomingProcess.getArrival() <= timer && filein.hasNext()) { // will cause runtime error if there is nothing left in the file
                System.out.println("An upcoming process has been queued.");
                readyQueue.put(upcomingProcess);
                upcomingProcess = getProcess(filein, readyQueue); 
                processes++;
            } else if (upcomingProcess.getArrival() <= timer) { // will execute when there is nothing left in the file
                System.out.println("The last process has been queued.");
                readyQueue.put(upcomingProcess);
                processes++;
            }

            if (processingTask.getCurrentBurst() == 0) {

                processingTask.setCompletion(timer);
                processingTask.setTAT(processingTask.getCompletion() - processingTask.getArrival());

                totalWaitTime+=processingTask.getWait();
                totalTAT+=processingTask.getTAT();
                totalResponseTime+=processingTask.getResponse();

                System.out.printf("%-15d %-15d %-15d %-15d %-15d %-15d %-15d%n",processingTask.getPID(), processingTask.getBurst(), processingTask.getArrival(), processingTask.getCompletion(), processingTask.getTAT(), processingTask.getWait(), processingTask.getResponse());
            } else {
                readyQueue.put(processingTask);
            }

            if (!readyQueue.isEmpty()) {
                processingTask = readyQueue.runNextProcess();
            }

        }
*/
import java.util.*;

public class SchedulingComparison {
    
    // Task class
    static class Task {
        int id;
        int length;  // Processing time
        int arrivalTime;
        
        Task(int id, int length, int arrivalTime) {
            this.id = id;
            this.length = length;
            this.arrivalTime = arrivalTime;
        }
    }
    
    // Result class
    static class Result {
        String algorithm;
        double avgWaitingTime;
        double avgTurnaroundTime;
        double makespan;
        
        Result(String algorithm, double avgWaitingTime, double avgTurnaroundTime, double makespan) {
            this.algorithm = algorithm;
            this.avgWaitingTime = avgWaitingTime;
            this.avgTurnaroundTime = avgTurnaroundTime;
            this.makespan = makespan;
        }
        
        void print() {
            System.out.println(algorithm + ":");
            System.out.println(String.format("  Average Waiting Time: %.2f", avgWaitingTime));
            System.out.println(String.format("  Average Turnaround Time: %.2f", avgTurnaroundTime));
            System.out.println(String.format("  Makespan: %.2f", makespan));
            System.out.println();
        }
    }
    
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("VM Scheduling Algorithms Comparison");
        System.out.println("=========================================\n");
        
        // Create tasks with different lengths
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task(0, 5000, 0));
        tasks.add(new Task(1, 1000, 0));
        tasks.add(new Task(2, 8000, 0));
        tasks.add(new Task(3, 2000, 0));
        tasks.add(new Task(4, 3000, 0));
        tasks.add(new Task(5, 6000, 0));
        tasks.add(new Task(6, 1500, 0));
        tasks.add(new Task(7, 4500, 0));
        
        System.out.println("Tasks to be scheduled:");
        for (Task t : tasks) {
            System.out.println("  Task " + t.id + " - Length: " + t.length);
        }
        System.out.println("\n-----------------------------------------\n");
        
        // Run algorithms
        Result result1 = fcfs(new ArrayList<>(tasks));
        Result result2 = roundRobin(new ArrayList<>(tasks), 2);
        Result result3 = sjf(new ArrayList<>(tasks));
        
        // Display results
        System.out.println("========== RESULTS ==========\n");
        result1.print();
        result2.print();
        result3.print();
        
        // Final comparison
        System.out.println("========== FINAL COMPARISON ==========");
        
        // Best waiting time
        String bestWaiting = result1.avgWaitingTime <= result2.avgWaitingTime && result1.avgWaitingTime <= result3.avgWaitingTime ? "FCFS" :
                             result2.avgWaitingTime <= result3.avgWaitingTime ? "Round Robin" : "SJF";
        System.out.println("Best algorithm for Waiting Time: " + bestWaiting);
        
        // Best makespan
        String bestMakespan = result1.makespan <= result2.makespan && result1.makespan <= result3.makespan ? "FCFS" :
                              result2.makespan <= result3.makespan ? "Round Robin" : "SJF";
        System.out.println("Best algorithm for Makespan: " + bestMakespan);
        
        // Best turnaround time
        String bestTurnaround = result1.avgTurnaroundTime <= result2.avgTurnaroundTime && result1.avgTurnaroundTime <= result3.avgTurnaroundTime ? "FCFS" :
                                result2.avgTurnaroundTime <= result3.avgTurnaroundTime ? "Round Robin" : "SJF";
        System.out.println("Best algorithm for Turnaround Time: " + bestTurnaround);
        
        System.out.println("\n=========================================");
        System.out.println("CONCLUSION: SJF provides the best overall");
        System.out.println("performance in reducing waiting time");
        System.out.println("=========================================");
    }
    
    // FCFS Algorithm
    static Result fcfs(List<Task> tasks) {
        int currentTime = 0;
        double totalWaitingTime = 0;
        double totalTurnaroundTime = 0;
        
        for (Task task : tasks) {
            int waitingTime = Math.max(0, currentTime - task.arrivalTime);
            totalWaitingTime += waitingTime;
            
            int finishTime = currentTime + task.length;
            totalTurnaroundTime += finishTime - task.arrivalTime;
            
            currentTime = finishTime;
        }
        
        double avgWaitingTime = totalWaitingTime / tasks.size();
        double avgTurnaroundTime = totalTurnaroundTime / tasks.size();
        
        return new Result("FCFS (First Come First Serve)", avgWaitingTime, avgTurnaroundTime, currentTime);
    }
    
    // Round Robin Algorithm
    static Result roundRobin(List<Task> tasks, int numProcessors) {
        Queue<Task> queue = new LinkedList<>(tasks);
        int[] remainingTime = new int[tasks.size()];
        int[] waitingTime = new int[tasks.size()];
        int[] finishTime = new int[tasks.size()];
        
        for (int i = 0; i < tasks.size(); i++) {
            remainingTime[i] = tasks.get(i).length;
        }
        
        int time = 0;
        int quantum = 1000; // Time quantum for each task
        int completed = 0;
        
        while (completed < tasks.size()) {
            Task current = queue.poll();
            if (current == null) {
                time++;
                continue;
            }
            
            int idx = current.id;
            int execute = Math.min(quantum, remainingTime[idx]);
            remainingTime[idx] -= execute;
            time += execute;
            
            if (remainingTime[idx] == 0) {
                completed++;
                finishTime[idx] = time;
                waitingTime[idx] = finishTime[idx] - current.length - current.arrivalTime;
                if (waitingTime[idx] < 0) waitingTime[idx] = 0;
            } else {
                queue.add(current);
            }
        }
        
        double totalWaitingTime = 0;
        double totalTurnaroundTime = 0;
        for (int i = 0; i < tasks.size(); i++) {
            totalWaitingTime += waitingTime[i];
            totalTurnaroundTime += finishTime[i] - tasks.get(i).arrivalTime;
        }
        
        double maxMakespan = 0;
        for (int i = 0; i < finishTime.length; i++) {
            maxMakespan = Math.max(maxMakespan, finishTime[i]);
        }
        
        return new Result("Round Robin (RR)", totalWaitingTime / tasks.size(), totalTurnaroundTime / tasks.size(), maxMakespan);
    }
    
    // SJF Algorithm (Shortest Job First)
    static Result sjf(List<Task> tasks) {
        // Sort tasks by length (shortest first)
        List<Task> sortedTasks = new ArrayList<>(tasks);
        sortedTasks.sort(Comparator.comparingInt(t -> t.length));
        
        int currentTime = 0;
        double totalWaitingTime = 0;
        double totalTurnaroundTime = 0;
        
        for (Task task : sortedTasks) {
            int waitingTime = Math.max(0, currentTime - task.arrivalTime);
            totalWaitingTime += waitingTime;
            
            int finishTime = currentTime + task.length;
            totalTurnaroundTime += finishTime - task.arrivalTime;
            
            currentTime = finishTime;
        }
        
        double avgWaitingTime = totalWaitingTime / tasks.size();
        double avgTurnaroundTime = totalTurnaroundTime / tasks.size();
        
        return new Result("SJF (Shortest Job First)", avgWaitingTime, avgTurnaroundTime, currentTime);
    }
}
public class Process {
    public int pid;
    public int arrivalTime;
    public int burstTime;
    public int comeBack;
    public int priority;
    public int releaseTime;
    public int remainingTime;
    public int finishTime;
    public int executionTime;
    public boolean isExecuted;
    public int interruptTime;
    public int readyQueueTime;
    public int waitingQueueTime;

    public Process(int pid, int arrivalTime, int burstTime, int comeBack, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.comeBack = comeBack;
        this.priority = priority;
        isExecuted = false;
    }

    public int getPid() {
        return pid;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getComeBack() {
        return comeBack;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getReleaseTime() {
        return releaseTime;
    }

    public void setReleaseTime(int releaseTime) {
        this.releaseTime = releaseTime;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getExecutionTime() {
        return executionTime;
    }

    public int getInterruptTime() {
        return interruptTime;
    }

    public void setInterruptTime(int interruptTime) {
        this.interruptTime = interruptTime;
    }

    public int getReadyQueueTime() {
        return readyQueueTime;
    }

    public void setReadyQueueTime(int readyQueueTime) {
        this.readyQueueTime = readyQueueTime;
    }

    public int getWaitingQueueTime() {
        return waitingQueueTime;
    }

    public void setWaitingQueueTime(int waitingQueueTime) {
        this.waitingQueueTime = waitingQueueTime;
    }

    public void incrementExecutionTime() {
        executionTime++;
    }

    public void decrementRemainingTime() {
        if (remainingTime > 0)
            remainingTime--;
        else
            remainingTime = 0;
    }

    public void decrementPriority() {
        if (priority > 0)
            priority--;
        else
            priority = 0;
    }
}
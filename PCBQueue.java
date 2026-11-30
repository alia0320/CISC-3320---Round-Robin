import java.util.Iterator;
import java.util.ArrayDeque;
import java.util.Deque;

/*
Slight modifications from SRTF:
    - switched back to Queue
    - removed comparator
    - Iterator for the queue is needed as we will need to modify the READY processes over time.
*/

public class PCBQueue {

    Deque<PCB> readyQueue;

    public PCBQueue() {
        this.readyQueue = new ArrayDeque<>();
    }

    public void put(PCB pcbObject) {
        readyQueue.offerLast(pcbObject);
    }

    // removes PCB object from queue
    public PCB runNextProcess() {
        return readyQueue.pollFirst();
    }
    
    public boolean isEmpty() {
        return readyQueue.isEmpty();
    }

    public Iterator<PCB> getIterator() {
        return readyQueue.iterator();
    }

    public PCB peek() {
        return readyQueue.peek();
    }

    @Override
    public String toString() {
        return readyQueue.toString();
    }


}

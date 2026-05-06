public class WaitingList {
    public String[] queue;
    public int front;
    public int rear;
    public int size;
    public int capacity;
    // Constructor
    public WaitingList(int capacity) {
        this.capacity = capacity;
        queue = new String[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    // Add member to waiting list (Enqueue)
    public boolean addToWaitingList(String member) {
        if (size == capacity) {
            System.out.println("Waiting list is full.");
            return false;
        }
        rear = (rear + 1) % capacity;
        queue[rear] = member;
        size++;
        System.out.println(member + " added to waiting list.");
        return true;
    }

    // Remove member from waiting list (Dequeue)
    public String removeFromWaitingList() {
        if (size == 0) {
            System.out.println("Waiting list is empty.");
            return null;
        }
        String removedMember = queue[front];
        front = (front + 1) % capacity;
        size--;
        System.out.println(removedMember + " removed from waiting list.");
        return removedMember;
    }

    // Display waiting list
    public void displayWaitingList() {
        if (size == 0) {
            System.out.println("Waiting list is empty.");
            return;
        }

        System.out.print("Waiting List: ");
        for (int i = 0; i < size; i++) {
            System.out.print(queue[(front + i) % capacity] + " ");
        }
        System.out.println();
    }
}

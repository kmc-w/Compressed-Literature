/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */
import java.util.*;

public class MyPriorityQueue<T extends Comparable<T>> {

    private ArrayList<T> heap;

    // Constructor
    public MyPriorityQueue(){
    heap = new ArrayList<>();

    }

    // Constructor with initial capacity
    public MyPriorityQueue(int initialCapacity) {
        heap = new ArrayList<>(initialCapacity);
    }

    // Add element to the priority queue
    public boolean add(T element) {
        if (element == null) {
            throw new NullPointerException("Cannot add null element!");
        }

        heap.add(element);
        bubbleUp(heap.size() - 1);
        return true;
    }

    // Same as add
    public boolean offer(T element) {
        return add(element);
    }

    // Remove and return the minimum element
    public T poll() {
        if (isEmpty()){
            return null;
        }

        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);

        if (!isEmpty()) {
            heap.set(0, last);
            bubbleDown(0);
        }

        return min;
    }

    // Return minimum element without removing
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return heap.get(0);
    }

    // Get the size of the priority queue
    public int size() {
        return heap.size();
    }

    // Check if the priority queue is empty
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    // Clear all elements
    public void clear() {
        heap.clear();
    }

    // A Private helper bubble up to maintain heap property
    private void bubbleUp(int index) {  // ✓ ADDED
        T element = heap.get(index);

        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            T parent = heap.get(parentIndex);

            if (element.compareTo(parent) >= 0) {
                break;
            }

            heap.set(index, parent);
            index = parentIndex;
        }

        heap.set(index, element);
    }

    // A Private helper bubble down to maintain heap property
    private void bubbleDown(int index){
        T element = heap.get(index);
        int size = heap.size();
        int half = size / 2;

        while (index < half) {
            int leftChild = 2 * index + 1;
            int rightChild = leftChild +1;
            int smallerChild = leftChild;

            // Find the smaller of the two children
            if (rightChild < size &&
                heap.get(rightChild).compareTo(heap.get(leftChild)) < 0 ){
                smallerChild = rightChild;
            }

            // If element is smaller than its smallest child.
            if (element.compareTo(heap.get(smallerChild)) <= 0){
                break;
            }

            heap.set(index, heap.get(smallerChild));
            index = smallerChild;
        }

        heap.set(index, element);
    }
}
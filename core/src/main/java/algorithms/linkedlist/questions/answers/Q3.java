package algorithms.linkedlist.questions.answers;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Q3: Generic and iterable.
 *
 * Implementing Iterable<E> means providing iterator(). For-each loops (and much of the JDK) then work
 * with your class. The iterator just keeps a `current` node and moves it along.
 *
 * Remember:
 * - The node class is a private static nested class: callers never see nodes.
 * - Use Objects.equals(a, b) to compare elements that might be null.
 * - The real java.util.LinkedList is doubly linked, implements both List and Deque, and its iterators
 *   are fail-fast: they throw ConcurrentModificationException if the list changes during iteration.
 *   They do that with a modCount, which you could add here too.
 */
public final class Q3 {

    static final class MyLinkedList<E> implements Iterable<E> {
        private static final class Node<E> {
            final E value;
            Node<E> next;

            Node(E value) {
                this.value = value;
            }
        }

        private Node<E> head;
        private Node<E> tail;
        private int size;

        void add(E value) {
            Node<E> node = new Node<>(value);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
            size++;
        }

        boolean remove(E value) {
            Node<E> previous = null;
            for (Node<E> current = head; current != null; previous = current, current = current.next) {
                if (Objects.equals(current.value, value)) {
                    if (previous == null) {
                        head = current.next;
                    } else {
                        previous.next = current.next;
                    }
                    if (current == tail) {
                        tail = previous;
                    }
                    size--;
                    return true;
                }
            }
            return false;
        }

        int size() {
            return size;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<>() {
                private Node<E> current = head;

                @Override
                public boolean hasNext() {
                    return current != null;
                }

                @Override
                public E next() {
                    if (current == null) {
                        throw new NoSuchElementException();
                    }
                    E value = current.value;
                    current = current.next;
                    return value;
                }
            };
        }
    }

    public static void main(String[] args) {
        MyLinkedList<String> names = new MyLinkedList<>();
        names.add("Alice");
        names.add(null);
        names.add("Bob");
        names.remove(null);
        for (String name : names) {                 // for-each works because it's Iterable
            System.out.println(name);               // Alice, Bob
        }
        System.out.println("size " + names.size()); // 2
    }
}

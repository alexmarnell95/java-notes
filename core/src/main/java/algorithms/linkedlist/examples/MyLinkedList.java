package algorithms.linkedlist.examples;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * A generic singly linked list with head and tail pointers.
 * addFirst/addLast/removeFirst O(1); get/remove(value) O(n).
 */
public final class MyLinkedList<E> implements Iterable<E> {

    private static final class Node<E> {
        final E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;

    public void addFirst(E value) {
        head = new Node<>(value, head);
        if (tail == null) {
            tail = head;
        }
        size++;
    }

    public void addLast(E value) {
        Node<E> node = new Node<>(value, null);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    public E removeFirst() {
        if (head == null) {
            throw new NoSuchElementException();
        }
        E value = head.value;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return value;
    }

    public boolean remove(E value) {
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

    public E get(int index) {
        Objects.checkIndex(index, size);
        Node<E> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.value;
    }

    public int size() {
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

    public static void main(String[] args) {
        MyLinkedList<String> list = new MyLinkedList<>();
        list.addLast("b");
        list.addLast("c");
        list.addFirst("a");
        list.remove("b");
        for (String s : list) {
            System.out.println(s);                                  // a, c
        }
        System.out.println(list.get(1) + " size " + list.size());   // c size 2
    }
}

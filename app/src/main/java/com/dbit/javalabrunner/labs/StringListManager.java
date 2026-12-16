package com.dbit.javalabrunner.labs;

import java.util.ArrayList;
import java.util.List;

/**
 * ArrayList String Operations (Lab #9).
 * Supports Append, Insert at index, Search, and Prefix filter.
 */
public class StringListManager {
    private final ArrayList<String> items = new ArrayList<>();

    public StringListManager() {
        items.add("Java");
        items.add("Inheritance");
        items.add("Interface");
        items.add("Polymorphism");
        items.add("Packages");
    }

    public void append(String value) {
        items.add(value);
    }

    public void insertAt(int index, String value) {
        if (index < 0 || index > items.size()) {
            throw new IndexOutOfBoundsException("Index must be between 0 and " + items.size());
        }
        items.add(index, value);
    }

    public int search(String value) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).equalsIgnoreCase(value)) {
                return i;
            }
        }
        return -1;
    }

    public List<String> listStartingWith(char letter) {
        List<String> result = new ArrayList<>();
        char lower = Character.toLowerCase(letter);
        for (String s : items) {
            if (!s.isEmpty() && Character.toLowerCase(s.charAt(0)) == lower) {
                result.add(s);
            }
        }
        return result;
    }

    public List<String> getAll() {
        return new ArrayList<>(items);
    }
}

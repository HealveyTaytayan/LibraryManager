package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;

import java.util.ArrayList;

public class Library {
    private ArrayList<LibraryItem> items;
    private int nextId;

    public Library() {
        items = new ArrayList<>();
        nextId = 1;
    }

    public int getNextId() {
        return nextId;
    }

    public void add(LibraryItem item) {
        if (item != null) {
            items.add(item);
            nextId++;
        }
    }

    public boolean remove(int id) {
        int index = -1;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                index = i;
                break;
            }
        }

        if (index != -1) {
            items.remove(index);
            return true;
        }
        return false;
    }

    public boolean update(LibraryItem updatedItem) {
        if (updatedItem == null) {
            return false;
        }

        int index = -1;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == updatedItem.getId()) {
                index = i;
                break;
            }
        }

        if (index != -1) {
            items.set(index, updatedItem);
            return true;
        }
        return false;
    }

    public LibraryItem findById(int id) {
        LibraryItem found = null;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                found = items.get(i);
                break;
            }
        }
        return found;
    }

    public ArrayList<LibraryItem> getAll() {
        return items;
    }

    public ArrayList<LibraryItem> search(String keyword) {
        ArrayList<LibraryItem> results = new ArrayList<>();

        if (keyword == null || keyword.trim().equals("")) {
            for (int i = 0; i < items.size(); i++) {
                results.add(items.get(i));
            }
            return results;
        }

        String key = keyword.toLowerCase().trim();
        for (int i = 0; i < items.size(); i++) {
            LibraryItem current = items.get(i);
            String title = current.getTitle().toLowerCase();

            if (title.contains(key)) {
                results.add(current);
            } else if (current instanceof Book) {
                Book b = (Book) current;
                String author = b.getAuthor().toLowerCase();
                if (author.contains(key)) {
                    results.add(current);
                }
            }
        }

        return results;
    }
}
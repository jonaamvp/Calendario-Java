package com.calendarapp.storage;

import com.calendarapp.model.Event;
import com.calendarapp.model.User;

import java.io.*;
import java.util.*;

/**
 * Simple file-based storage using Java serialization.
 * Stores users in users.dat and events in events.dat (map username -> list of events).
 * This is intentionally simple to avoid external dependencies.
 */
public class Storage {

    private static final File USERS_FILE = new File("data/users.dat");
    private static final File EVENTS_FILE = new File("data/events.dat");

    @SuppressWarnings("unchecked")
    public synchronized static Map<String, User> loadUsers() {
        if (!USERS_FILE.exists()) return new HashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            return (Map<String, User>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public synchronized static void saveUsers(Map<String, User> users) {
        USERS_FILE.getParentFile().mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized static Map<String, List<Event>> loadEvents() {
        if (!EVENTS_FILE.exists()) return new HashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(EVENTS_FILE))) {
            return (Map<String, List<Event>>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public synchronized static void saveEvents(Map<String, List<Event>> events) {
        EVENTS_FILE.getParentFile().mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(EVENTS_FILE))) {
            oos.writeObject(events);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

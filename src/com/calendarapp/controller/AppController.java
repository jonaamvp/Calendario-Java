package com.calendarapp.controller;

import com.calendarapp.model.User;
import com.calendarapp.model.Event;
import com.calendarapp.security.SecurityUtil;
import com.calendarapp.storage.Storage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Controller providing operations used by UI.
 */
public class AppController {
    private Map<String, User> users;
    private Map<String, List<Event>> events;
    private User currentUser;

    public AppController() {
        users = Storage.loadUsers();
        events = Storage.loadEvents();
    }

    public boolean register(String username, char[] password) {
        if (users.containsKey(username)) return false;
        byte[] salt = SecurityUtil.generateSalt();
        byte[] hash = SecurityUtil.pbkdf2(password, salt);
        User u = new User(username, hash, salt);
        users.put(username, u);
        Storage.saveUsers(users);
        // initialize empty event list
        events.put(username, new ArrayList<>());
        Storage.saveEvents(events);
        return true;
    }

    public boolean login(String username, char[] password) {
        User u = users.get(username);
        if (u == null) return false;
        if (SecurityUtil.isExpectedPassword(password, u.getSalt(), u.getPasswordHash())) {
            currentUser = u;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public List<Event> getEventsForUserOn(LocalDate date) {
        List<Event> list = events.getOrDefault(getCurrentUsername(), new ArrayList<>());
        List<Event> out = new ArrayList<>();
        for (Event e : list) if (e.getDate().equals(date)) out.add(e);
        out.sort(Comparator.comparing(Event::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return out;
    }

    public List<Event> getAllEventsForUser() {
        return events.getOrDefault(getCurrentUsername(), new ArrayList<>());
    }

    public void addEvent(String title, String desc, LocalDate date, LocalTime time) {
        String id = UUID.randomUUID().toString();
        Event e = new Event(id, title, desc, date, time);
        events.computeIfAbsent(getCurrentUsername(), k->new ArrayList<>()).add(e);
        Storage.saveEvents(events);
    }

    public void updateEvent(Event event) {
        List<Event> list = events.getOrDefault(getCurrentUsername(), new ArrayList<>());
        for (int i=0;i<list.size();i++) {
            if (list.get(i).getId().equals(event.getId())) {
                list.set(i, event);
                Storage.saveEvents(events);
                return;
            }
        }
    }

    public void deleteEvent(String eventId) {
        List<Event> list = events.getOrDefault(getCurrentUsername(), new ArrayList<>());
        list.removeIf(e -> e.getId().equals(eventId));
        Storage.saveEvents(events);
    }
}

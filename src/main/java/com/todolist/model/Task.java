package com.todolist.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents a single To-Do task, modeled after the reference Android app
 * (naemazam/Advance-To-Do-App) using Java time types for accuracy.
 */
public class Task {

    public static final DateTimeFormatter DATE_STORAGE_FORMAT = DateTimeFormatter.ofPattern("dd-M-yyyy");
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DISPLAY_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("d-M-yyyy, HH:mm");

    private int id;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private String event;
    private boolean complete;
    private boolean reminder10MinSent;
    private boolean alarmSent;

    public Task() {
        this.title = "";
        this.description = "";
        this.event = "";
        this.date = LocalDate.now();
        this.time = LocalTime.now().plusHours(1).withSecond(0).withNano(0);
    }

    public Task(int id, String title, String description, LocalDate date, LocalTime time, String event, boolean complete) {
        this.id = id;
        this.title = title == null ? "" : title.trim();
        this.description = description == null ? "" : description.trim();
        this.date = date == null ? LocalDate.now() : date;
        this.time = time == null ? LocalTime.of(9, 0) : time.withSecond(0).withNano(0);
        this.event = event == null ? "" : event.trim();
        this.complete = complete;
    }

    public Task copy() {
        Task copy = new Task(id, title, description, date, time, event, complete);
        copy.setReminder10MinSent(reminder10MinSent);
        copy.setAlarmSent(alarmSent);
        return copy;
    }

    public LocalDateTime getDateTime() {
        return LocalDateTime.of(date, time);
    }

    public boolean isOverdue() {
        return !complete && getDateTime().isBefore(LocalDateTime.now());
    }

    public String getStatusLabel() {
        if (complete) {
            return "COMPLETED";
        }
        return isOverdue() ? "OVERDUE" : "UPCOMING";
    }

    public String getFormattedDate() {
        return date.format(DATE_STORAGE_FORMAT);
    }

    public String getFormattedTime() {
        return time.format(TIME_FORMAT);
    }

    public String getFormattedDateTime() {
        return getDateTime().format(DISPLAY_DATE_TIME_FORMAT);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time == null ? null : time.withSecond(0).withNano(0);
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event == null ? "" : event.trim();
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public boolean isReminder10MinSent() {
        return reminder10MinSent;
    }

    public void setReminder10MinSent(boolean reminder10MinSent) {
        this.reminder10MinSent = reminder10MinSent;
    }

    public boolean isAlarmSent() {
        return alarmSent;
    }

    public void setAlarmSent(boolean alarmSent) {
        this.alarmSent = alarmSent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', date=" + date + ", time=" + time + ", complete=" + complete + "}";
    }
}

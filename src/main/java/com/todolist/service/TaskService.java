package com.todolist.service;

import com.todolist.model.Task;
import com.todolist.storage.TaskRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Coordinates validation, querying, sorting, filtering, and lifecycle mutations for tasks.
 */
public class TaskService {

    public enum Filter {
        ALL,
        UPCOMING,
        COMPLETED
    }

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks() {
        return repository.findAll().stream()
                .sorted(taskComparator())
                .toList();
    }

    public List<Task> getFilteredTasks(Filter filter, String searchQuery) {
        String query = searchQuery == null ? "" : searchQuery.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(task -> matchesFilter(task, filter))
                .filter(task -> matchesQuery(task, query))
                .sorted(taskComparator())
                .toList();
    }

    public Optional<Task> getTaskById(int id) {
        return repository.findById(id);
    }

    public Task addTask(String title, String description, LocalDate date, LocalTime time, String event) {
        validate(title, description, date, time);
        Task task = new Task(0, title, description, date, time, event, false);
        return repository.save(task);
    }

    public Task updateTask(int id, String title, String description, LocalDate date, LocalTime time, String event) {
        validate(title, description, date, time);
        Task existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        boolean scheduleChanged = !existing.getDate().equals(date) || !existing.getTime().equals(time.withSecond(0).withNano(0));
        existing.setTitle(title);
        existing.setDescription(description);
        existing.setDate(date);
        existing.setTime(time);
        existing.setEvent(event);
        if (scheduleChanged) {
            existing.setAlarmSent(false);
            existing.setReminder10MinSent(false);
        }
        return repository.save(existing);
    }

    public Task markComplete(int id, boolean complete) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        existing.setComplete(complete);
        if (complete) {
            existing.setAlarmSent(true);
            existing.setReminder10MinSent(true);
        }
        return repository.save(existing);
    }

    public Task snoozeTask(int id, int minutes) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        LocalDateTime next = LocalDateTime.now().plusMinutes(Math.max(1, minutes)).withSecond(0).withNano(0);
        existing.setDate(next.toLocalDate());
        existing.setTime(next.toLocalTime());
        existing.setComplete(false);
        existing.setAlarmSent(false);
        existing.setReminder10MinSent(true); // avoid immediately re-firing 10-min reminder
        return repository.save(existing);
    }

    public Task markReminderSent(int id, boolean isExactAlarm) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        if (isExactAlarm) {
            existing.setAlarmSent(true);
            existing.setReminder10MinSent(true);
        } else {
            existing.setReminder10MinSent(true);
        }
        return repository.save(existing);
    }

    public boolean deleteTask(int id) {
        return repository.deleteById(id);
    }

    public int countUpcoming() {
        return (int) repository.findAll().stream().filter(t -> !t.isComplete()).count();
    }

    public int countCompleted() {
        return (int) repository.findAll().stream().filter(Task::isComplete).count();
    }

    public Map<LocalDate, List<Task>> getTasksGroupedByDate() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Task::getTime).thenComparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.groupingBy(Task::getDate));
    }

    public List<Task> getTasksForDate(LocalDate date) {
        return repository.findAll().stream()
                .filter(t -> t.getDate().equals(date))
                .sorted(Comparator.comparing(Task::isComplete)
                        .thenComparing(Task::getTime)
                        .thenComparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static void validate(String title, String description, LocalDate date, LocalTime time) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a valid task title.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a valid task description.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Please select a task date.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Please select a task time.");
        }
    }

    private static boolean matchesFilter(Task task, Filter filter) {
        if (filter == null || filter == Filter.ALL) {
            return true;
        }
        return switch (filter) {
            case UPCOMING -> !task.isComplete();
            case COMPLETED -> task.isComplete();
            default -> true;
        };
    }

    private static boolean matchesQuery(Task task, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return task.getTitle().toLowerCase(Locale.ROOT).contains(query)
                || task.getDescription().toLowerCase(Locale.ROOT).contains(query)
                || task.getEvent().toLowerCase(Locale.ROOT).contains(query);
    }

    private static Comparator<Task> taskComparator() {
        return Comparator.comparing(Task::isComplete)
                .thenComparing(Task::getDateTime)
                .thenComparingInt(Task::getId);
    }
}

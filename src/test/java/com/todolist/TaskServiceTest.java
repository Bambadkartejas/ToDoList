package com.todolist;

import com.todolist.model.Task;
import com.todolist.service.TaskService;
import com.todolist.storage.JsonTaskRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Zero-dependency test suite verifying persistence, CRUD, filtering, grouping, and validation.
 */
public class TaskServiceTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("todo-test-");
        Path dbFile = tempDir.resolve("tasks.json");

        try {
            testAddAndPersistSpecialChars(dbFile);
            testUpdateResetsAlarmWhenRescheduled(dbFile);
            testCompleteAndFilter(dbFile);
            testSearchAndCalendarGrouping(dbFile);
            testSnoozeAndDelete(dbFile);
            testValidationRejectsBlankFields(dbFile);
            System.out.println("ALL " + passed + " TESTS PASSED.");
        } finally {
            Files.deleteIfExists(dbFile);
            Files.deleteIfExists(tempDir);
        }
    }

    private static void testAddAndPersistSpecialChars(Path dbFile) {
        JsonTaskRepository repo = new JsonTaskRepository(dbFile);
        repo.clearAll();
        TaskService service = new TaskService(repo);

        Task added = service.addTask(
                "Homework \"1\"",
                "Line 1\nHello \\ Java!",
                LocalDate.of(2027, 6, 20),
                LocalTime.of(13, 53),
                "Study"
        );
        assertTrue(added.getId() > 0, "Added task must receive positive ID");

        // Reload from disk to verify JSON round-trip.
        TaskService reloaded = new TaskService(new JsonTaskRepository(dbFile));
        List<Task> all = reloaded.getAllTasks();
        assertEquals(1, all.size(), "Reloaded list size");
        assertEquals("Homework \"1\"", all.get(0).getTitle(), "Escaped title round-trip");
        assertEquals("Line 1\nHello \\ Java!", all.get(0).getDescription(), "Escaped description round-trip");
        assertEquals("Study", all.get(0).getEvent(), "Event round-trip");
        assertEquals(LocalDate.of(2027, 6, 20), all.get(0).getDate(), "Date round-trip");
        assertEquals(LocalTime.of(13, 53), all.get(0).getTime(), "Time round-trip");
        pass("testAddAndPersistSpecialChars");
    }

    private static void testUpdateResetsAlarmWhenRescheduled(Path dbFile) {
        TaskService service = new TaskService(new JsonTaskRepository(dbFile));
        Task task = service.getAllTasks().get(0);
        service.markReminderSent(task.getId(), true);
        assertTrue(service.getTaskById(task.getId()).orElseThrow().isAlarmSent(), "Alarm should be marked sent");

        // Update title only -> alarm flag stays sent
        service.updateTask(task.getId(), "Homework 1 Updated", task.getDescription(),
                task.getDate(), task.getTime(), task.getEvent());
        assertTrue(service.getTaskById(task.getId()).orElseThrow().isAlarmSent(), "Unchanged schedule keeps alarmSent");

        // Reschedule -> alarm flags reset
        service.updateTask(task.getId(), "Homework 1 Updated", task.getDescription(),
                task.getDate().plusDays(1), LocalTime.of(14, 0), "Exam");
        Task rescheduled = service.getTaskById(task.getId()).orElseThrow();
        assertTrue(!rescheduled.isAlarmSent() && !rescheduled.isReminder10MinSent(), "Reschedule resets alarm flags");
        assertEquals("Exam", rescheduled.getEvent(), "Updated event");
        pass("testUpdateResetsAlarmWhenRescheduled");
    }

    private static void testCompleteAndFilter(Path dbFile) {
        TaskService service = new TaskService(new JsonTaskRepository(dbFile));
        Task first = service.getAllTasks().get(0);
        service.addTask("Buy groceries", "Milk and bread", LocalDate.of(2027, 6, 25), LocalTime.of(18, 0), "Personal");

        service.markComplete(first.getId(), true);
        assertEquals(1, service.countCompleted(), "Completed count");
        assertEquals(1, service.countUpcoming(), "Upcoming count");
        assertEquals(1, service.getFilteredTasks(TaskService.Filter.COMPLETED, "").size(), "Completed filter");
        assertEquals(1, service.getFilteredTasks(TaskService.Filter.UPCOMING, "").size(), "Upcoming filter");
        assertEquals(2, service.getFilteredTasks(TaskService.Filter.ALL, "").size(), "All filter");
        assertEquals("COMPLETED", service.getTaskById(first.getId()).orElseThrow().getStatusLabel(), "Status badge");
        pass("testCompleteAndFilter");
    }

    private static void testSearchAndCalendarGrouping(Path dbFile) {
        TaskService service = new TaskService(new JsonTaskRepository(dbFile));
        LocalDate sameDay = LocalDate.of(2027, 6, 25);
        service.addTask("Evening walk", "30 min park loop", sameDay, LocalTime.of(19, 30), "Health");

        assertEquals(1, service.getFilteredTasks(TaskService.Filter.ALL, "grocer").size(), "Search by title");
        assertEquals(1, service.getFilteredTasks(TaskService.Filter.ALL, "health").size(), "Search by event");

        Map<LocalDate, List<Task>> grouped = service.getTasksGroupedByDate();
        assertEquals(2, grouped.get(sameDay).size(), "Grouped tasks on shared date");
        pass("testSearchAndCalendarGrouping");
    }

    private static void testSnoozeAndDelete(Path dbFile) {
        TaskService service = new TaskService(new JsonTaskRepository(dbFile));
        Task target = service.getAllTasks().get(0);
        Task snoozed = service.snoozeTask(target.getId(), 10);
        assertTrue(!snoozed.isComplete(), "Snooze reopens task");
        assertTrue(!snoozed.isAlarmSent(), "Snooze clears alarmSent");

        assertTrue(service.deleteTask(target.getId()), "Delete existing task returns true");
        assertTrue(!service.deleteTask(999999), "Delete missing task returns false");
        pass("testSnoozeAndDelete");
    }

    private static void testValidationRejectsBlankFields(Path dbFile) {
        TaskService service = new TaskService(new JsonTaskRepository(dbFile));
        expectThrows(() -> service.addTask("   ", "desc", LocalDate.now(), LocalTime.now(), ""), "Blank title");
        expectThrows(() -> service.addTask("Title", "", LocalDate.now(), LocalTime.now(), ""), "Blank description");
        expectThrows(() -> service.addTask("Title", "desc", null, LocalTime.now(), ""), "Null date");
        expectThrows(() -> service.addTask("Title", "desc", LocalDate.now(), null, ""), "Null time");
        pass("testValidationRejectsBlankFields");
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) throw new AssertionError("Assertion failed: " + msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(msg + " — expected: <" + expected + ">, actual: <" + actual + ">");
        }
    }

    private static void expectThrows(Runnable r, String msg) {
        try {
            r.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException for: " + msg);
    }

    private static void pass(String name) {
        passed++;
        System.out.println("PASS: " + name);
    }
}

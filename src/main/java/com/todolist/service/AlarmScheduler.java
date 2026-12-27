package com.todolist.service;

import com.todolist.model.Task;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.awt.Toolkit;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Periodically checks for due task reminders:
 * 1) A 10-minute advance reminder (mirroring the reference Android app)
 * 2) An exact-time alarm when a task reaches its scheduled date & time.
 */
public class AlarmScheduler {

    @FunctionalInterface
    public interface AlarmListener {
        void onAlarmTriggered(Task task, boolean isExactAlarm);
    }

    private final TaskService taskService;
    private final AlarmListener listener;
    private final ScheduledExecutorService executor;
    private volatile boolean started;

    public AlarmScheduler(TaskService taskService, AlarmListener listener) {
        this.taskService = taskService;
        this.listener = listener;
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "todo-alarm-scheduler");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void start() {
        if (started) {
            return;
        }
        started = true;
        executor.scheduleAtFixedRate(this::checkAlarmsSafely, 5, 10, TimeUnit.SECONDS);
    }

    public void stop() {
        executor.shutdownNow();
    }

    private void checkAlarmsSafely() {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<Task> tasks = taskService.getAllTasks();
            for (Task task : tasks) {
                if (task.isComplete()) {
                    continue;
                }
                LocalDateTime scheduled = task.getDateTime();
                long secondsUntil = Duration.between(now, scheduled).getSeconds();

                // Trigger exact alarm if scheduled time has arrived (within the last 24 hours so old missed tasks don't spam forever on fresh restart).
                if (!task.isAlarmSent() && secondsUntil <= 0 && secondsUntil >= -86400) {
                    Task updated = taskService.markReminderSent(task.getId(), true);
                    playChime();
                    if (listener != null) {
                        listener.onAlarmTriggered(updated, true);
                    }
                } else if (!task.isReminder10MinSent() && !task.isAlarmSent()
                        && secondsUntil > 0 && secondsUntil <= 600) {
                    // 10-minute early reminder, matching the reference app's second alarm (cal - 600000 ms).
                    Task updated = taskService.markReminderSent(task.getId(), false);
                    playChime();
                    if (listener != null) {
                        listener.onAlarmTriggered(updated, false);
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Alarm check failed: " + ex.getMessage());
        }
    }

    /**
     * Synthesizes a soft two-tone notification chime using standard Java Sound APIs.
     * Falls back to the system beep if audio output is unavailable.
     */
    public static void playChime() {
        Thread audioThread = new Thread(() -> {
            try {
                float sampleRate = 44100f;
                int totalMs = 520;
                int numSamples = (int) (sampleRate * totalMs / 1000.0);
                byte[] pcm = new byte[numSamples * 2];

                for (int i = 0; i < numSamples; i++) {
                    double t = i / sampleRate;
                    double freq = t < 0.24 ? 659.25 : 880.0; // E5 -> A5 chime
                    double localT = t < 0.24 ? t : t - 0.24;
                    double env = Math.min(1.0, localT / 0.015) * Math.exp(-localT * 9.0);
                    double sample = Math.sin(2.0 * Math.PI * freq * t) * env * 0.35;
                    short s = (short) (sample * Short.MAX_VALUE);
                    pcm[2 * i] = (byte) (s & 0xFF);
                    pcm[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
                }

                AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(format, pcm, 0, pcm.length);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception ignored) {
                Toolkit.getDefaultToolkit().beep();
            }
        }, "todo-alarm-chime");
        audioThread.setDaemon(true);
        audioThread.start();
    }
}

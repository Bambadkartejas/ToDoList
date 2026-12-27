package com.todolist;

import com.todolist.service.TaskService;
import com.todolist.storage.JsonTaskRepository;
import com.todolist.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the Java To-Do List desktop application.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look & feel if system LAF is unavailable.
        }

        Path storagePath = Paths.get(System.getProperty("user.dir"), "data", "tasks.json");
        JsonTaskRepository repository = new JsonTaskRepository(storagePath);
        TaskService taskService = new TaskService(repository);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(taskService);
            frame.setVisible(true);
        });
    }
}

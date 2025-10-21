import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class Task {
    private String description;
    private int priority;

    public Task(String description, int priority) {
        this.description = description;
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return "[Priority " + priority + "] " + description;
    }
}

public class TaskManagerGUI extends JFrame {
    private LinkedList<Task> pendingTasks = new LinkedList<>();
    private Stack<Task> completedTasks = new Stack<>();
    private PriorityQueue<Task> priorityQueue;
    private ArrayList<Task> allTasks = new ArrayList<>();

    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> taskList = new JList<>(listModel);
    private JTextField descField = new JTextField(20);
    private JComboBox<Integer> priorityBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private JTextField searchField = new JTextField(15);

    public TaskManagerGUI() {
        setTitle("Task Manager using Collections");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Task::getPriority));

        //UI Components
        JPanel inputPanel = new JPanel();
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Task"));
        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descField);
        inputPanel.add(new JLabel("Priority:"));
        inputPanel.add(priorityBox);

        JButton addBtn = new JButton("Add Task");
        JButton completeBtn = new JButton("Complete Task");
        JButton undoBtn = new JButton("Undo Completion");
        JButton viewPriorityBtn = new JButton("View by Priority");
        JButton showPendingBtn = new JButton("Show Pending");
        JButton searchBtn = new JButton("Search");

        inputPanel.add(addBtn);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Task List"));
        listPanel.add(new JScrollPane(taskList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(completeBtn);
        bottomPanel.add(undoBtn);
        bottomPanel.add(viewPriorityBtn);
        bottomPanel.add(showPendingBtn);
        bottomPanel.add(new JLabel("Search:"));
        bottomPanel.add(searchField);
        bottomPanel.add(searchBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(listPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        //Button Listener
        addBtn.addActionListener(e -> addTask());
        completeBtn.addActionListener(e -> completeTask());
        undoBtn.addActionListener(e -> undoCompletion());
        viewPriorityBtn.addActionListener(e -> viewByPriority());
        showPendingBtn.addActionListener(e -> displayPending());
        searchBtn.addActionListener(e -> searchTasks());

        setVisible(true);
    }

    private void addTask() {
        String desc = descField.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a task description.");
            return;
        }
        int prio = (int) priorityBox.getSelectedItem();
        Task task = new Task(desc, prio);

        pendingTasks.add(task);
        allTasks.add(task);
        priorityQueue.add(task);

        descField.setText("");
        refreshList(pendingTasks);
        JOptionPane.showMessageDialog(this, "Task added successfully!");
    }

    private void completeTask() {
        int index = taskList.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to complete.");
            return;
        }
        Task completed = pendingTasks.remove(index);
        completedTasks.push(completed);
        priorityQueue.remove(completed);
        refreshList(pendingTasks);
        JOptionPane.showMessageDialog(this, "Completed task: " + completed);
    }

    private void undoCompletion() {
        if (completedTasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No completed tasks to undo.");
            return;
        }
        Task undone = completedTasks.pop();
        pendingTasks.addFirst(undone);
        priorityQueue.add(undone);
        refreshList(pendingTasks);
        JOptionPane.showMessageDialog(this, "Restored task: " + undone);
    }

    private void viewByPriority() {
        PriorityQueue<Task> tempQueue = new PriorityQueue<>(priorityQueue);
        ArrayList<Task> sortedList = new ArrayList<>();
        while (!tempQueue.isEmpty()) {
            sortedList.add(tempQueue.poll());
        }
        refreshList(sortedList);
    }

    private void displayPending() {
        refreshList(pendingTasks);
    }

    private void searchTasks() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a keyword to search.");
            return;
        }

        ArrayList<Task> results = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.getDescription().toLowerCase().contains(keyword)) {
                results.add(task);
            }
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks found for keyword: " + keyword);
        } else {
            refreshList(results);
        }
    }

    private void refreshList(Collection<Task> tasks) {
        listModel.clear();
        for (Task t : tasks) {
            listModel.addElement(t.toString());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TaskManagerGUI::new);
    }
}

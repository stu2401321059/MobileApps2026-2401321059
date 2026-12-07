
package com.example.taskmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskmanager.database.DatabaseHelper;
import com.example.taskmanager.models.Task;

import java.util.List;

public class TasksActivity extends AppCompatActivity {

    private LinearLayout taskContainer;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        databaseHelper = new DatabaseHelper(this);

        taskContainer = findViewById(R.id.taskContainer);

        Button addButton = findViewById(R.id.btnAddTask);
        Button backButton = findViewById(R.id.btnBack);

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TasksActivity.this,
                    AddTaskActivity.class
            );
            startActivity(intent);
        });

        backButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    // READ - Load all tasks
    private void loadTasks() {
        taskContainer.removeAllViews();

        List<Task> tasks = databaseHelper.getAllTasks();

        if (tasks.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No tasks available.");
            emptyText.setTextSize(18);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(16, 32, 16, 32);

            taskContainer.addView(emptyText);
            return;
        }

        for (Task task : tasks) {
            addTaskCard(task);
        }
    }

    // Create task card
    private void addTaskCard(Task task) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 20, 24, 20);
        card.setBackgroundResource(
                android.R.drawable.dialog_holo_light_frame
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 20);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(task.getTitle());
        title.setTextSize(20);
        title.setPadding(0, 0, 0, 8);

        TextView description = new TextView(this);
        description.setText(
                "Description: " +
                        (task.getDescription() == null
                                ? ""
                                : task.getDescription())
        );

        TextView details = new TextView(this);
        details.setText(
                "Category: " + task.getCategory() +
                        "\nPriority: " + task.getPriority() +
                        "\nDue date: " + task.getDueDate() +
                        "\nStatus: " +
                        (task.isCompleted()
                                ? "Completed"
                                : "Not completed")
        );

        // Buttons
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button editButton = new Button(this);
        editButton.setText("Edit");

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        Button shareButton = new Button(this);
        shareButton.setText("Share");

        buttons.addView(editButton);
        buttons.addView(deleteButton);
        buttons.addView(shareButton);

        card.addView(title);
        card.addView(description);
        card.addView(details);
        card.addView(buttons);

        taskContainer.addView(card);

        // UPDATE - Edit task
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TasksActivity.this,
                    AddTaskActivity.class
            );

            intent.putExtra("task_id", task.getTaskId());
            startActivity(intent);
        });

        // DELETE - Delete task
        deleteButton.setOnClickListener(v -> confirmDelete(task));

        // SHARE INTENT - Share task
        shareButton.setOnClickListener(v -> shareTask(task));
    }

    // SHARE INTENT
    private void shareTask(Task task) {

        String taskInfo =
                "Task: " + task.getTitle() +
                        "\nDescription: " + task.getDescription() +
                        "\nCategory: " + task.getCategory() +
                        "\nPriority: " + task.getPriority() +
                        "\nDue date: " + task.getDueDate() +
                        "\nStatus: " +
                        (task.isCompleted()
                                ? "Completed"
                                : "Not completed");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, taskInfo);

        Intent chooser = Intent.createChooser(
                shareIntent,
                "Share task"
        );

        startActivity(chooser);
    }

    // DELETE confirmation
    private void confirmDelete(Task task) {

        new AlertDialog.Builder(this)
                .setTitle("Delete task")
                .setMessage(
                        "Are you sure you want to delete this task?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    int result = databaseHelper.deleteTask(
                            task.getTaskId()
                    );

                    if (result > 0) {
                        Toast.makeText(
                                this,
                                "Task deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadTasks();

                    } else {
                        Toast.makeText(
                                this,
                                "Error deleting task",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
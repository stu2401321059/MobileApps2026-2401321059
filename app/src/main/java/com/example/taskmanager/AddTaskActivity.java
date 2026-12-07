
package com.example.taskmanager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskmanager.database.DatabaseHelper;
import com.example.taskmanager.models.Task;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private EditText titleInput, descriptionInput, dateInput;
    private Spinner categorySpinner, prioritySpinner;
    private CheckBox completedCheck;

    private DatabaseHelper databaseHelper;
    private int taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        databaseHelper = new DatabaseHelper(this);

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dateInput = findViewById(R.id.dateInput);

        categorySpinner = findViewById(R.id.categorySpinner);
        prioritySpinner = findViewById(R.id.prioritySpinner);

        completedCheck = findViewById(R.id.completedCheck);

        Button saveButton = findViewById(R.id.saveButton);
        Button backButton = findViewById(R.id.backButton);

        String[] categories = {
                "Personal", "Work", "Study", "Other"
        };

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);

        String[] priorities = {
                "Low", "Medium", "High"
        };

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );

        priorityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        prioritySpinner.setAdapter(priorityAdapter);

        dateInput.setOnClickListener(v -> showDatePicker());

        // Проверка дали редактираме съществуваща задача
        taskId = getIntent().getIntExtra("task_id", -1);

        if (taskId != -1) {
            loadTask();
            saveButton.setText("Update Task");
        }

        saveButton.setOnClickListener(v -> saveTask());

        backButton.setOnClickListener(v -> finish());
    }

    private void loadTask() {
        Task task = databaseHelper.getTaskById(taskId);

        if (task == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleInput.setText(task.getTitle());
        descriptionInput.setText(task.getDescription());
        dateInput.setText(task.getDueDate());
        completedCheck.setChecked(task.isCompleted());

        setSpinnerValue(categorySpinner, task.getCategory());
        setSpinnerValue(prioritySpinner, task.getPriority());
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        if (value == null) return;

        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void saveTask() {
        String title = titleInput.getText().toString().trim();

        if (title.isEmpty()) {
            titleInput.setError("Please enter a task title");
            titleInput.requestFocus();
            return;
        }

        String description = descriptionInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();
        String priority = prioritySpinner.getSelectedItem().toString();
        String dueDate = dateInput.getText().toString().trim();
        boolean completed = completedCheck.isChecked();

        Task task = new Task(
                taskId == -1 ? 0 : taskId,
                title,
                description,
                category,
                priority,
                dueDate,
                completed
        );

        if (taskId == -1) {
            long result = databaseHelper.insertTask(task);

            if (result != -1) {
                Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error adding task", Toast.LENGTH_SHORT).show();
            }

        } else {
            int result = databaseHelper.updateTask(task);

            if (result > 0) {
                Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating task", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "/"
                            + (selectedMonth + 1) + "/"
                            + selectedYear;

                    dateInput.setText(selectedDate);
                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
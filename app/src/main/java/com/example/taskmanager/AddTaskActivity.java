package com.example.taskmanager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private EditText titleInput, descriptionInput, dateInput;
    private Spinner categorySpinner, prioritySpinner;
    private CheckBox completedCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Свързване с XML елементите
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dateInput = findViewById(R.id.dateInput);

        categorySpinner = findViewById(R.id.categorySpinner);
        prioritySpinner = findViewById(R.id.prioritySpinner);

        completedCheck = findViewById(R.id.completedCheck);

        Button saveButton = findViewById(R.id.saveButton);
        Button backButton = findViewById(R.id.backButton);

        // Категории
        String[] categories = {
                "Personal",
                "Work",
                "Study",
                "Other"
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

        // Приоритети
        String[] priorities = {
                "Low",
                "Medium",
                "High"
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

        // Избор на дата
        dateInput.setOnClickListener(v -> showDatePicker());

        // Бутон за запазване (засега само проверява полетата)
        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();

            if (title.isEmpty()) {
                titleInput.setError("Please enter a task title");
            } else {
                finish();
            }
        });

        // Връщане назад
        backButton.setOnClickListener(v -> finish());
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
}
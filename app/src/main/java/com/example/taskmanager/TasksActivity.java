package com.example.taskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class TasksActivity extends AppCompatActivity {

    private LinearLayout taskContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        taskContainer = findViewById(R.id.taskContainer);

        Button btnAddTask = findViewById(R.id.btnAddTask);
        Button btnBack = findViewById(R.id.btnBack);

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());

        showMessage();
    }

    private void showMessage() {

        TextView message = new TextView(this);

        message.setText("Your tasks will appear here.");
        message.setTextSize(16);
        message.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        message.setGravity(Gravity.CENTER);
        message.setPadding(20, 40, 20, 40);

        taskContainer.addView(message);
    }
}
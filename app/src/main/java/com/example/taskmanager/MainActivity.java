package com.example.taskmanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        preferences = getSharedPreferences("AppSettings", MODE_PRIVATE);

        boolean isDarkMode = preferences.getBoolean("dark_mode", false);

        // Прилагане на запазената тема
        setThemeMode(isDarkMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Намиране на елементите от XML
        Button btnTasks = findViewById(R.id.btnTasks);
        Button btnAddTask = findViewById(R.id.btnAddTask);
        SwitchCompat themeSwitch = findViewById(R.id.themeSwitch);

        // Задаване на състоянието на Switch
        themeSwitch.setChecked(isDarkMode);

        // Отваряне на списъка със задачи
        btnTasks.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TasksActivity.class);
            startActivity(intent);
        });

        // Отваряне на добавянето на задача
        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);
            startActivity(intent);
        });

        // Смяна на Dark/Light Mode
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            preferences.edit()
                    .putBoolean("dark_mode", isChecked)
                    .apply();

            setThemeMode(isChecked);
        });
    }

    private void setThemeMode(boolean isDarkMode) {

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
            );
        } else {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
            );
        }
    }
}
package com.example.powerpal;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.net.Uri;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_about);

        // Back to Main Screen
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            finish();
        });

        // GitHub Repository Button
        Button btnGithub = findViewById(R.id.btnGithub);

        btnGithub.setOnClickListener(v -> {
            String url = "https://github.com/irdinaa77/Powerpal";

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
    }
}

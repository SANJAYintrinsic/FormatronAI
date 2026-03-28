package com.example.docformatter;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ReportViewerActivity extends AppCompatActivity {
    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportviewer);
        TextView tv = findViewById(R.id.tvReport);
        Intent intent = getIntent();
        String reportUrl = intent.getStringExtra("reportUrl"); // optional
        if (reportUrl != null && !reportUrl.isEmpty()) {
            tv.setText(reportUrl);
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(reportUrl));
                startActivity(i);
                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open report: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            tv.setText("No report URL provided. Reports will appear here once AI generates them.");
        }
    }
}

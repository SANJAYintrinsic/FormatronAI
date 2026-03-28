package com.example.docformatter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
    }

    public void onUploadClicked(View v) { startActivity(new Intent(this, UploadActivity.class)); }
    public void onViewReportsClicked(View v) { startActivity(new Intent(this, ReportViewerActivity.class)); }
    public void onHistoryClicked(View v) { startActivity(new Intent(this, HistoryActivity.class)); }
    public void onProfileClicked(View v) { /* TODO: profile settings */ }
    public void onLogoutClicked(View v) {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

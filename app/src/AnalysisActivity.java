package com.example.docformatter;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AnalysisActivity extends AppCompatActivity {
    private TextView tvResult;
    private String docId;
    private FirebaseFirestore db;
    private DocumentModel model;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);
        tvResult = findViewById(R.id.tvResult);
        db = FirebaseFirestore.getInstance();
        docId = getIntent().getStringExtra("docId");
        if (docId == null) {
            tvResult.setText("No document specified");
            return;
        }
        loadDocument();
    }

    private void loadDocument() {
        db.collection("documents").document(docId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful() && task.getResult() != null) {
                    DocumentSnapshot snap = task.getResult();
                    model = snap.toObject(DocumentModel.class);
                    if (model != null) {
                        model.id = snap.getId();
                        String status = model.status == null ? "(unknown)" : model.status;
                        double score = model.complianceScore;
                        String fileName = model.fileName == null ? "(no name)" : model.fileName;
                        tvResult.setText("File: " + fileName + "\nStatus: " + status + "\nCompliance: " + score + "%");
                    }
                } else {
                    tvResult.setText("Failed to load document: " + task.getException());
                }
            }
        });
    }

    public void onViewModifiedClicked(View v) {
        if (model == null) { Toast.makeText(this, "No model loaded", Toast.LENGTH_SHORT).show(); return; }
        String url = model.modifiedFileUrl;
        if (url == null || url.isEmpty()) { Toast.makeText(this, "Modified file not available", Toast.LENGTH_SHORT).show(); return; }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    public void onViewReportClicked(View v) {
        if (model == null) { Toast.makeText(this, "No model loaded", Toast.LENGTH_SHORT).show(); return; }
        String url = model.reportUrl;
        if (url == null || url.isEmpty()) { Toast.makeText(this, "Report not available", Toast.LENGTH_SHORT).show(); return; }
        // open report URL (PDF) using external viewer
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
}

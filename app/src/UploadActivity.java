package com.example.docformatter;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.util.HashMap;
import java.util.Map;

public class UploadActivity extends AppCompatActivity {
    private static final int PICK_FILE = 1002;
    private Uri selectedUri;
    private TextView tvSelected;
    private StorageReference storageRef;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);
        tvSelected = findViewById(R.id.tvSelected);
        storageRef = FirebaseStorage.getInstance().getReference();
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            // not logged in
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    public void onChooseFileClicked(View v) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*");
        String[] mimeTypes = {"application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"};
        i.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(Intent.createChooser(i, "Select Document"), PICK_FILE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            selectedUri = data.getData();
            String name = getFileName(selectedUri);
            tvSelected.setText(name);
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    public void onAnalyzeClicked(View v) {
        if (selectedUri == null) {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUser == null) { Toast.makeText(this, "User not signed in", Toast.LENGTH_SHORT).show(); return; }
        final String fileName = getFileName(selectedUri);
        final StorageReference fileRef = storageRef.child("documents/" + currentUser.getUid() + "/" + System.currentTimeMillis() + "_" + fileName);
        UploadTask uploadTask = fileRef.putFile(selectedUri);
        uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override public void onSuccess(Uri uri) {
                        String downloadUrl = uri.toString();
                        // create firestore entry
                        Map<String, Object> doc = new HashMap<>();
                        doc.put("userId", currentUser.getUid());
                        doc.put("fileName", fileName);
                        doc.put("fileUrl", downloadUrl);
                        doc.put("status", "uploaded");
                        doc.put("timestamp", System.currentTimeMillis());
                        doc.put("complianceScore", 0.0);
                        db.collection("documents").add(doc).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override public void onSuccess(DocumentReference documentReference) {
                                String docId = documentReference.getId();
                                Toast.makeText(UploadActivity.this, "Uploaded. Starting analysis...", Toast.LENGTH_SHORT).show();
                                // Trigger AI (placeholder) - replace with actual API call later
                                triggerAIAnalysis(downloadUrl, docId);
                                // Open analysis screen
                                Intent i = new Intent(UploadActivity.this, AnalysisActivity.class);
                                i.putExtra("docId", docId);
                                startActivity(i);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override public void onFailure(@NonNull Exception e) {
                                Toast.makeText(UploadActivity.this, "Failed to save metadata: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override public void onFailure(@NonNull Exception e) {
                Toast.makeText(UploadActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void triggerAIAnalysis(String fileUrl, String docId) {
        // TODO: Replace this method with a real call to your AI backend (Flask/Django)
        // For now we simulate an immediate AI response by updating the Firestore document:
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "completed"); // or 'processing' during real workflow
        updates.put("modifiedFileUrl", fileUrl); // placeholder — usually AI will produce a modified file
        updates.put("reportUrl", ""); // placeholder for PDF report URL
        updates.put("complianceScore", 75.0);
        FirebaseFirestore.getInstance().collection("documents").document(docId).update(updates);
    }
}

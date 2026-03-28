package com.example.docformatter;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private List<DocumentModel> items = new ArrayList<>();
    private FirebaseFirestore db;
    private TextView tvEmpty;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        rvHistory = findViewById(R.id.rvHistory);
        tvEmpty = findViewById(R.id.tvReport);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(this, items);
        rvHistory.setAdapter(adapter);
        db = FirebaseFirestore.getInstance();
        loadHistory();
    }

    private void loadHistory() {
        String uid = FirebaseAuth.getInstance().getCurrentUser() == null ? "" : FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("documents").whereEqualTo("userId", uid).orderBy("timestamp").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful() && task.getResult() != null) {
                    items.clear();
                    for (QueryDocumentSnapshot doc : task.getResult()) {
                        DocumentModel m = doc.toObject(DocumentModel.class);
                        m.id = doc.getId();
                        items.add(m);
                    }
                    adapter.notifyDataSetChanged();
                    if (items.isEmpty()) {
                        tvEmpty.setText("No documents found");
                    } else {
                        tvEmpty.setText(""); // clear placeholder
                    }
                } else {
                    tvEmpty.setText("Failed to load history: " + task.getException());
                }
            }
        });
    }
}

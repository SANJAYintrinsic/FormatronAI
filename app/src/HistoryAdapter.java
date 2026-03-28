package com.example.docformatter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HViewHolder> {
    private List<DocumentModel> items;
    private Context ctx;

    public HistoryAdapter(Context ctx, List<DocumentModel> items) {
        this.ctx = ctx;
        this.items = items;
    }

    @NonNull @Override public HViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HViewHolder(v);
    }

    @Override public void onBindViewHolder(@NonNull HViewHolder holder, int position) {
        DocumentModel m = items.get(position);
        holder.tvFileName.setText(m.fileName == null ? "(no name)" : m.fileName);
        holder.tvStatus.setText("Status: " + (m.status==null?"unknown":m.status));
        holder.btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // Open analysis screen for this item
                Intent i = new Intent(ctx, AnalysisActivity.class);
                i.putExtra("docId", m.id);
                ctx.startActivity(i);
            }
        });
        holder.btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (m.modifiedFileUrl != null && !m.modifiedFileUrl.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(m.modifiedFileUrl));
                    ctx.startActivity(intent);
                } else if (m.fileUrl != null) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(m.fileUrl));
                    ctx.startActivity(intent);
                }
            }
        });
    }

    @Override public int getItemCount() { return items==null?0:items.size(); }

    public static class HViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName, tvStatus;
        Button btnOpen, btnDownload;
        public HViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnOpen = itemView.findViewById(R.id.btnOpen);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}

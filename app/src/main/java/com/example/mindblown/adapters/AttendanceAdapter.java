package com.example.mindblown.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import com.example.mindblown.R;
import com.example.mindblown.models.AttendanceLog;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<AttendanceLog> list;

    public AttendanceAdapter(List<AttendanceLog> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceLog log = list.get(position);

        holder.tvEmotion.setText(log.getDetectedEmotion());

        // Format Tanggal sederhana (memotong string ISO)
        // Idealnya pakai SimpleDateFormat, tapi ini cara cepat:
        String rawDate = log.getCreatedAt();
        if(rawDate != null && rawDate.length() > 10) {
            holder.tvDate.setText(rawDate.substring(0, 10) + " " + rawDate.substring(11, 16));
        } else {
            holder.tvDate.setText(rawDate);
        }

        holder.tvOriginalText.setText(log.getOriginalText());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmotion, tvDate, tvOriginalText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmotion = itemView.findViewById(R.id.tvEmotion);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvOriginalText = itemView.findViewById(R.id.tvOriginalText);
        }
    }
}
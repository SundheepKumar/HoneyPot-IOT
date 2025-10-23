package com.sandy.honeypotmonitorapp;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {

    private final List<HoneypotLog> items = new ArrayList<>();

    public void addItem(HoneypotLog log) {
        items.add(0, log); // newest at top
        notifyItemInserted(0);
    }

    @Override
    public LogAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(LogAdapter.ViewHolder holder, int position) {
        HoneypotLog log = items.get(position);
        holder.tvEventType.setText(log.event_type != null ? log.event_type : "--");
        String details = (log.details != null ? log.details : "");
        if (log.username != null && !log.username.isEmpty()) {
            details += " user=" + log.username;
        }
        holder.tvDetails.setText(details);
        holder.tvIp.setText(log.attacker_ip != null ? log.attacker_ip : "N/A");
        holder.tvProfile.setText(log.profile != null ? log.profile : "");
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventType, tvDetails, tvIp, tvProfile;
        ViewHolder(View v) {
            super(v);
            tvEventType = v.findViewById(R.id.tv_event_type);
            tvDetails = v.findViewById(R.id.tv_details);
            tvIp = v.findViewById(R.id.tv_ip);
            tvProfile = v.findViewById(R.id.tv_profile_tag);
        }
    }
}

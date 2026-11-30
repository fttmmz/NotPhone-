package com.example.notphone.ui.memory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.ui.system.Look;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class NoteAdapter extends ArrayAdapter<MemoryEntity> {
    public NoteAdapter(Context context, List<MemoryEntity> items) { super(context, 0, items); }
    static class ViewHolder { TextView title, subtitle; }
    @Override public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_memory, parent, false);

            holder = new ViewHolder();
            holder.title = convertView.findViewById(R.id.memory_row_title);
            holder.subtitle = convertView.findViewById(R.id.memory_row_subtitle);
            convertView.setTag(holder);
        } else holder = (ViewHolder) convertView.getTag();
        MemoryEntity item = getItem(position);
        boolean locked = item.unlockAt > System.currentTimeMillis();
        holder.title.setText(locked ? "🔒 Time Capsule" : item.title);
        String date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(item.createdAt));
        holder.subtitle.setText(locked ? "Unlocks " + DateFormat.getDateTimeInstance().format(new Date(item.unlockAt)) : date + "  •  " + (item.reaction == null ? "No reaction" : item.reaction));
        return convertView;
    }
}

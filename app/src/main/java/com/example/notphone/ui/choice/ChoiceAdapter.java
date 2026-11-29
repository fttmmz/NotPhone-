package com.example.notphone.ui.choice;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class ChoiceAdapter extends ArrayAdapter<ChoiceEntity> {
    public interface Actions { void postpone(ChoiceEntity item); void complete(ChoiceEntity item); }
    private final Actions actions;
    public ChoiceAdapter(Context context, List<ChoiceEntity> items, Actions actions) { super(context, 0, items); this.actions = actions; }
    static class Holder { TextView title, detail; Button postpone, done; }
    @Override public View getView(int position, View row, ViewGroup parent) {
        Holder h;
        if (row == null) { row = LayoutInflater.from(getContext()).inflate(R.layout.item_choice, parent, false); h = new Holder(); h.title = row.findViewById(R.id.choice_row_title); h.detail = row.findViewById(R.id.choice_row_detail); h.postpone = row.findViewById(R.id.choice_postpone); h.done = row.findViewById(R.id.choice_done); row.setTag(h); } else h = (Holder) row.getTag();
        ChoiceEntity item = getItem(position);
        h.title.setText(item.title);
        if (item.completed) { h.detail.setText("Completed"); h.postpone.setVisibility(View.GONE); h.done.setVisibility(View.GONE); }
        else { h.detail.setText(item.postponedUntil > System.currentTimeMillis() ? "Postponed until " + DateFormat.getDateInstance().format(new Date(item.postponedUntil)) : (item.description == null ? "No description" : item.description)); h.postpone.setVisibility(View.VISIBLE); h.done.setVisibility(View.VISIBLE); }
        h.postpone.setOnClickListener(v -> actions.postpone(item)); h.done.setOnClickListener(v -> actions.complete(item));
        return row;
    }
}

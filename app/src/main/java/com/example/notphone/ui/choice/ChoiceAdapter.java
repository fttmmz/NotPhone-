package com.example.notphone.ui.choice;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.ui.system.Look;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class ChoiceAdapter extends ArrayAdapter<ChoiceEntity> {
    public interface Actions { void postpone(ChoiceEntity item); void toggleDone(ChoiceEntity item); }
    private final Actions actions;
    public ChoiceAdapter(Context context, List<ChoiceEntity> items, Actions actions) { super(context, 0, items); this.actions = actions; }
    static class Holder { TextView title, detail; CheckBox check; Button postpone; }
    @Override public View getView(int position, View row, ViewGroup parent) {
        Holder h;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_choice, parent, false);
            Look.skin(row);      // styles the "Not Today" button

            h = new Holder();
            h.title = row.findViewById(R.id.choice_row_title); h.detail = row.findViewById(R.id.choice_row_detail);
            h.check = row.findViewById(R.id.choice_check); h.postpone = row.findViewById(R.id.choice_postpone);
            row.setTag(h);
        } else h = (Holder) row.getTag();
        final ChoiceEntity item = getItem(position);
        h.title.setText(item.title);
        h.check.setChecked(item.completed);
        if (item.completed) {
            h.title.setPaintFlags(h.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);   // completed style
            h.detail.setText("Completed"); h.postpone.setVisibility(View.GONE);
        } else {
            h.title.setPaintFlags(h.title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.detail.setText(item.postponedUntil > System.currentTimeMillis()
                    ? "Postponed until " + DateFormat.getDateInstance().format(new Date(item.postponedUntil)) + "  (x" + item.postponeCount + ")"
                    : (item.description == null || item.description.isEmpty() ? "No description" : item.description));
            h.postpone.setVisibility(View.VISIBLE);
        }
        h.postpone.setOnClickListener(v -> actions.postpone(item));
        h.check.setOnClickListener(v -> actions.toggleDone(item));
        return row;
    }
}

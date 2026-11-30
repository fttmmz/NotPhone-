package com.example.notphone.ui.time;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.notphone.R;
import com.example.notphone.ui.system.Look;

import java.util.List;
public class EventAdapter extends ArrayAdapter<TimeEvent>{
    public EventAdapter(Context c,List<TimeEvent> events){super(c,0,events);}
    static class Holder{TextView title,detail;}
    @Override public View getView(int position,View view,ViewGroup parent){
        Holder h;
        if(view==null)
        {
            view=LayoutInflater.from(getContext()).inflate(R.layout.time_event_row,parent,false);

            h=new Holder();
            h.title=view.findViewById(R.id.time_row_title);
            h.detail=view.findViewById(R.id.time_row_detail);view.setTag(h);}
            else h=(Holder)view.getTag();
        TimeEvent e=getItem(position);
        h.title.setText(e.title);
        h.detail.setText(TimeDates.format(e.start,"MMM d, HH:mm")+" – "+TimeDates.format(e.end,"MMM d, HH:mm"));
        return view;
    }
}

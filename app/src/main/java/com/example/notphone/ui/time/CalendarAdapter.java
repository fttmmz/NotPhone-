package com.example.notphone.ui.time;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.notphone.R;
import java.util.List;
public class CalendarAdapter extends ArrayAdapter<Long>{
    private final long selected;
    public CalendarAdapter(Context c,List<Long> days,long selected){super(c,0,days);this.selected=selected;}
    @Override public View getView(int position,View convertView,ViewGroup parent){
        TextView cell=(TextView)(convertView==null?LayoutInflater.from(getContext()).inflate(R.layout.time_day_cell,parent,false):convertView);
        long date=getItem(position);cell.setText(date==0?"":TimeDates.format(date,"d"));
        cell.setBackgroundColor(date!=0&&date==selected?0x553399FF:0x00000000); return cell;
    }
}

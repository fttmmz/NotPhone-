package com.example.notphone.ui.time;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.TextView;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarActivity extends BaseActivity {
    private TimeStore store;
    private long selected;
    private Calendar month;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){updateCountdown();handler.postDelayed(this,1000);}};
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);setContentView(R.layout.activity_calendar);TimeInsets.apply(findViewById(R.id.time_root));
        store=new TimeStore(this);selected=state==null?TimeDates.day(System.currentTimeMillis()):state.getLong("selected");
        month=TimeDates.calendar(state==null?selected:state.getLong("month"));month.set(Calendar.DAY_OF_MONTH,1);
        findViewById(R.id.time_previous).setOnClickListener(v->moveMonth(-1));findViewById(R.id.time_next).setOnClickListener(v->moveMonth(1));
        findViewById(R.id.challenge_open).setOnClickListener(v->startActivity(new Intent(this,com.example.notphone.ui.challenge.ChallengeHubActivity.class)));
        findViewById(R.id.time_add).setOnClickListener(v->openEditor(0));
        render();
    }
    private void moveMonth(int amount){month.add(Calendar.MONTH,amount);selected=TimeDates.day(month.getTimeInMillis());render();}
    private void render(){
        ((TextView)findViewById(R.id.time_month)).setText(TimeDates.format(month.getTimeInMillis(),"MMMM yyyy"));
        List<Long> days=new ArrayList<>();int offset=month.get(Calendar.DAY_OF_WEEK)-Calendar.SUNDAY;
        for(int i=0;i<offset;i++)days.add(0L);
        Calendar c=(Calendar)month.clone();int max=c.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int i=1;i<=max;i++){c.set(Calendar.DAY_OF_MONTH,i);days.add(TimeDates.day(c.getTimeInMillis()));}
        while(days.size()<42)days.add(0L);
        GridView grid=findViewById(R.id.time_grid);grid.setAdapter(new CalendarAdapter(this,days,selected));
        grid.setOnItemClickListener((parent,view,pos,id)->{long value=days.get(pos);if(value!=0){selected=value;render();}});
        ((TextView)findViewById(R.id.time_selected)).setText(TimeDates.format(selected,"EEEE, MMMM d"));
        ListView list=findViewById(R.id.time_events);List<TimeEvent> rows=store.forDay(selected,TimeDates.nextDay(selected));
        list.setEmptyView(findViewById(R.id.time_empty));list.setAdapter(new EventAdapter(this,rows));
        list.setOnItemClickListener((p,v,pos,id)->openEditor(rows.get(pos).id));
        updateCountdown();
    }
    private void openEditor(long id){Intent i=new Intent(this,EventEditorActivity.class);i.putExtra(EventEditorActivity.EVENT_ID,id);i.putExtra(com.example.notphone.logic.Keys.EXTRA_EVENT_START,selected);startActivity(i);}
    private void updateCountdown(){
        long now=System.currentTimeMillis();TextView tv=findViewById(R.id.time_countdown);
        for(TimeEvent e:store.all())if(e.start>now){long seconds=(e.start-now)/1000;tv.setText(getString(R.string.time_countdown,e.title,seconds/86400,(seconds%86400)/3600,(seconds%3600)/60,seconds%60));return;}
        tv.setText(R.string.time_no_upcoming);
    }
    @Override protected void onResume(){super.onResume();render();handler.removeCallbacks(tick);handler.post(tick);}
    @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
    @Override protected void onSaveInstanceState(Bundle b){b.putLong("selected",selected);b.putLong("month",month.getTimeInMillis());super.onSaveInstanceState(b);}
    @Override protected void onDestroy(){store.close();super.onDestroy();}
}

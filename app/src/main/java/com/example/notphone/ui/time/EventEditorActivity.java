package com.example.notphone.ui.time;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.example.notphone.ui.choice.PrepTasksActivity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.logic.Keys;
import com.example.notphone.logic.MoodManager;
import com.example.notphone.logic.ChaosSettings;
import com.example.notphone.ui.system.BaseActivity;
import java.util.Calendar;
import java.util.List;

public class EventEditorActivity extends BaseActivity {

    private final ActivityResultLauncher<Intent> prepTasksLauncher =
        registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> handlePrepResult(result.getResultCode(), result.getData()));

    public static final String EVENT_ID="com.example.notphone.EVENT_ID";
    private TimeStore store;private long id,start,end;private EditText title;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);setContentView(R.layout.activity_event_editor);TimeInsets.apply(findViewById(R.id.time_editor_root));store=new TimeStore(this);title=findViewById(R.id.time_title);
        id=getIntent().getLongExtra(EVENT_ID,0);TimeEvent e=store.get(id);
        long base=getIntent().getLongExtra(Keys.EXTRA_EVENT_START,TimeDates.day(System.currentTimeMillis()));
        Calendar c=TimeDates.calendar(base);if(base==TimeDates.day(base))c.set(Calendar.HOUR_OF_DAY,9);
        start=c.getTimeInMillis();end=start+3600000;
        if(e!=null){title.setText(e.title);start=e.start;end=e.end;}else{String prefill=getIntent().getStringExtra(Keys.EXTRA_PREFILL_TEXT);if(prefill==null)prefill=getIntent().getStringExtra(Keys.EXTRA_TASK_TITLE);if(prefill!=null)title.setText(prefill);}
        if(b!=null){start=b.getLong("start");end=b.getLong("end");title.setText(b.getString("title"));}
        findViewById(R.id.time_start_date).setOnClickListener(v->pickDate(true));findViewById(R.id.time_end_date).setOnClickListener(v->pickDate(false));
        findViewById(R.id.time_start_clock).setOnClickListener(v->pickTime(true));findViewById(R.id.time_end_clock).setOnClickListener(v->pickTime(false));
        findViewById(R.id.time_save).setOnClickListener(v->save());View delete=findViewById(R.id.time_delete);delete.setVisibility(id==0?View.GONE:View.VISIBLE);
        delete.setOnClickListener(v->new AlertDialog.Builder(this).setMessage(R.string.time_delete_question).setNegativeButton(android.R.string.cancel,null).setPositiveButton(R.string.time_delete,(d,w)->{store.delete(id);finish();}).show());refresh();
    }
    private void refresh(){button(R.id.time_start_date,TimeDates.format(start,"EEE, MMM d, yyyy"));button(R.id.time_end_date,TimeDates.format(end,"EEE, MMM d, yyyy"));button(R.id.time_start_clock,TimeDates.format(start,"HH:mm"));button(R.id.time_end_clock,TimeDates.format(end,"HH:mm"));}
    private void button(int id,String value){((Button)findViewById(id)).setText(value);}
    private void pickDate(boolean first){Calendar c=TimeDates.calendar(first?start:end);new DatePickerDialog(this,(v,y,m,d)->{c.set(y,m,d);if(first){long duration=end-start;start=c.getTimeInMillis();end=start+Math.max(duration,3600000);}else end=c.getTimeInMillis();refresh();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    private void pickTime(boolean first){Calendar c=TimeDates.calendar(first?start:end);new TimePickerDialog(this,(v,h,m)->{c.set(Calendar.HOUR_OF_DAY,h);c.set(Calendar.MINUTE,m);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(first)start=c.getTimeInMillis();else end=c.getTimeInMillis();refresh();},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true).show();}
    private void save(){String name=title.getText().toString().trim();if(name.isEmpty()){title.setError(getString(R.string.time_title_required));title.requestFocus();return;}if(end<=start){Toast.makeText(this,R.string.time_end_error,Toast.LENGTH_LONG).show();return;}
        TimeEvent e=new TimeEvent(id,name,start,end);List<TimeEvent> conflicts=OverlapChecker.find(store,e);
        if(!conflicts.isEmpty()){StringBuilder message=new StringBuilder();for(TimeEvent other:conflicts)message.append(name).append(" / ").append(other.title).append("\n");new AlertDialog.Builder(this).setTitle(R.string.time_paradox).setMessage(message.toString()).setNegativeButton(R.string.time_change,null).setPositiveButton(R.string.time_save_anyway,(d,w)->{MoodManager.onParadox(this);persist(e);}).show();}else persist(e);
    }
    private void persist(TimeEvent e){store.save(e);if(e.start<System.currentTimeMillis()&&ChaosSettings.isOn(this))Toast.makeText(this,R.string.time_past_joke,Toast.LENGTH_LONG).show();else Toast.makeText(this,R.string.time_saved,Toast.LENGTH_SHORT).show();setResult(RESULT_OK);
        if (e.id == 0) {
            new AlertDialog.Builder(this)
                .setTitle("Prepare for your event?")
                .setMessage("NotPhone can create three preparation tasks for you.")
                .setPositiveButton("Yes", (d,w) -> {
                    Intent i = new Intent(this, PrepTasksActivity.class);
                    i.putExtra(PrepTasksActivity.EXTRA_EVENT_TITLE, e.title);
                    prepTasksLauncher.launch(i);
                })
                .setNegativeButton("No thanks", (d,w) -> finish())
                .setOnCancelListener(d -> finish())
                .show();
        } else finish();
    }

    private void handlePrepResult(int result, Intent data) {
        if (result == RESULT_OK && data != null) {
            int count = data.getIntExtra(PrepTasksActivity.EXTRA_COUNT, 0);
            Toast.makeText(this, count + " preparation tasks created",
                Toast.LENGTH_LONG).show();
        }
        finish();
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putLong("start",start);b.putLong("end",end);b.putString("title",title.getText().toString());super.onSaveInstanceState(b);}
    @Override protected void onDestroy(){store.close();super.onDestroy();}
}

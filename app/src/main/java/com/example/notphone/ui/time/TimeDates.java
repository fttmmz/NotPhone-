package com.example.notphone.ui.time;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
public final class TimeDates {
    private TimeDates(){}
    public static Calendar calendar(long ms){Calendar c=Calendar.getInstance();c.setTimeInMillis(ms);return c;}
    public static long day(long ms){Calendar c=calendar(ms);c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);return c.getTimeInMillis();}
    public static long nextDay(long ms){Calendar c=calendar(day(ms));c.add(Calendar.DATE,1);return c.getTimeInMillis();}
    public static String format(long ms,String pattern){return new SimpleDateFormat(pattern,Locale.getDefault()).format(new Date(ms));}
}

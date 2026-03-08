package ru.thelv.joy;

import android.content.Context;
import android.widget.Toast;

import java.util.Date;

public class Toast_
{
    private static long time=0;
    public static void show(Context context, String text)
    {
        long time_=(new Date().getTime());
        if(time_-time>5000)
        {
            time=time_;
            Toast.makeText(context, text, Toast.LENGTH_LONG).show();
        }
    }
}

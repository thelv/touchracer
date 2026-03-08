package ru.thelv.joy;

import android.os.Handler;
import android.os.Looper;

public abstract class UISync implements Runnable
{
    private static Handler UIThreadHandler=null;
    protected Object param;

    public UISync(Object param)
    {
        if(UIThreadHandler==null)
        {
            UIThreadHandler=new Handler(Looper.getMainLooper());
        }

        this.param=param;
        UIThreadHandler.post(this);
    }
}
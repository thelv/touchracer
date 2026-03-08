package ru.thelv.joy;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

public class TouchInterceptLayout extends LinearLayout
{
    Handler handler;

    public TouchInterceptLayout(Context context, AttributeSet attrs)
    {
        super(context, attrs);
        setWillNotDraw(false);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e)
    {
        if(handler!=null) handler.handle(e);
        return false;
    }

    public void setHandler(Handler handler)
    {
        this.handler=handler;
    }

    public interface Handler
    {
        public void handle(MotionEvent e);
    }
}

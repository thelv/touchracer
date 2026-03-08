package ru.thelv.joy;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.widget.LinearLayout;

public class LayoutCustomDrawOnTop extends LinearLayout
{
    public LayoutCustomDrawOnTop.Draw draw=null;

    public interface Draw
    {
        public abstract void draw(LinearLayout layout, Canvas canvas);
    }

    public LayoutCustomDrawOnTop(Context context) {
        super(context);
        setWillNotDraw(false);
    }

    public LayoutCustomDrawOnTop(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
        // TODO Auto-generated constructor stub
    }

   /* @Override
    protected void onDraw(Canvas canvas)
    {
        if(draw!=null) draw.draw(this, canvas);
        super.onDraw(canvas);
    }*/

    @Override
    protected void dispatchDraw(Canvas canvas) {
        // call block() here if you want to draw behind children
        super.dispatchDraw(canvas);
        if(draw!=null) draw.draw(this, canvas);
        // call block() here if you want to draw over children
    }
}

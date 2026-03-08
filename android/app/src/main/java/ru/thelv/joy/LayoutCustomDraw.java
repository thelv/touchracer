package ru.thelv.joy;

import android.content.Context;
import android.graphics.Canvas;
import android.text.Layout;
import android.util.AttributeSet;
import android.widget.LinearLayout;

public class LayoutCustomDraw extends LinearLayout
{
	public Draw draw=null;
	
	public interface Draw
	{		
		public abstract void draw(LinearLayout layout, Canvas canvas);
	}
	
	public LayoutCustomDraw(Context context) {
		super(context);
		setWillNotDraw(false);	
		// TODO Auto-generated constructor stub
	}

	public LayoutCustomDraw(Context context, AttributeSet attrs) {
		super(context, attrs);
		setWillNotDraw(false);		
		// TODO Auto-generated constructor stub
	}
	
	@Override
	protected void onDraw(Canvas canvas)
	{
		if(draw!=null) draw.draw(this, canvas);
		super.onDraw(canvas);
	}
}

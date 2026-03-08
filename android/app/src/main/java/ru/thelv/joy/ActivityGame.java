package ru.thelv.joy;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
//import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import java.util.Date;

public class ActivityGame extends ActivityDetectAppActivate implements LayoutCustomDraw.Draw, DrawNeeded
{

	public static ActivityGame o=null;
	public static LayoutCustomDraw layoutDraw;
	//private long[] vibratorPattern={ 0, 20, 50 };//20 50
	private boolean wheelLimitIs=false;
	//private Vibrator vibrator;
	private long buttonBackDownTime=0;

	private Paint paintThrottle, paintBreak, paintOverLimit, paintBackground, paintWheelOverLimit;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		o=this;
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
		setContentView(R.layout.activity_game);

		layoutDraw=(LayoutCustomDraw)findViewById(R.id.draw_layout);

		paintThrottle=new Paint();
		paintThrottle.setColor(Color.rgb(51, 170, 0));
		paintThrottle.setStyle(Paint.Style.FILL);

		paintBreak=new Paint();
		paintBreak.setColor(Color.rgb(255, 0, 51));
		paintBreak.setStyle(Paint.Style.FILL);

		paintBackground=new Paint();
		paintBackground.setColor(Color.rgb(17, 17, 51));
		paintBackground.setStyle(Paint.Style.FILL);

		paintOverLimit=new Paint();
		paintOverLimit.setColor(Color.rgb(255, 255/*167*/, 0));
		paintOverLimit.setStyle(Paint.Style.FILL);

		paintWheelOverLimit=new Paint();
		paintWheelOverLimit.setColor(Color.rgb(255, 255, 255));
		paintWheelOverLimit.setStyle(Paint.Style.FILL);

		/*Intent intent = new Intent(this, PreferenceActivity_.class);
        startActivity(intent);*/

		layoutDraw.draw=this;

		connectionOnConnect();

		findViewById(R.id.calibrate_accelerometer).bringToFront();
		findViewById(R.id.calibrate_accelerometer).setOnClickListener(new View.OnClickListener()
		{
			@Override
			public void onClick(View view)
			{
				Intent intent=new Intent(o, ActivityCalibrateAccelerometer.class);
				intent.putExtra("caller", "game");
				startActivity(intent);
				return;
			}
		});

		//vibrator=(Vibrator) this.getSystemService(VIBRATOR_SERVICE);
	}

	@Override
	protected void onPause()
	{
		Pedals.pause();
		Wheel.drawNeeded=null;
		super.onPause();
		if(wheelLimitIs)
		{
			wheelLimitIs=false;
			//vibrator.cancel();
		}
	}

	@Override
	protected void onResume()
	{
		Stat.tick("activity", "game");
		Pedals.resume(this, findViewById(R.id.right_panel), findViewById(R.id.left_panel));//, (Vibrator) this.getSystemService(VIBRATOR_SERVICE));
		Wheel.drawNeeded=this;
		Toast.makeText(this, "For return press back button on your phone.", Toast.LENGTH_SHORT);
		if(Wheel.isGSet)
		{
			findViewById(R.id.calibrate_accelerometer).setVisibility(View.GONE);
		}
		else
		{
			findViewById(R.id.calibrate_accelerometer).setVisibility(View.VISIBLE);
		}
		super.onResume();
	}

	@Override
	public void drawNeeded()
	{
		layoutDraw.invalidate();
	}

	public void draw(LinearLayout layout, Canvas canvas) {
		int w=layout.getWidth();
		int h=layout.getHeight();
		canvas.drawRect(0, 0, w, h, paintBackground);
		if(Pedals.levelPercent>0)
		{
			/*canvas.drawRect(0, h*(1-Pedals.levelPercent), w, h, paintThrottle);
			if(Pedals.levelPercent>1)
			{
				canvas.drawRect(0, 0, w, h*(float)0.3, paintOverLimit);
			}*/
			canvas.drawRect(0, 0, w, h*Pedals.levelPercent, paintThrottle);
			if(Pedals.levelPercent>1)
			{
				canvas.drawRect(0, h*(float)0.70, w, h, paintOverLimit);
			}
			else
			{
				canvas.drawRect(0, h*Pedals.levelPercent, w, h*(Pedals.levelPercent+(float)0.013), paintOverLimit);
			}
		}
		else
		{
			canvas.drawRect(0, 0, w, -h*Pedals.levelPercent, paintBreak);
			if(Pedals.levelPercent<-1)
			{
				canvas.drawRect(0, h*(float)0.70, w, h, paintOverLimit);
			}
			else if(Pedals.levelPercent!=0)
			{
				canvas.drawRect(0, -h*Pedals.levelPercent, w, h*(-Pedals.levelPercent+(float)0.013), paintOverLimit);
			}
			/*canvas.drawRect(0, h*(1+Pedals.levelPercent), w, h, paintBreak);
			if(Pedals.levelPercent<-1)
			{
				canvas.drawRect(0, 0, w, h*(float)0.3, paintOverLimit);
			}*/
		}

		if(Wheel.level==-16384)
		{
			canvas.drawRect(0, 0, w*(float)0.3, h, paintWheelOverLimit);
			if(! wheelLimitIs)
			{
				wheelLimitIs=true;
				//vibrator.vibrate(vibratorPattern, 0);
			}
		}
		else if(Wheel.level==16384)
		{

			canvas.drawRect(w*(float)0.7, 0, w, h, paintWheelOverLimit);
			if(! wheelLimitIs)
			{
				wheelLimitIs=true;
				//vibrator.vibrate(vibratorPattern, 0);
			}
		}
		else if(wheelLimitIs)
		{
			wheelLimitIs=false;
			//vibrator.cancel();
		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
	    if (keyCode == KeyEvent.KEYCODE_BACK) {
			if(buttonBackDownTime==0) buttonBackDownTime=new Date().getTime();
	        return true;
	    }
		else
		{
			if(Pedals.buttonDown(keyCode)) return true;
		}

	    return false;
	}

	@Override
	public boolean onKeyUp(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// your code
			if((new Date().getTime())-buttonBackDownTime>=600 || ! Pedals.buttonBack())
			{
				Intent intent = new Intent(this, ActivityMain.class);
				startActivity(intent);
				finish();
			}
			buttonBackDownTime=0;
			return true;
		}
		else
		{
			if(Pedals.buttonUp(keyCode)) return true;
		}

		return false;
	}

	public void connectionOnConnect()
	{
		((RelativeLayout) this.findViewById(R.id.connection_panel)).setVisibility(Connection.connected ? View.GONE : View.VISIBLE);
	}

	@Override
	public void onBackPressed()
	{
		moveTaskToBack(true);
	}

	/*@Override
	public void onAttachedToWindow() {
		this.getWindow().setType(WindowManager.LayoutParams.TYPE_KEYGUARD);
	//	super.onAttachedToWindow();
	}*/

	public void buttonCalibrate(View view)
	{
		Intent intent=new Intent(this, ActivityCalibrateAccelerometer.class);
		intent.putExtra("caller", "game");
		startActivity(intent);
	}
}

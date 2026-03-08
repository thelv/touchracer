package ru.thelv.joy;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;
import android.widget.Toast;

public class Wheel
{
	public static int level;
	private static int scale=60;
	public static float g, gRevert;
	private static WheelAccelerometer wheelAccelerometer=null;
	private static WheelRotation wheelRotation=null;
	public static DrawNeeded drawNeeded;
	public static boolean isGSet=false;

	public static void setG(float g)
	{
		if(g>0)
		{
			Preferences_.setFloat("accelerometer_calibrate_g", g);
		}
		else
		{
			Preferences_.setFloat("accelerometer_calibrate_g_revert", -g);
		}
	}


	public static void resume()
	{
		scale=Preferences_.getInt("wheel_scale", 75);
		g=Preferences_.getFloat("accelerometer_calibrate_g", (float)0);
		gRevert=Preferences_.getFloat("accelerometer_calibrate_g_revert", (float)0);
		if(gRevert!=0)
		{
			if(g!=0)
			{
				isGSet=true;
			}
		}
		else
		{
			gRevert=(float)9.81;
		}

		if(g==0)
		{
			g=(float)9.81;
		}
		String sensor=Preferences_.getString("wheel_sensor", "accelerometer");
        String screenZeroOrientation=Preferences_.getString("screen_zero_orientation", "auto");
        if(screenZeroOrientation.equals("auto")) screenZeroOrientation=(scale<=180) ? "top" : "body";
		if(sensor.equals("game_rotation_vector"))
		{
			wheelRotation=new WheelRotation(scale, screenZeroOrientation);
			if(wheelRotation.isAvailable) return;

			wheelRotation=null;
			Preferences_.setString("wheel_sensor", "accelerometer");
			Toast.makeText(Main.Vars.applicationContext, "No gyroscopes found on your device.\n Sensor is setted back to\n\"Just an accelerometer\".", Toast.LENGTH_LONG).show();
		}

		wheelAccelerometer=new WheelAccelerometer(scale, screenZeroOrientation);
	}

	public static void pause()
	{
		if(wheelAccelerometer!=null)
		{
			wheelAccelerometer.stop();
			wheelAccelerometer=null;
		}

		if(wheelRotation!=null)
		{
			wheelRotation.stop();
			wheelRotation=null;
		}
	}

	public static void calc(double angle)
	{
		int levelPrev=level;
		level=(int)Math.min(16384, Math.max(-16384, Math.round(angle/Math.PI*180/scale*16384)));
		if(drawNeeded!=null && (levelPrev==16384 || levelPrev==-16384 || level==16384 || level==-16384) && level!=levelPrev) drawNeeded.drawNeeded();
	}
}

class WheelRotation implements SensorEventListener
{
	public boolean isAvailable;
	private float anglePrev=0;
	private boolean anglePrevInited=false;
	private float angleOffset=0;
	private float angleMax=0;
	private float orientationAngles2ZeroPos=0;

	public WheelRotation(float angleMax, String screenZeroOrientation)
	{
		this.angleMax=angleMax;
		anglePrevInited=false;
		angleOffset=0;
        orientationAngles2ZeroPos=screenZeroOrientation.equals("top") ? 0 : (float)Math.PI/(float)2.0;
		Sensor sensor=Main.Vars.sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
		if(sensor==null)
		{
			isAvailable=false;
			return;
		}

		isAvailable=true;
		Main.Vars.sensorManager.registerListener
				(
						this,
						sensor,
						SensorManager.SENSOR_DELAY_FASTEST
				);
	}

	public void stop()
	{
		Main.Vars.sensorManager.unregisterListener(this);
	}

	public void onSensorChanged(SensorEvent event)
	{
		float[] rotationMatrix=new float[16];
		float[] orientationAngles=new float[3];
		SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
		SensorManager.getOrientation(rotationMatrix, orientationAngles);
		/*if(event.values[0]==0)
		{
			int a=0;
		}*/

		float angle=-orientationAngles[1];
		float orientationAngle2=orientationAngles[2]+orientationAngles2ZeroPos;
		if(orientationAngle2>Math.PI/2 || orientationAngle2<-Math.PI/2)
		{
			if(angle>0)
			{
				angle=(float)Math.PI-angle;
			}
			else
			{
				angle=-(float)Math.PI-angle;
			}
		}

		if(anglePrevInited)
		{
			if(angle-anglePrev>4)//3.1416)
			{
				angleOffset-=2*Math.PI;
			}
			else if(angle-anglePrev<-4)//-3.1416)
			{
				angleOffset+=2*Math.PI;
			}
		}
		else
		{
			anglePrevInited=true;
		}

		if(angleMax<=180)
		{
			Wheel.calc(angle);
		}
		else
		{
			Wheel.calc(angle+angleOffset);
		}

		anglePrev=angle;
	}

	public void onAccuracyChanged(Sensor sensor, int accuracy)
	{
		//
	}
}

class WheelAccelerometer implements SensorEventListener
{
	private float anglePrev=0;
	private boolean anglePrevInited=false;
	private float angleOffset=0;
	private float angleMax=0;
	private int screenZeroAxes=0;
	private boolean occasionallyFlipped=false, flippedPrev=false;

	public WheelAccelerometer(float angleMax, String screenZeroOrientation)
	{
		this.angleMax=angleMax;
		anglePrevInited=false;
		angleOffset=0;

		screenZeroAxes=screenZeroOrientation.equals("top") ? 2 : 0;

		Main.Vars.sensorManager.registerListener
				(
						this,
						Main.Vars.sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
						SensorManager.SENSOR_DELAY_FASTEST
				);
	}

	public void stop()
	{
		Main.Vars.sensorManager.unregisterListener(this);
	}

	public void onSensorChanged(SensorEvent event)
	{
		//double a=Math.atan(event.values[1]/Math.sqrt(event.values[0]*event.values[0]+event.values[2]*event.values[2]));
		double a=Math.asin(Math.min(1, Math.max(-1, event.values[1]/(event.values[1]>0 ? Wheel.g : Wheel.gRevert))));
		//Log.d("TESTSETST", Long.toString(Math.round(event.values[1]*100.0/9.81))+' '+Long.toString(Math.round(event.values[0]*100.0/9.81))+' '+Long.toString(Math.round(event.values[2]*100.0/9.81))  );
        /*boolean flipped=(event.values[screenZeroAxes]<0);
        if(flipped!=flippedPrev)
        {
            if(Math.abs(a) % 3.1416<0.524) occasionallyFlipped=!occasionallyFlipped;
        }
        flippedPrev=flipped;*/
		if(event.values[screenZeroAxes]<0)//(flipped!=occasionallyFlipped)
		{
            a=(a>0 ? Math.PI-a : -Math.PI-a);
		}
		/*if(event.values[0]<0)
		{
			Log.d("3333", Float.toString(event.values[0]));
		}*/
		if(anglePrevInited)
		{
			if(a-anglePrev>4)//3.1416)
			{
				angleOffset-=2*Math.PI;
			}
			else if(a-anglePrev<-4)//-3.1416)
			{
				angleOffset+=2*Math.PI;
			}
		}
		else
		{
			anglePrevInited=true;
		}

		if(angleMax<=180)
		{
			Wheel.calc(a);
		}
		else
		{
			Wheel.calc(a+angleOffset);
		}

		anglePrev=(float)a;
		//Log.d("ANGLE", Double.toString(a*180/Math.PI));
	}

	public void onAccuracyChanged(Sensor sensor, int accuracy)
	{
		//
	}
}
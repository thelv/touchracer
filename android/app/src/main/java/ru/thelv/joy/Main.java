package ru.thelv.joy;

import android.app.KeyguardManager;
import android.content.Context;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
//import android.os.Vibrator;

public class Main 
{	

	static final String appVersion="39";
	static boolean activated=false;
	static boolean appInited=false;
	
	static class Vars
	{
		public static SensorManager sensorManager;
		public static Context applicationContext;
		//public static Vibrator vibrator;
	}

	public static void init(Context applicationContext)
	{				
		if(appInited) return;
		appInited=true;
		Vars.applicationContext=applicationContext;
		Vars.sensorManager=(SensorManager) ActivityMain.o.getSystemService(Context.SENSOR_SERVICE);
		//Vars.vibrator=(Vibrator) ActivityMain.o.getSystemService(Main.Vars.applicationContext.VIBRATOR_SERVICE);
		Preferences_.init();
		Stat.init();
		Stat.tick("init", ">>");
		Connection.init();
	}
	
	public static void preferencesApply()
	{
		Wheel.pause();
		Wheel.resume();
		ConnectionWifi.preferencesReload();
	}
	
	public static void applicationOnActivate(boolean activate)
	{
		if(activate)
		{			
			if(! activated)
			{
				KeyguardManager keyguardManager=(KeyguardManager)Vars.applicationContext.getSystemService(Context.KEYGUARD_SERVICE);

				if(keyguardManager.inKeyguardRestrictedInputMode())
				{
					Stat.tick("activate_locked", "<-");
				}
				else
				{
					Stat.tick("activate", ">");
					Connection.resume();
					Wheel.resume();
					activated=true;
				}
			}
		}
		else
		{
			if(activated)
			{
				Stat.tick("deactivate", "<");
				Stat.forceSend();
				Connection.pause();
				Wheel.pause();
				activated=false;
			}
			else
			{
				Stat.tick("deactivate_not_active", "->");
			}
		}
	}	
	
	public static void connectionOnConnect()
	{
		Handler h=new Handler(Looper.getMainLooper());

		h.post(new Runnable()
		{
			public void run()
			{
				ActivityMain.o.connectionStateChange();
				if(ActivityGame.o!=null)
				{
					ActivityGame.o.connectionOnConnect();
				}
			}
		});
	}

	public static void connectionTypeChange(boolean wifi, boolean bluetooth, boolean wifiUsb)
	{
		Connection.typeChange(wifi, bluetooth, wifiUsb);
	}
}

interface DrawNeeded
{
	public abstract void drawNeeded();
}
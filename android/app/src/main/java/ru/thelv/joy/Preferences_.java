package ru.thelv.joy;

import android.R.bool;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.preference.PreferenceManager;

public class Preferences_
{
	public static SharedPreferences o;

	public static void init()
	{
		o=PreferenceManager.getDefaultSharedPreferences(ActivityMain.o);
	}

	public static int getInt(String key, int def)
	{
		return Integer.parseInt(o.getString(key, Integer.toString(def)));
	}

	public static float getFloat(String key, float def)
	{
		return Float.parseFloat(o.getString(key, Float.toString(def)));
	}

	public static void setFloat(String key, float val)
	{
		Preferences_.setString(key, Float.toString(val));
	}

	public static String getString(String key, String def)
	{
		return o.getString(key, def);
	}

	public static boolean setString(String key, String val)
	{
		Editor e=o.edit();
		e.putString(key, val);
		return e.commit();
	}

	public static boolean getBoolean(String key, boolean def)
	{
		return o.getBoolean(key, def);
	}

	public static boolean setBoolean(String key, boolean val)
	{
		Editor e=o.edit();
		e.putBoolean(key, val);
		return e.commit();
	}
}
package ru.thelv.joy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.preference.RingtonePreference;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import java.util.prefs.Preferences;

public class ActivityPreferences extends PreferenceActivity 
{
	private SharedPreferences sharedPreferences;

	public ActivityPreferences()
	{
		//
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);

		if(savedInstanceState!=null)
		{
			Intent intent=new Intent(this, ActivityMain.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
			startActivity(intent);
			finish();
			return;
		}

	    addPreferencesFromResource(R.xml.preferences);
	}
	
	@Override
	protected void onPostCreate(Bundle savedInstanceState)
	{
		super.onPostCreate(savedInstanceState);

        bindPreferenceSummaryToValue(findPreference("wheel_sensor"));
		bindPreferenceSummaryToValue(findPreference("pedals_throttle_scale"));
		bindPreferenceSummaryToValue(findPreference("wheel_scale"));

		bindPreferenceSummaryToValue(findPreference("pedals_action_right_top"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_down"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_left"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_top_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_top_left"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_down_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_down_left"));
		//bindPreferenceSummaryToValue(findPreference("pedals_action_right_click"));
		
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_top"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_down"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_left"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_top_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_top_left"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_down_right"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_left_down_left"));
		//bindPreferenceSummaryToValue(findPreference("pedals_action_left_click"));

		bindPreferenceSummaryToValue(findPreference("pedals_action_left_click"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_right_click"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_volume_up"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_volume_down"));
		bindPreferenceSummaryToValue(findPreference("pedals_action_back"));
		bindPreferenceSummaryToValue(findPreference("pedals_click_timeout"));
		bindPreferenceSummaryToValue(findPreference("pedals_click_swipe_limit"));

		bindPreferenceSummaryToValue(findPreference("wifi_protocol"));
		bindPreferenceSummaryToValue(findPreference("screen_zero_orientation"));

		sharedPreferences=PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

		Preference screenZeroOrientationPreference=findPreference("screen_zero_orientation");
		int wheelScale;
		try
		{
			wheelScale=Integer.parseInt(sharedPreferences.getString("wheel_scale", "0"));
		}
		catch(Exception e)
		{
			wheelScale=0;
		}
		if(sharedPreferences.getString("screen_zero_orientation", "auto").equals("auto"))
		{
			screenZeroOrientationPreference.setSummary
			(
					"Auto ("
					+(wheelScale<=180 ? "screen faces on top" : "screen faces on your body")
					+")"
			);
		};
	}
	
	private static Preference.OnPreferenceChangeListener sBindPreferenceSummaryToValueListener=new Preference.OnPreferenceChangeListener() 
	{
		@Override
		public boolean onPreferenceChange(Preference preference, Object value) {
			String stringValue = value.toString();

			if (preference instanceof ListPreference) 
			{
				// For list preferences, look up the correct display value in
				// the preference's 'entries' list.
				ListPreference listPreference = (ListPreference) preference;
				int index = listPreference.findIndexOfValue(stringValue);

				// Set the summary to reflect the new value.
				preference
						.setSummary(index >= 0 ? listPreference.getEntries()[index]
								: null);

			}
			else 
			{
				// For all other preferences, set the summary to the value's
				// simple string representation.
				preference.setSummary(stringValue);
			}
						
			return true;
		}
	};
	
	private static void bindPreferenceSummaryToValue(Preference preference) {
		// Set the listener to watch for value changes.
		preference
				.setOnPreferenceChangeListener(sBindPreferenceSummaryToValueListener);

		// Trigger the listener immediately with the preference's
		// current value.
		sBindPreferenceSummaryToValueListener.onPreferenceChange(
				preference,
				PreferenceManager.getDefaultSharedPreferences(
						preference.getContext()).getString(preference.getKey(),
						""));
	}		
	
	@Override
	protected void onPause() 
	{
		Main.preferencesApply();
		super.onPause();
	}
	
	@Override
	protected void onResume() 
	{		
		Stat.tick("activity", "pref");	
		Toast.makeText(this, "to return to main page press back button", Toast.LENGTH_SHORT);
		super.onResume();
	}
	
	@Override
	protected void onStart() 
	{		
		super.onStart();
		ActivityDetectAppActivate.start();
	}
	
	@Override
	protected void onStop() 
	{		
		super.onStop();
		ActivityDetectAppActivate.stop();
	}
	
	/*@Override	
	public View onCreateView(String name, Context context, AttributeSet attrs) {
	    View v = super.onCreateView(name, context, attrs);
	    if(v != null) 
	    {	        
	        v.setPadding(0, 0, 0, 0);
	    }
	    return v;
	}*/
}
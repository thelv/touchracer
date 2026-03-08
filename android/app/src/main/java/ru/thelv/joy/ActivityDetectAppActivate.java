package ru.thelv.joy;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityDetectAppActivate extends AppCompatActivity
{

	private static int activityStartedCounter=0;
	
	public ActivityDetectAppActivate() 
	{
		//
	}

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);

		if(! (this instanceof ActivityMain) && savedInstanceState!=null)
		{
			Intent intent=new Intent(this, ActivityMain.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
			startActivity(intent);
			finish();
		}
	}

	@Override
	protected void onStart() {							
		super.onStart();		
		ActivityDetectAppActivate.start();
	}
	
	@Override
	protected void onStop() {		
		super.onStart();
		ActivityDetectAppActivate.stop();
	}
	
	public static void start() {	
		activityStartedCounter++;
		if(activityStartedCounter==1) Main.applicationOnActivate(true);
	}
	
	public static void stop() {
		activityStartedCounter--;
		if(activityStartedCounter==0) Main.applicationOnActivate(false);
	}

}

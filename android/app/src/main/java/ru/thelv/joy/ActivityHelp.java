package ru.thelv.joy;

import android.os.Bundle;
import android.app.Activity;
import android.view.Menu;
import android.webkit.WebView;
import android.widget.LinearLayout;

public class ActivityHelp extends ActivityDetectAppActivate {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_help);
		
		WebView webView=new WebView(this);
		((LinearLayout) this.findViewById(R.id.help_web_view)).addView(webView);
		webView.loadUrl("http://joy.thelv.ru/phone_app/en/help.php?v="+Main.appVersion);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.activity_help, menu);
		return true;
	}
	
	@Override
	protected void onResume() {
		Stat.tick("activity", "help");		
		super.onResume();		
	}
}

package ru.thelv.joy;

import android.Manifest;
import android.app.AlertDialog;
//import android.content.ComponentName;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.net.Uri;
//import android.net.http.SslError;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
//import android.util.TypedValue;
import android.provider.Settings;
//import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
//import android.webkit.SslErrorHandler;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class ActivityMain extends ActivityDetectAppActivate implements LayoutCustomDrawOnTop.Draw, DrawNeeded
{
	final static byte TAB_WIFI=0, TAB_BLUETOOTH=1, TAB_USB=2, TAB_CONNECTED=3;
	public static ActivityMain o;
	private Paint paintThrottle, paintBreak, paintOverLimit, paintBackground, paintWheelOverLimit;
	public static LayoutCustomDrawOnTop layoutDraw;
	private WebView webViewConnected;
	public static int bluetoothDeviceChooseI;
	private static TextView connectionBluetoothConnectionButton, connectionBluetoothConnectingButton;
	private byte tab=0;
	private static ViewFlipper tabsNode;
	private boolean resumed=false;
	private ActivityResultLauncher<String> requestPermissionLauncher;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
       // this.setTitle("Touch Racer PRO");
		super.onCreate(savedInstanceState);
		int screenWidth=((WindowManager)getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getWidth();
		//if(screenWidth>800)
		setContentView(R.layout.activity_main);
		/*else
			setContentView(R.layout.activity_main_small)
		;*/
		o=this;

		Main.init(getApplicationContext());

		layoutDraw=(LayoutCustomDrawOnTop) findViewById(R.id.draw_layout);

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

		layoutDraw.draw=this;

		//int webViewScale=(int)(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 1, getResources().getDisplayMetrics())*100);

		WebViewClient webViewClient=new WebViewClient()
		{
			/*@Override
			public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error)
			{
				handler.proceed(); // Ignore SSL certificate errors
			}*/
			public boolean shouldOverrideUrlLoading(WebView view, String url)
			{
				if(url.startsWith("https://touchracer.com/phone_app/links/"))
				{
					Intent browserIntent=new Intent(Intent.ACTION_VIEW, Uri.parse(url));
					startActivity(browserIntent);
					return true;
				}
				else if(url.equals("action://bluetooth_settings"))
				{
					try
					{
						startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
					}
					catch(Exception e)
					{
						//
					}
					return true;
				}
				else if(url.equals("action://usb_tethering_settings"))
				{
					try
					{
						Intent tetherSettings = new Intent();
						tetherSettings.setClassName("com.android.settings", "com.android.settings.TetherSettings");
						startActivity(tetherSettings);

						/*Intent intent = new Intent();
						intent.setAction(Intent.ACTION_MAIN);
						ComponentName com = new ComponentName("com.android.settings", "com.android.settings.TetherSettings");
						intent.setComponent(com);
						startActivity(intent);*/
						//startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
					}
					catch(Exception e)
					{
						//
					}
					return true;
				}
				else if(url.equals("action://wireless_settings"))
				{
					startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
				}
				return true;
			}
		};

		boolean wwwLoadDisabled=Preferences_.getBoolean("www_load_disabled", false);

		if(! wwwLoadDisabled)
		{
			WebView webView=new WebView(this);
			//webView.setInitialScale(webViewScale);
			((LinearLayout) this.findViewById(R.id.main_waiting_web_view)).addView(webView);
			webView.setWebViewClient(webViewClient);
			webView.loadUrl("https://touchracer.com/phone_app/en/waiting.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			WebView webViewBluetooth=new WebView(this);
			//webViewBluetooth.setInitialScale(webViewScale);
			((LinearLayout) this.findViewById(R.id.main_waiting_bluetooth_web_view)).addView(webViewBluetooth);
			webViewBluetooth.setWebViewClient(webViewClient);
			webViewBluetooth.loadUrl("https://touchracer.com/phone_app/en/waiting_bluetooth.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			WebView webViewUsb=new WebView(this);
			//webViewBluetooth.setInitialScale(webViewScale);
			((LinearLayout) this.findViewById(R.id.main_waiting_usb_web_view)).addView(webViewUsb);
			webViewUsb.setWebViewClient(webViewClient);
			webViewUsb.loadUrl("https://touchracer.com/phone_app/en/waiting_usb.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			webViewConnected=new WebView(this);
			((RelativeLayout) this.findViewById(R.id.main_connected_web_view)).addView(webViewConnected);
			webViewConnected.setWebViewClient(webViewClient);
			webViewConnected.loadUrl("https://touchracer.com/phone_app/en/connected.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			WebView webViewConnectedGears=new WebView(this);
			((RelativeLayout) this.findViewById(R.id.main_connected_gears_web_view)).addView(webViewConnectedGears);
			webViewConnectedGears.getLayoutParams().height=LinearLayout.LayoutParams.MATCH_PARENT;
			webViewConnectedGears.setWebViewClient(webViewClient);
			webViewConnectedGears.loadUrl("https://touchracer.com/phone_app/en/connected_gears.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			WebView webViewConnectedButtons=new WebView(this);
			((RelativeLayout) this.findViewById(R.id.main_connected_buttons_web_view)).addView(webViewConnectedButtons);
			webViewConnectedButtons.setWebViewClient(webViewClient);
			webViewConnectedButtons.loadUrl("https://touchracer.com/phone_app/en/connected_buttons.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);

			//WebView webViewBothConnections=new WebView(this);
			//webViewBothConnections.setInitialScale(webViewScale);
			//((LinearLayout) this.findViewById(R.id.main_both_connections_web_view)).addView(webViewBothConnections);
			//webViewBothConnections.loadUrl("https://touchracer.com/phone_app/en/both_connections.php?v="+Main.appVersion+"&stat_user="+Stat.userToken);
		}

		tabsNode=((ViewFlipper) this.findViewById(R.id.viewFlipper));

		final ViewFlipper connectedTabsNode=((ViewFlipper) this.findViewById(R.id.connected_view_flipper));

		connectionBluetoothConnectionButton=(TextView) findViewById(R.id.connection_bluetooth_connection_button);
		connectionBluetoothConnectingButton=(TextView) findViewById(R.id.connection_bluetooth_connecting_button);

		connectionBluetoothConnectionButton.setOnClickListener(new View.OnClickListener()
		{
			@Override
			public void onClick(View v)
			{
				buttonBluetooth(v);
			}
		});
		connectionBluetoothConnectingButton.setOnClickListener(new View.OnClickListener()
		{
			@Override
			public void onClick(View v)
			{
				buttonBluetooth(v);
			}
		});
		findViewById(R.id.settings_button).setOnClickListener(new View.OnClickListener()
		{
			@Override
			public void onClick(View v)
			{
				buttonSettings(v);
			}
		});
		findViewById(R.id.game_start_button).setOnClickListener(new View.OnClickListener()
		{
			@Override
			public void onClick(View v)
			{
				buttonGameStart(v);
			}
		});



		tab=Connection.typeWifiUsb ? TAB_USB : (Connection.typeBluetooth ? TAB_BLUETOOTH : TAB_WIFI);
		//tabShow();

//		Tabs tabs=new Tabs(getApplicationContext(), new String[]{"Wi-Fi (simple and fast)","Bluetooth (more stable)"}, R.layout.tab, R.drawable.tab_active, (LinearLayout)findViewById(R.id.tabs));
        Tabs tabs=new Tabs(findViewById(R.id.tabs), R.drawable.tab_active);
		tabs.setAction(TAB_WIFI, new Tabs.TabAction()
		{
			@Override
			public void act()
			{
				if(! (Connection.typeWifi && Connection.typeBluetooth))
				{
					Main.connectionTypeChange(true,false, false);
				}
				tab=TAB_WIFI;
				tabShow();
			}
		});
		tabs.setAction(TAB_BLUETOOTH, new Tabs.TabAction()
		{
			@Override
			public void act()
			{
				if(! (Connection.typeWifi && Connection.typeBluetooth))
				{
					Main.connectionTypeChange(false,true, false);
				}
				tab=TAB_BLUETOOTH;
				tabShow();
			}
		});
		tabs.setAction(TAB_USB, new Tabs.TabAction()
		{
			@Override
			public void act()
			{
				if(! (Connection.typeWifi && Connection.typeBluetooth))
				{
					Main.connectionTypeChange(true,false, true);
				}
				tab=TAB_USB;
				tabShow();
			}
		});
		tabs.choose(tab);

        Tabs connectedTabs=new Tabs(findViewById(R.id.connected_tabs), R.drawable.tab_active);
        connectedTabs.setAction(0, new Tabs.TabAction()
        {
            @Override
            public void act()
            {
               connectedTabsNode.setDisplayedChild(0);
            }
        });
        connectedTabs.setAction(1, new Tabs.TabAction()
        {
            @Override
            public void act()
            {
				connectedTabsNode.setDisplayedChild(1);
            }
        });
		connectedTabs.setAction(2, new Tabs.TabAction()
		{
			@Override
			public void act()
			{
				connectedTabsNode.setDisplayedChild(2);
			}
		});
        connectedTabs.choose(0);

		findViewById(R.id.touch_intercept_under_layout).setOnTouchListener(new View.OnTouchListener()
		{
			@Override
			public boolean onTouch(View v, MotionEvent event)
			{
				return true;
			}
		});

		requestPermissionLauncher=registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted ->
		{
			if (isGranted)
			{
				buttonBluetooth(null);
			}
			else
			{
				buttonBluetooth(null);
			}
		});
	}

	@Override
	protected void onPause() {
		//Pedals.pause();
		resumed=false;
		Wheel.drawNeeded=null;
		Pedals.pause();
		super.onPause();
	}

	@Override
	protected void onResume() {
		Stat.tick("activity", "main");
		resumed=true;
		Wheel.drawNeeded=this;
		tabShow();
		super.onResume();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu)
	{
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	public void connectionStateChange()
	{
		tabShow();
	}

	public void tabShow()
	{
		if(! resumed) return;

		if(tab==TAB_WIFI || tab==TAB_USB)
		{
			if(Connection.wifiConnectedIs)
			{
				Pedals.resume(this, (ru.thelv.joy.TouchInterceptLayout) findViewById(R.id.touch_intercept_layout));
			}
			else
			{
				Pedals.pause();
			}
			tabsNode.setDisplayedChild(Connection.wifiConnectedIs ? TAB_CONNECTED : tab);
		}
		else if(tab==TAB_BLUETOOTH)
		{
			if(Connection.bluetoothConnectedIs)
			{
				Pedals.resume(this, (ru.thelv.joy.TouchInterceptLayout) findViewById(R.id.touch_intercept_layout));
			}
			else
			{
				Pedals.pause();
			}
			tabsNode.setDisplayedChild(Connection.bluetoothConnectedIs ? TAB_CONNECTED : tab);
		}
		else
		{
			tabsNode.setDisplayedChild(3);
		}
	}

	public void buttonGameStart(View view)
	{
		Intent intent=new Intent(this, ActivityGame.class);
		startActivity(intent);
	}

	public void buttonSettings(View view)
	{
		Intent intent=new Intent(this, ActivityPreferences.class);
		startActivity(intent);
	}

	public void buttonBluetooth(View view)
	{
		new Thread(new Runnable()
		{
			@Override
			public void run()
			{
				final CharSequence[] devicesNames=ConnectionBluetooth.DeviceChoose.devicesPairedNamesGet();
				if(devicesNames!=null)
				{
					if(devicesNames.length==0)
					{
						new UISync(null)
						{
							@Override
							public void run()
							{
								Toast.makeText(ActivityMain.o, "No paired devices", Toast.LENGTH_LONG).show();
								new Thread(new Runnable()
								{
									@Override
									public void run()
									{
										ConnectionBluetooth.DeviceChoose.cancel();
									}
								}).start();

							}
						};
					}
					else
					{
						bluetoothDeviceChooseI=-1;
						new UISync(null)
						{
							@Override
							public void run()
							{
								AlertDialog.Builder dialogBuilder=new AlertDialog.Builder(ActivityMain.o);
								dialogBuilder.setTitle("Select computer to connect with");
								dialogBuilder.setSingleChoiceItems
										(
												devicesNames,
												-1,
												new DialogInterface.OnClickListener()
												{
													@Override
													public void onClick(DialogInterface dialog, int which)
													{
														bluetoothDeviceChooseI=which;
													}
												}
										);
								dialogBuilder.setPositiveButton("Connect", new DialogInterface.OnClickListener()
								{
									@Override
									public void onClick(DialogInterface dialog, int which)
									{
										if(bluetoothDeviceChooseI >= 0)
										{
											new Thread(new Runnable()
											{
												@Override
												public void run()
												{
													ConnectionBluetooth.DeviceChoose.connect(bluetoothDeviceChooseI);
												}
											}).start();
										}
									}
								});

								dialogBuilder.setOnCancelListener(new DialogInterface.OnCancelListener()
								{
									@Override
									public void onCancel(DialogInterface dialog)
									{
										new Thread(new Runnable()
										{
											@Override
											public void run()
											{
												ConnectionBluetooth.DeviceChoose.cancel();
											}
										}).start();
									}
								});

								AlertDialog dialog=dialogBuilder.create();
								dialog.show();
							}
						};
					}
				}
			}
		}).start();
	}

	@Override
	public void drawNeeded()
	{
		layoutDraw.invalidate();
	}


	public void draw(LinearLayout layout, Canvas canvas)
	{
		int w=layout.getWidth();
		int h=layout.getHeight();

		if(Pedals.levelPercent>0)
		{
			canvas.drawRect(0, 0, w, +h*Pedals.levelPercent, paintThrottle);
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
		}
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// Handle item selection
		switch (item.getItemId())
		{
			case R.id.menu_calibrate_accelerometer:
				Intent intent=new Intent(this, ActivityCalibrateAccelerometer.class);
				intent.putExtra("caller", "main");
				startActivity(intent);
				return true;
			case R.id.menu_settings:
				intent=new Intent(this, ActivityPreferences.class);
				startActivity(intent);
				return true;
			case R.id.menu_help:
				intent=new Intent(this, ActivityHelp.class);
				startActivity(intent);
				return true;
			default:
				return super.onOptionsItemSelected(item);
		}
	}

	public void scrollDown(View v)
	{

		int maxScroll=(int)((webViewConnected.getContentHeight()*webViewConnected.getScale())-webViewConnected.getHeight());
		if(webViewConnected.getScrollY()<maxScroll) webViewConnected.scrollBy(0, 100);
	}

	public void scrollTop(View v)
	{
		if (webViewConnected.getScrollY()>0) webViewConnected.scrollBy(0, -100);
	}

	public static void connectionBluetoothConnectingStart(boolean startOrStop)
	{
		if(startOrStop)
		{
			connectionBluetoothConnectionButton.setVisibility(View.INVISIBLE);
			connectionBluetoothConnectingButton.setVisibility(View.VISIBLE);
		}
		else
		{
			connectionBluetoothConnectingButton.setVisibility(View.INVISIBLE);
			connectionBluetoothConnectionButton.setVisibility(View.VISIBLE);
		}
	}

	public void requestBluetoothPermission()
	{
		new UISync(null)
		{
			@Override
			public void run()
			{
				requestPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT);
			}
		};
	}
}
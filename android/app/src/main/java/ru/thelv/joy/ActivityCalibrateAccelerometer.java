package ru.thelv.joy;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import java.util.Timer;
import java.util.TimerTask;

public class ActivityCalibrateAccelerometer extends ActivityDetectAppActivate
{
    private ActivityCalibrateAccelerometer this_;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        this_=this;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calibrate_accelerometer);
        findViewById(R.id.button).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                calibrate(v);
            }
        });
        findViewById(R.id.button_revert).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                calibrateRevert(v);
            }
        });
    }

    public void calibrate(View view)
    {
        ((TextView)findViewById(R.id.button)).setText("Do not move the device...");
        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                final CalibrateAccelerometer calibrateAccelerometer=new CalibrateAccelerometer();
                final Timer timer=new Timer();
                timer.schedule(new TimerTask()
                {
                    @Override
                    public void run()
                    {
                        timer.cancel();
                        Wheel.setG((float)calibrateAccelerometer.stop());
                        new UISync(null)
                        {
                            @Override
                            public void run()
                            {
                                this_.calibrateRevertShow();
                            }
                        };
                    }
                }, 2000, 2000);
            }
        }).start();
    }

    public void calibrateRevertShow()
    {
        ((ViewFlipper)findViewById(R.id.viewFlipper)).setDisplayedChild(1);
    }

    public void calibrateRevert(View viewy)
    {
        ((TextView)findViewById(R.id.button_revert)).setText("Do not move the device...");
        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                final CalibrateAccelerometer calibrateAccelerometer=new CalibrateAccelerometer();
                final Timer timer=new Timer();
                timer.schedule(new TimerTask()
                {
                    @Override
                    public void run()
                    {
                        timer.cancel();
                        new UISync(null)
                        {
                            @Override
                            public void run()
                            {
                                this_.finish();
                                Wheel.setG((float)calibrateAccelerometer.stop());
                                Intent intent;
                                if(getIntent().getStringExtra("caller").equals("game"))
                                {
                                    intent=new Intent(this_, ActivityGame.class);
                                }
                                else
                                {
                                    intent=new Intent(this_, ActivityMain.class);
                                }
                                startActivity(intent);
                                Wheel.pause();
                                Wheel.resume();
                                Toast.makeText(Main.Vars.applicationContext, "Accelerometer calibrated", Toast.LENGTH_LONG);
                            }
                        };
                    }
                }, 2000, 2000);
            }
        }).start();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event)
    {
        if (keyCode == KeyEvent.KEYCODE_BACK) return true;

        return false;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event)
    {
        if (keyCode == KeyEvent.KEYCODE_BACK)
        {
            Intent intent;
            if(getIntent().getStringExtra("caller").equals("game"))
            {
                intent=new Intent(this_, ActivityGame.class);
            }
            else
            {
                intent=new Intent(this_, ActivityMain.class);
            }
            startActivity(intent);
            finish();
            return true;
        }

        return false;
    }

}

class CalibrateAccelerometer implements SensorEventListener
{
    private double sum=0;
    private int i=0;
    private double avg;

    public CalibrateAccelerometer()
    {
        Main.Vars.sensorManager.registerListener
                (
                        this,
                        Main.Vars.sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                        SensorManager.SENSOR_DELAY_FASTEST
                );
    }

    public double stop()
    {
        Main.Vars.sensorManager.unregisterListener(this);
        return avg;
    }

    public void onSensorChanged(SensorEvent event)
    {
        sum+=event.values[1];
        i++;
        avg=sum/i;
        //Log.d("ANGLE", Double.toString(a*180/Math.PI));
    }

    public void onAccuracyChanged(Sensor sensor, int accuracy)
    {
        //
    }
}
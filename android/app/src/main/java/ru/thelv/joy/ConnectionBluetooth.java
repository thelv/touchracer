package ru.thelv.joy;

import java.nio.ByteBuffer;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.widget.Toast;

import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

public class ConnectionBluetooth
{
    private static String serverAddress;
    private static BluetoothAdapter bluetoothAdapter;
    public static BluetoothSocket socket;
    public static boolean connected=false;
    private static boolean resumed=false;
    private static LockCounter lock=new LockCounter();
    private static int sdkVersion;

    public static void init()
    {
        bluetoothAdapter=BluetoothAdapter.getDefaultAdapter();
        serverAddress=Preferences_.getString("connection_bluetooth_server", "");
        sdkVersion=android.os.Build.VERSION.SDK_INT;
    }

    public static void resume()
    {
        if(resumed) return;
        resumed=true;

        if(serverAddress!="")
        {
            new Thread(new Runnable()
            {
                @Override
                public void run()
                {
                    resume_();
                }
            }).start();
        }
    }

    public static void resume_()
    {
        String error=null;
        boolean permissionsNotGranted=false;

        LockCounter_ lock_;
        synchronized(lock)
        {
            if(connected) return;

            lock_=lock.start();
            viewConnectingStart(true);
        }

        if(! bluetoothAdapter.isEnabled())
        {
            error="Turn on bluetooth";
        }
        else
        {
            if(sdkVersion<=30 || ContextCompat.checkSelfPermission(Main.Vars.applicationContext, Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED)
            {
                try
                {
                    Set<BluetoothDevice> devicesPairedList=bluetoothAdapter.getBondedDevices();
                    for(BluetoothDevice device : devicesPairedList)
                    {
                        if(serverAddress.equals(device.getAddress()))
                        {
                            BluetoothSocket socket=device.createRfcommSocketToServiceRecord(UUID.fromString("9e0f781f-ad33-4f5b-991f-e32e2f2b2cd7"));
                            try
                            {
                                socket.connect();

                                synchronized(lock)
                                {
                                    if(lock_.active())
                                    {
                                        ConnectionBluetooth.socket=socket;
                                        connected=true;
                                    }
                                    else
                                    {
                                        socket.close();
                                        return;
                                    }
                                }
                                ConnectionBluetooth.protocolVersionGet(lock_);
                                return;
                            }
                            catch(Exception e)
                            {
                                error="Bluetooth connection error";
                                break;
                            }
                        }
                    }
                    if(error==null) error="Computer not found in list of paired devices";
                }
                catch(Exception e)
                {
                    error="Turn on bluetooth";
                }
            }
            else
            {
                permissionsNotGranted=true;
            }
        }
        final boolean permissionsNotGranted_=permissionsNotGranted;

        final String error_=error;

        synchronized(lock)
        {
            if(lock_.active())
            {
                viewConnectingStart(false);
                if(permissionsNotGranted_) ActivityMain.o.requestBluetoothPermission();
                new UISync(null)
                {
                    @Override
                    public void run()
                    {
                        if(error_!=null) Toast.makeText(ActivityMain.o, error_, Toast.LENGTH_LONG).show();
                    }
                };
            }
        }
    }

    public static void pause()
    {
        if(! resumed) return;
        resumed=false;

        synchronized(lock)
        {
            lock.start();

            if(connected)
            {
                try
                {
                    socket.close();
                }
                catch(Exception e)
                {
                    //
                }
                Connection.bluetoothConnected(false);
                connected=false;
            }
            viewConnectingStart(false);
            //
        }
    }

    private static void viewConnectingStart(final boolean startOrStop)
    {
        new UISync(null)
        {
            @Override
            public void run()
            {
               ActivityMain.connectionBluetoothConnectingStart(startOrStop);
            }
        };
    }

    public static void send(ByteBuffer message)
    {
        try
        {
            socket.getOutputStream().write(message.array());
        }
        catch(Exception e)
        {
            Stat.tick("connection_bl_send_error");
            try
            {
                socket.close();
            }
            catch(Exception ee)
            {
                //
            }
            connected=false;
            Connection.bluetoothConnected(false);

            if(serverAddress!="")
            {
                new Thread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        resume_();
                    }
                }).start();
            }
        }
    }

    public static void protocolVersionGet(LockCounter_ lock_)
    {
        synchronized(lock)
        {
            if(lock_.active())
            {
                lock_=lock.start();
            }
            else
            {
                return;
            }
        }
        final LockCounter_ lock__=lock_;

        Timer timer=new Timer();
        timer.schedule(new TimerTask()
        {
            @Override
            public void run()
            {
                synchronized(lock)
                {
                    if(lock__.active())
                    {
                        lock.start();
                        protocolVersionGetAfter((short) 0);
                    }
                }
            }
        }, 400);

        short protocolVersion;
        try
        {
            byte[] mes=new byte[2];
            socket.getInputStream().read(mes, 0, 2);
            protocolVersion=(short)(mes[0]*255+mes[1]);
            protocolVersion=(short)Math.min(protocolVersion, Connection.PROTOCOL_VERSION);
            if(protocolVersion>1) Pedals.gearsDelay=1; else Pedals.gearsDelay=4;
        }
        catch(Exception e)
        {
            protocolVersion=0;
        }

        synchronized(lock)
        {
            if(lock_.active())
            {
                lock.start();
                protocolVersionGetAfter(protocolVersion);
                if(protocolVersion!=0)
                {
                    try
                    {
                        socket.getOutputStream().write(Connection.messageStart());
                    }
                    catch(Exception e)
                    {
                        //
                    }
                }
            }
        }
    }

    public static void protocolVersionGetAfter(short protocolVersion)
    {
        Pedals.setProtocolVersion(protocolVersion);
        Connection.setProtocolVersion(protocolVersion);
        Connection.bluetoothConnected(true);
        viewConnectingStart(false);
    }

    static class DeviceChoose
    {
        private static LockCounter_ lock_;
        private static BluetoothDevice[] devicesPaired;
        private static CharSequence[] devicesPairedNames;
        private static int connectingCounter_;

        public static CharSequence[] devicesPairedNamesGet()
        {
            String error=null;
            boolean permissionsNotGranted=false;

            synchronized(lock)
            {
                lock_=lock.start();
                if(connected) return null;
                viewConnectingStart(true);
            }

            if(! bluetoothAdapter.isEnabled())
            {
                error="Turn on bluetooth";
            }
            else
            {
                if(sdkVersion<=30 || ContextCompat.checkSelfPermission(Main.Vars.applicationContext, Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED)
                {
                    try
                    {
                        Set<BluetoothDevice> devicesPairedList=bluetoothAdapter.getBondedDevices();
                        devicesPaired=new BluetoothDevice[devicesPairedList.size()];
                        devicesPairedNames=new CharSequence[devicesPairedList.size()];
                        int i=0;
                        for(BluetoothDevice device : devicesPairedList)
                        {
                            devicesPaired[i]=device;
                            devicesPairedNames[i]=device.getName();
                            if(devicesPairedNames[i]==null) devicesPairedNames[i]="undefined";
                            i++;
                        }
                        return devicesPairedNames;
                    }
                    catch(Exception e)
                    {
                        error="Bluetooth error";
                    }
                }
                else
                {
                    permissionsNotGranted=true;
                }
            }
            final boolean permissionsNotGranted_=permissionsNotGranted;

            final String error_=error;
            synchronized(lock)
            {
                if(lock_.active())
                {
                    viewConnectingStart(false);
                    if(permissionsNotGranted_) ActivityMain.o.requestBluetoothPermission();
                    new UISync(null)
                    {
                        @Override
                        public void run()
                        {
                            if(error_!=null) Toast.makeText(ActivityMain.o, error_, Toast.LENGTH_LONG).show();
                        }
                    };
                }
            }

            return null;
        }

        public static void connect(int i)
        {
            boolean permissionsNotGranted=false;

            if(sdkVersion<=30 || ContextCompat.checkSelfPermission(Main.Vars.applicationContext, Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED)
            {
                try
                {
                    BluetoothDevice device=devicesPaired[i];

                    BluetoothSocket socket=device.createRfcommSocketToServiceRecord(UUID.fromString("9e0f781f-ad33-4f5b-991f-e32e2f2b2cd7"));
                    socket.connect();

                    synchronized(lock)
                    {
                        if(lock_.active())
                        {
                            ConnectionBluetooth.socket=socket;
                            connected=true;

                            serverAddress=device.getAddress();
                            Preferences_.setString("connection_bluetooth_server", serverAddress);
                        }
                        else
                        {
                            socket.close();
                            return;
                        }
                    }
                    ConnectionBluetooth.protocolVersionGet(lock_);
                    return;
                }
                catch(Exception e)
                {
                    //
                }
            }
            else
            {
                permissionsNotGranted=true;
            }
            final boolean permissionsNotGranted_=permissionsNotGranted;

            synchronized(lock)
            {
                if(lock_.active())
                {
                    viewConnectingStart(false);
                    if(permissionsNotGranted_) ActivityMain.o.requestBluetoothPermission();

                    new UISync(null)
                    {
                        @Override
                        public void run()
                        {
                            Toast.makeText(ActivityMain.o, "bluetooth connection error", Toast.LENGTH_LONG).show();
                        }
                    };
                }
            }
        }

        public static void cancel()
        {
            synchronized(lock)
            {
                if(lock_.active())
                {
                    viewConnectingStart(false);
                }
            }
        }
    }
}
package ru.thelv.joy;

import java.nio.ByteBuffer;

public class Connection
{
    public static boolean connected=false;
    public static ThreadTerminateWaitLoop thread;
    public static Thread threadTimer;
    public static boolean threadTimerTerminated=false;
    public static boolean typeBluetooth=false;
    public static boolean typeWifi=false;
    public static boolean typeWifiUsb=false;
    public static short packetId=1;
    private static ByteBuffer message0=ByteBuffer.allocate(33);
    private static ByteBuffer message1=ByteBuffer.allocate(7);
    public static int sendTimePedal=(int)System.currentTimeMillis();
    public static final short PROTOCOL_VERSION=2;
    public static short protocolVersion;
    public static boolean wifiConnectedIs=false, bluetoothConnectedIs=false;

    private static Send send0=new Send()
    {
        @Override
        public void send()
        {
            packetId+=2;

            if(wifiConnectedIs)
            {
                message0.position(18);
                message0.putInt(Wheel.level);
                message0.putInt(-Pedals.level);
                //message0.putShort(packetId);
                //message0.put(Pedals.buttons);
                ConnectionWifi.send(message0);

                if(bluetoothConnectedIs)
                {
                    ConnectionBluetooth.send(message0);
                }
            }
            else
            {
                if(bluetoothConnectedIs)
                {
                    message0.position(18);
                    message0.putInt(Wheel.level);
                    message0.putInt(-Pedals.level);
                    //message0.putShort(packetId);
                    //message0.put(Pedals.buttons);
                    ConnectionBluetooth.send(message0);
                }
            }

            //Pedals buttons cancel
            int i=Connection.packetId & 7;
            if(Pedals.buttonsCancelQueue[i]!=(byte) 0)
            {
                Pedals.buttons=(byte) (Pedals.buttons & ~Pedals.buttonsCancelQueue[i]);
                Pedals.buttonsCancelQueue[i]=0;
            }
        }
    };

    private static Send send1=new Send()
    {
        @Override
        public void send()
        {
            packetId+=2;

            if(wifiConnectedIs)
            {
                message1.position(0);
                if(bluetoothConnectedIs)
                {
                    message1.putShort(packetId);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionBluetooth.send(message1);
                    ConnectionWifi.send(message1);
                }
                else
                {
                    message1.putShort((short)0);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionWifi.send(message1);
                }
            }
            else
            {
                if(bluetoothConnectedIs)
                {
                    message1.position(0);
                    message1.putShort((short)0);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionBluetooth.send(message1);
                }
            }

            //Pedals buttons cancel
            int i=(Connection.packetId & 15) >> 1;
            if(Pedals.buttonsCancelQueue[i]!=(byte) 0)
            {
                Pedals.buttons=(byte) (Pedals.buttons & ~Pedals.buttonsCancelQueue[i]);
                Pedals.buttonsCancelQueue[i]=0;
            }
        }
    };

    private static Send send2=new Send()
    {
        @Override
        public void send()
        {
            packetId+=2;

            if(wifiConnectedIs)
            {
                message1.position(0);
                if(bluetoothConnectedIs)
                {
                    message1.putShort(packetId);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionBluetooth.send(message1);
                    ConnectionWifi.send2(message1);
                }
                else
                {
                    message1.putShort((short)packetId);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionWifi.send2(message1);
                }
            }
            else
            {
                if(bluetoothConnectedIs)
                {
                    message1.position(0);
                    message1.putShort((short)0);
                    message1.putShort((short)(Wheel.level+16384));
                    message1.putShort((short)(-Pedals.level+16384));
                    message1.put(Pedals.buttons);
                    ConnectionBluetooth.send(message1);
                }
            }

            //Pedals buttons cancel
            int i=(Connection.packetId & 15) >> 1;
            if(Pedals.buttonsCancelQueue[i]!=(byte) 0)
            {
                Pedals.buttonsChangeCounter++;
                Pedals.buttons=(byte) (Pedals.buttons & ~Pedals.buttonsCancelQueue[i]);
                Pedals.buttonsCancelQueue[i]=0;
            }
        }
    };

    private static Send send=send1;

    static void init()
    {
        typeBluetooth=Preferences_.getBoolean("connection_type_bluetooth", false);
        typeWifi=Preferences_.getBoolean("connection_type_wifi", true);
        typeWifiUsb=Preferences_.getBoolean("connection_type_wifi_usb", false);

        message0.putInt(29);
        message0.put("ru.thelv.joy".getBytes());
        message0.put((byte) 1);
        message0.put((byte) 1);

        ConnectionWifi.init();
        ConnectionWifi.typeUsb=typeWifiUsb;
        ConnectionBluetooth.init();
    }

    static void resume()
    {
        if(typeWifi)
        {
            ConnectionWifi.resume();
        }
        if(typeBluetooth)
        {
            ConnectionBluetooth.resume();
        }

        thread=new ThreadTerminateWaitLoop(new RunnableTerminateWaitLoop()
        {
            @Override
            public void runWaitLoop()
            {
                send.send();
            }
        });
        thread.start();

        threadTimer=new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                while(! threadTimerTerminated)
                {
                    int d=20-(int)System.currentTimeMillis()+sendTimePedal;
                    if(d>0)
                    {
                        try
                        {
                            Thread.sleep(d);
                        }
                        catch(Exception e)
                        {
                            //
                        }
                    }
                    else
                    {
                        try
                        {
                            synchronized(Connection.thread.runnable.lock)
                            {
                                Connection.thread.runnable.lock.notify();
                            }
                        }
                        catch(Exception e)
                        {
                            //
                        }

                        try
                        {
                            Thread.sleep(20);
                        }
                        catch(Exception e)
                        {
                            //
                        }
                    }
                }

            }
        });
        threadTimerTerminated=false;
        threadTimer.start();
    }

    public static void setProtocolVersion(short version)
    {
        protocolVersion=(short)Math.min(PROTOCOL_VERSION, version);
        switch(version)
        {
            case 1:
                send=send1;
                break;

            case 2:
                send=send2;
                break;

            default:
                send=send0;
        }
    }

    public static byte[] messageStart()
    {
        ByteBuffer mes=ByteBuffer.allocate(18);
        mes.putInt(0);
        mes.put("ru.thelv.joy".getBytes());
        mes.putShort(protocolVersion);
        return  mes.array();
    }

    static void pause()
    {
        thread.terminate();
        thread.unlock();

        threadTimerTerminated=true;

        ConnectionWifi.pause();
        ConnectionBluetooth.pause();
    }

    /*public static void sendUnlock()
    {
        thread.unlock();
    }*/

    static void typeChange(boolean wifi, boolean bluetooth, boolean wifiUsb)
    {
        typeBluetooth=bluetooth;
        typeWifi=wifi;
        if(bluetooth)
        {
            Preferences_.setBoolean("connection_type_bluetooth", true);
            ConnectionBluetooth.resume();
        }
        else
        {
            Preferences_.setBoolean("connection_type_bluetooth", false);
            ConnectionBluetooth.pause();
        }

        if(wifi)
        {
            if(typeWifiUsb!=wifiUsb)
            {
                ConnectionWifi.pause();
            }
            ConnectionWifi.typeUsb=wifiUsb;

            Preferences_.setBoolean("connection_type_wifi", true);
           /* new UISync(null)
            {
                @Override
                public void run()
                {
                    ConnectionWifi.resume();
                }
            };*/
            ConnectionWifi.resume();
        }
        else
        {
            Preferences_.setBoolean("connection_type_wifi", false);
            ConnectionWifi.pause();
        }

        Preferences_.setBoolean("connection_type_wifi_usb", wifiUsb);
        typeWifiUsb=wifiUsb;

        connected=wifiConnectedIs || bluetoothConnectedIs;
        Main.connectionOnConnect();
    }

    static void bluetoothConnected(boolean connected)
    {
        bluetoothConnectedIs=connected;
        Connection.connected=wifiConnectedIs || connected;
        Main.connectionOnConnect();
    }

    static void wifiConnected(boolean connected)
    {
        wifiConnectedIs=connected;
        Connection.connected=connected || bluetoothConnectedIs;
        Main.connectionOnConnect();
    }

    static interface Send
    {
        public void send();
    }
}
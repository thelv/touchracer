package ru.thelv.joy;

import android.app.Application;
import android.widget.Toast;

import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;

public class ConnectionWifi
{
    public static Socket socket=null;
    private static OutputStream socketOutput;
    public static boolean connected=false;
    private static UdpServer udpServer=null;
    private static boolean resumed=false;
    private static int preferencesWifiProtocol=0;
    private static int wifiProtocol=1;
    private static int buttonsChangeCounter=0;
    private static ByteBuffer messageUdp;;
    private static InetAddress serverIp;
    private static int serverPort;
    private static Object connectLock=new Object();
    private static DatagramSocket udpSocket;
    public static boolean typeUsb=false;


    public static void init()
    {
        messageUdp=ByteBuffer.allocate(8);
        messageUdp.put((byte)1);
        preferencesReload();
        try
        {
            udpSocket=new DatagramSocket();
            InetAddress ip=InetAddress.getLocalHost();
        }
        catch(Exception e)
        {
            //
        }
    }

    public static void preferencesReload()
    {
        preferencesWifiProtocol=Preferences_.getInt("wifi_protocol", 1);
        wifiProtocolSet();
    }

    private static void wifiProtocolSet()
    {
        if(Connection.protocolVersion>1) wifiProtocol=preferencesWifiProtocol; else wifiProtocol=1;
    }

    public static void resume()
    {
        if(resumed) return;
        resumed=true;
        Stat.tick("connection_resume");
        udpServer=new UdpServer();
        udpServer.start();
    }

    public static void pause()
    {
        if(! resumed) return;
        resumed=false;
        Stat.tick("connection_pause");
        udpServer.stop_();
        if(connected)
        {
            try
            {
                if(socket!=null) socket.close();
                connected=false;
            }
            catch(Exception e)
            {
                //
            }
        }
        Connection.wifiConnected(false);
    }

    public static void connect(final InetAddress serverIp, final int serverPort, final boolean fromUdp)
    {
        synchronized(connectLock)
        {
            if(connected || ! resumed) return;
            Stat.tick("connection_try");
            try
            {
                socket=new Socket();
                socket.setTcpNoDelay(true);
                socket.connect(new InetSocketAddress(serverIp, serverPort), 1000);
                socketOutput=socket.getOutputStream();
                connected=true;
                byte[] mes=new byte[2];
                socket.setSoTimeout(400);
                try
                {
                    socket.getInputStream().read(mes, 0, 2);
                    short protocolVersion=(short) (mes[0]*255+mes[1]);
                    protocolVersion=(short) Math.min(protocolVersion, Connection.PROTOCOL_VERSION);
                    Pedals.setProtocolVersion(protocolVersion);
                    Connection.setProtocolVersion(protocolVersion);
                    wifiProtocolSet();
                    socketOutput.write(Connection.messageStart());
                    socketOutput.flush();
                }
                catch(Exception e)
                {
                    Connection.setProtocolVersion((short) 0);
                }
                ConnectionWifi.serverIp=serverIp;
                ConnectionWifi.serverPort=serverPort;
                Connection.wifiConnected(true);
                Stat.tick("connection_try_success");
            }
            catch(Exception e)
            {
                if(fromUdp)
                {
                    Stat.tick("connection_try_error");
                    new UISync(null)
                    {
                        @Override
                        public void run()
                        {
                            Toast_.show(Main.Vars.applicationContext, "Your Windows firewall blocks connections to Touch Racer program.\nPlease add an exception (or try to change in Settings \"wi-fi protocol\" to \"TCP only\").");
                        }
                    };
                }
            }
        }
    }

    public static void send(ByteBuffer message)
    {
        try
        {
            socketOutput.write(message.array());
            socketOutput.flush();
        }
        catch(Exception e)
        {
            Stat.tick("connection_send_error");
            try
            {
                socket.close();
            }
            catch(Exception ee)
            {
                //
            }
            connected=false;
            Connection.wifiConnected(false);
        }
    }

    public static void send2(ByteBuffer message)
    {
        try
        {
            if(wifiProtocol==1 || buttonsChangeCounter!=Pedals.buttonsChangeCounter || (byte)Connection.packetId==-127)
            {
                buttonsChangeCounter=Pedals.buttonsChangeCounter;
                socketOutput.write(message.array());
                socketOutput.flush();
            }
            else
            {
                messageUdp.position(1);
                message.position(0);
                messageUdp.put(message);
                //messageUdp.put(message.array(), 0, 7);
                DatagramPacket packet=new DatagramPacket(messageUdp.array(), 8, serverIp, serverPort);
                udpSocket.send(packet);
            }
        }
        catch(Exception e)
        {
            Stat.tick("connection_send_error");
            try
            {
                socket.close();
            }
            catch(Exception ee)
            {
                //
            }
            connected=false;
            Connection.wifiConnected(false);
            new Thread(new Runnable()
            {
                @Override
                public void run()
                {
                    connect(serverIp, serverPort, false);
                }
            }).start();
        }
    }
}

class UdpServer extends Thread
{

    private boolean stoped = false;
    public DatagramSocket socket=null;

    public void run()
    {
        String message;
        byte[] messageBytes=new byte[100];
        DatagramPacket messagePacket=new DatagramPacket(messageBytes, messageBytes.length);
        try
        {
            socket = new DatagramSocket(41503);
            Stat.tick("connection_udp_start");
            while(! stoped)
            {
                socket.setSoTimeout(1);
                try
                {
                    while(true)
                    {
                        socket.receive(messagePacket);
                    }
                }
                catch(SocketTimeoutException e)
                {
                    //
                }
                socket.setSoTimeout(0);
                socket.receive(messagePacket);
                if(! ConnectionWifi.connected)
                {
                    message=new String(messageBytes, 0, messagePacket.getLength());
                    if(message.startsWith("ru.thelv.joy"+(char)1+(char)1))
                    {
                        int serverPort=ByteBuffer.wrap(messageBytes, 14, 4).getInt();
                        InetAddress serverIp=messagePacket.getAddress();
                        byte[] serverIpBytes=serverIp.getAddress();
                        if(! (ConnectionWifi.typeUsb && (serverIpBytes[0]==(byte) 192) && (serverIpBytes[1]==(byte) 168) && (serverIpBytes[2]<=1) && (serverIpBytes[2]>=0)))
                        {
                            ConnectionWifi.connect(serverIp, serverPort, true);
                        }
                    }
                }
            }
        }
        catch (Exception e)
        {
            Stat.tick("connection_udp_error");
        }

        if (socket != null)
        {
            socket.close();
        }
    }

    public void stop_()
    {
        stoped=true;
        if(socket!=null) socket.close();
    }
}
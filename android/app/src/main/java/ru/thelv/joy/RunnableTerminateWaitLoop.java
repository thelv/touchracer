package ru.thelv.joy;

public abstract class RunnableTerminateWaitLoop implements Runnable
{
    protected boolean terminatedNot=true;
    public Object lock=new Object();

    public void terminate()
    {
        terminatedNot=false;
    }

    public void unlock()
    {
        try
        {
            synchronized(lock)
            {
                lock.notify();
            }
        }
        catch(Exception e)
        {
            //
        }
    }

    public void run()
    {
        try
        {
            synchronized(lock)
            {
                while(terminatedNot)
                {
                    lock.wait();
                    runWaitLoop();
                }
            }
        }
        catch(Exception e)
        {
            //
        }
    }

    public abstract void runWaitLoop();
}
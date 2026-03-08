package ru.thelv.joy;

public class ThreadTerminateWaitLoop extends Thread
{
    public RunnableTerminateWaitLoop runnable;

    public ThreadTerminateWaitLoop(RunnableTerminateWaitLoop runnable)
    {
        super(runnable);
        this.runnable=runnable;
    }

    public void terminate()
    {
        runnable.terminate();
    }

    public void unlock()
    {
        runnable.unlock();
    }
}
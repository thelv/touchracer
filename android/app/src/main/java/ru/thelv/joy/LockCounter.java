package ru.thelv.joy;

class LockCounter
{
    int i=0;

    LockCounter()
    {
        //
    }

    LockCounter_ start()
    {
        i++;
        return new LockCounter_(this);
    }
}

class LockCounter_
{
    int i;
    LockCounter parent;

    LockCounter_(LockCounter parent)
    {
        i=parent.i;
        this.parent=parent;
    }

    boolean active()
    {
        return i==parent.i;
    }
}

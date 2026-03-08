package ru.thelv.joy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Tabs
{
    private LayoutInflater layoutInflater;
    private LinearLayout view;
    private Context context;
    public Tab[] tabs;
    private int iActive=0;

    public Tabs(View view, int activeDrawableResource)
    {
        tabs=new Tab[((ViewGroup) view).getChildCount()];
        for(int i=0; i<tabs.length; i++)
        {
            tabs[i]=new Tab(this, activeDrawableResource, i, ((ViewGroup) view).getChildAt(i));
        }
    }

    public void setAction(int i, TabAction action)
    {
        tabs[i].setAction(action);
    }

    public void choose(int i)
    {
        tabs[iActive].deactivate();
        tabs[i].activate();
        iActive=i;
    }

    public class Tab
    {
        public TextView view;
        private TabAction action;
        private int i, activeDrawableResource;

        public Tab(final Tabs tabs, int activeDrawableResource, final int i, View view)
        {
            this.i=i;
            this.activeDrawableResource=activeDrawableResource;
            this.view=(TextView) view;
            view.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    tabs.choose(i);
                }
            });
        }

        public void setAction(TabAction action)
        {
            this.action=action;
        }

        public void activate()
        {
            int pL=view.getPaddingLeft();
            int pT=view.getPaddingTop();
            int pR=view.getPaddingRight();
            int pB=view.getPaddingBottom();
            view.setBackgroundResource(activeDrawableResource);
            view.setPadding(pL, pT, pR, pB);
            if(action!=null) action.act();
        }

        public void deactivate()
        {
            view.setBackgroundResource(0);
        }
    }

    public static abstract class TabAction
    {
        public abstract void act();
    }
}
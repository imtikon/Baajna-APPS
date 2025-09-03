package baajna.scroll.owner.mobioapp.app;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;

import com.google.android.gms.analytics.GoogleAnalytics;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.StandardExceptionParser;
import com.google.android.gms.analytics.Tracker;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Created by Jewel on 1/17/2016.
 */
public class MyApp extends Application {
    private static Context context;
    public static String sDefSystemLanguage;
    private static MyApp mInstance;


    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        sDefSystemLanguage = Locale.getDefault().getLanguage();

        mInstance = this;
        AnalyticsTrackers.initialize(this);
        AnalyticsTrackers.getInstance().get(AnalyticsTrackers.Target.APP);
    }

    public static Context getAppContext() {
        return context;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        sDefSystemLanguage = newConfig.locale.getLanguage();
    }

    public static synchronized MyApp getInstance() {
        return mInstance;
    }

    public synchronized Tracker getGoogleAnalyticsTracker() {
        AnalyticsTrackers analyticsTrackers = AnalyticsTrackers.getInstance();
        return analyticsTrackers.get(AnalyticsTrackers.Target.APP);
    }


    /***
     * Tracking screen view
     *
     * @param screenName screen name to be displayed on GA dashboard
     */
    public void trackScreenView(ArrayList<String> screenName) {
        Tracker t = getGoogleAnalyticsTracker();

        String str=arrayListToString(screenName);
        // Set screen name.
        t.setScreenName(str);

        // Send a screen view.
        t.send(new HitBuilders.ScreenViewBuilder().set("&cd", str).build());

        GoogleAnalytics.getInstance(this).dispatchLocalHits();

    }


    /***
     * Tracking exception
     *
     * @param e exception to be tracked
     */
    public void trackException(Exception e) {
        if (e != null) {
            Tracker t = getGoogleAnalyticsTracker();

            t.send(new HitBuilders.ExceptionBuilder()
                    .setDescription(
                            new StandardExceptionParser(this, null)
                                    .getDescription(Thread.currentThread().getName(), e))
                    .setFatal(false)
                    .build()
            );
        }
    }

    /***
     * Tracking event
     *
     * @param category event category
     * @param action   action of the event
     * @param label    label
     */
    public void trackEvent(ArrayList<String > category,String action, String label) {

        Log.e("STAG","_-- "+category);
        Tracker t = getGoogleAnalyticsTracker();
        String item = arrayListToString(category);

        Log.e("STAG","___________________ - "+item+"  "+action+" "+label);
        // Build and send an Event.
        t.send(new HitBuilders.EventBuilder().setCategory(item).setAction(action).setLabel(label).build());

    }

    private String arrayListToString(ArrayList<String> screenName)
    {
        String totalItem="";
        for(int i=0;i<screenName.size();i++)
        {
            if(i==0)
            {
                totalItem=screenName.get(i);

            }
            else
            {
                totalItem=totalItem+" > "+screenName.get(i);
            }
        }

        return totalItem;

    }
}

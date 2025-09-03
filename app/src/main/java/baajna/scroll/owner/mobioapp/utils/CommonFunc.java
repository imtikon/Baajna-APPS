package baajna.scroll.owner.mobioapp.utils;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.media.RingtoneManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.provider.Settings;
import android.support.v7.app.NotificationCompat;
import android.util.DisplayMetrics;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by Jewel on 1/4/2016.
 */
public class CommonFunc {
    private static DbManager db;
    public static int getPixel(Context context,int pxl){
        float density=context.getResources().getDisplayMetrics().density;

        return (int)(pxl*density);
    }

    public static float getPixels(int dp, Context context){
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        float px = dp * ((float)metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT);
        return px;
    }

    public static float getDp(int px, Context context){
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        float dp = px / ((float)metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT);
        return dp;
    }

    public static boolean isInternetOn(Context context) {

        try {
            ConnectivityManager con = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo wifi, mobile;
            wifi = con.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            mobile = con.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

            if (wifi.isConnectedOrConnecting() || mobile.isConnectedOrConnecting()) {
                return true;
            }


        } catch (Exception e) {
            // TODO: handle exception
        }
        return false;
    }
    // Save the the value in SharedPreferences
    public static void savePref(Context context,String name,String value){
        SharedPreferences sp=context.getSharedPreferences(Globals.APP_NAME,Context.MODE_PRIVATE);
        SharedPreferences.Editor editor=sp.edit();
        editor.putString(name,value);
        editor.commit();
    }
    public static String getPref(Context context,String name){
        SharedPreferences sp=context.getSharedPreferences(Globals.APP_NAME,Context.MODE_PRIVATE);
        return sp.getString(name,"na");
    }



    public static void resetPref(Context context) {
        SharedPreferences pref = context.getSharedPreferences("TVGuide", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.clear();
        editor.apply();
    }

    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }



    public static void showMessage(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }




    public static void sendNotfication(String title,String msg){

        Uri defaultSoundUri= RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Intent intent=new Intent(MyApp.getAppContext(),MainActivity.class);
        PendingIntent pintent= PendingIntent.getActivity(MyApp.getAppContext(), 0, intent, PendingIntent.FLAG_ONE_SHOT);
        Notification notification=new NotificationCompat.Builder(MyApp.getAppContext())
                .setContentTitle(title)
                .setContentText(msg)
                .setContentIntent(pintent)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setSmallIcon(R.drawable.main_myplaylist)
                .build();

        NotificationManager notificationMana= (NotificationManager) MyApp.getAppContext().getSystemService(Context.NOTIFICATION_SERVICE);
        notificationMana.notify(0, notification);
    }

    public static String getCurrentTime(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date());
        return time;
    }

    public static int getLanguage() {

        int language = 0;
        db= DbManager.getInstance();
        language =db.getSettings().getLanguage();
        db.close();
        return language;
    }

}

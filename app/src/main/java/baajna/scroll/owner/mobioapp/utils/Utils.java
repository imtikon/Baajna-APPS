package baajna.scroll.owner.mobioapp.utils;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import java.util.ArrayList;
import java.util.List;

import baajna.scroll.owner.mobioapp.app.MyApp;

/**
 * Created by Jewel on 1/25/2016.
 */
public class Utils {
    public void showPopup(View anchorView,Context context) {

        View popupView = LayoutInflater.from(context).inflate(R.layout.popup_layout, null);

        final PopupWindow popupWindow = new PopupWindow(popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);



        // If the PopupWindow should be focusable
        popupWindow.setFocusable(true);

        // If you need the PopupWindow to dismiss when when touched outside
        popupWindow.setBackgroundDrawable(new ColorDrawable());

        int location[] = new int[2];

        // Get the View's(the one that was clicked in the Fragment) location
        anchorView.getLocationOnScreen(location);

        // Using location, the PopupWindow will be displayed right under anchorView
        popupWindow.showAtLocation(anchorView, Gravity.NO_GRAVITY,
                location[0], location[1] + anchorView.getHeight());

        TextView tvPlayAll= (TextView) popupView.findViewById(R.id.tv_play_all);
        TextView tvAddQueue= (TextView) popupView.findViewById(R.id.tv_add_to_queue);
        TextView tvPlayList= (TextView) popupView.findViewById(R.id.tv_add_to_playlist);
        TextView tvDownload= (TextView) popupView.findViewById(R.id.tv_download);

        tvPlayAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

               

                popupWindow.dismiss();
            }
        });

    }

    public void saveSharedPref(String key, String value){
        SharedPreferences sp= MyApp.getAppContext().getSharedPreferences(Globals.APP_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor=sp.edit();
        editor.putString(key, value);
        editor.commit();
    }
    public String getSharedPref(String key){
        SharedPreferences sp=MyApp.getAppContext().getSharedPreferences(Globals.APP_NAME,Context.MODE_PRIVATE);
        if(!sp.contains(key))
            return "na";
        return sp.getString(key,"na");
    }

    public static String getPhoneGmailAcc() {
        AccountManager accountManager = AccountManager.get(MyApp.getAppContext());
        Account[] accounts = accountManager.getAccountsByType("com.google");
        return accounts.length > 0 ? accounts[0].name.trim().toLowerCase() : "null";

    }
    // get android device id
    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }


   // for google analytics
    public static final List<String > screenNameList = new ArrayList<>();



    public static final List<String > eventList = new ArrayList<>();

    public static List<String> getScreenNameList() {
        return screenNameList;
    }

    public static void setScreenNameList(String item) {

        screenNameList.add(item);
    }

    public static List<String> getEventList() {
        return eventList;
    }

    public static void setEventList(String item) {

        try {
            if (eventList.size() > 1) {
                String str = eventList.get(eventList.size() - 1);

                Log.e("STAG last valure", str);
                Log.e("STAG nes add", item);
                if (item.equals(str)) {

                    return;
                }
            }
        }catch (Exception e)
        {
            Log.e("EXception","_____________"+e);
        }

        eventList.add(item);
    }

    public static void  addScreenViewOnGoogleAnalytics(String pageName)
    {

        screenNameList.add(pageName);
        MyApp.getInstance().trackScreenView((ArrayList<String>) Utils.screenNameList);

        Log.e("screen list","_____________"+screenNameList);
        for (int i = 0; i < Utils.screenNameList.size(); i++) {
            Log.e("screen List item", "_______" + Utils.screenNameList.get(i));
        }
        Log.e("screen", "___________________________________________");
    }




}

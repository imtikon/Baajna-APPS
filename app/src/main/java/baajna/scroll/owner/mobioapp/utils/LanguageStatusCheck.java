package baajna.scroll.owner.mobioapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import baajna.scroll.owner.mobioapp.app.MyApp;

/**
 * Created by monir on 7/14/17.
 */

public class LanguageStatusCheck  {

    public static String MyPREFERENCES = "Baajna";
    private SharedPreferences sharedpreferences;

    public String checkLanguage(Context context)
    {

        sharedpreferences = context.getSharedPreferences(MyPREFERENCES, MyApp.getAppContext().MODE_PRIVATE);
        String sDefSystemLanguage = sharedpreferences.getString("language", "ENG");

        return sDefSystemLanguage;

    }


}

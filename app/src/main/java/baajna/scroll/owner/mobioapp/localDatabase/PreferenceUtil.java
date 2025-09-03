package baajna.scroll.owner.mobioapp.localDatabase;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.app.MyApp;

public class PreferenceUtil {
	private Context mContext;
	private SharedPreferences sharedPreferences;
	private SharedPreferences.Editor spEditor;

	private final String IS_LOGIN = "is_login";
	public final String IS_LOADING="is_loading";

	public PreferenceUtil(){
		sharedPreferences = PreferenceManager.getDefaultSharedPreferences(MyApp.getAppContext());
	}
	public PreferenceUtil(Context mContext) {
		super();
		this.mContext = mContext;
		sharedPreferences = PreferenceManager.getDefaultSharedPreferences(mContext);
	}

	public boolean isLogin() {
		return sharedPreferences.getBoolean(IS_LOGIN, false);
	}

	public boolean isLoading(){
		return sharedPreferences.getBoolean(IS_LOADING,false);
	}

	public boolean setLoginStatus(boolean login) {
		spEditor = sharedPreferences.edit();
		spEditor.putBoolean(IS_LOGIN, login);
		spEditor.commit();
		return login;
	}

	public boolean setLoadingStatus(boolean loading) {
		spEditor = sharedPreferences.edit();
		spEditor.putBoolean(IS_LOADING, loading);
		spEditor.commit();
		return loading;
	}

	public static void savePref(String name, String value) {
		SharedPreferences pref = MyApp.getAppContext().getSharedPreferences(Globals.APP_NAME, Context.MODE_PRIVATE);
		SharedPreferences.Editor editor = pref.edit();
		editor.putString(name, value);
		editor.apply();
	}

	// get data from shared preference
	public static String getPref(String name, String defaultValue) {
		SharedPreferences pref = MyApp.getAppContext().getSharedPreferences(Globals.APP_NAME, Context.MODE_PRIVATE);
		return pref.getString(name, defaultValue);
	}
}
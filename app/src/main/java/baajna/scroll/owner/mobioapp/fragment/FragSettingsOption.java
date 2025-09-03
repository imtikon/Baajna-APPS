package baajna.scroll.owner.mobioapp.fragment;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.Fragment;
import android.support.v7.widget.SearchView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import java.util.ArrayList;
import java.util.Locale;

import baajna.scroll.owner.mobioapp.activity.Credits;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.OpenWebLinks;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by sajal on 7/21/2016.
 */
public class FragSettingsOption extends Fragment {

    public static String LOCALE_BANGLA = "bn";
    public static String LOCALE_ENGLISH = "en";
    public static String MyPREFERENCES = "Baajna";
    public static String sDefSystemLanguage;
    Button btnBangla;
    Button btnEnglish;
    LinearLayout layContact, layHelp, layRate, layTerms, layCredits;
    Configuration config;
    View v;
    private SharedPreferences sharedpreferences;
    private SharedPreferences.Editor editor;
    private Locale mLocale;

    public static FragSettingsOption getInstance() {
        FragSettingsOption fragSettingsOption = new FragSettingsOption();
        return fragSettingsOption;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.lay_settings_option, container, false);
        setHasOptionsMenu(true);

        layContact = (LinearLayout) v.findViewById(R.id.lay_contact);
        layHelp = (LinearLayout) v.findViewById(R.id.lay_help);
        layRate = (LinearLayout) v.findViewById(R.id.lay_rate);
        layTerms = (LinearLayout) v.findViewById(R.id.lay_terms);
        layCredits = (LinearLayout) v.findViewById(R.id.lay_credits);

        btnBangla = (Button) v.findViewById(R.id.btnBangla);
        btnEnglish = (Button) v.findViewById(R.id.btnEnglish);

        sharedpreferences = this.getActivity().getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);

        btnBangla.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.LANGUAGE, Globals.BANGLA);
                //isBan=true;
                sDefSystemLanguage = Locale.getDefault().getLanguage();
                Log.e("LANGUAGE", ":" + sDefSystemLanguage);
                mLocale = new Locale(LOCALE_BANGLA);
                Locale.setDefault(mLocale);
                config = new Configuration();
                config.locale = mLocale;


                editor = sharedpreferences.edit();
                editor.putString("language", "BN");
                editor.commit();

                //getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
                //getActivity().getBaseContext().getResources().updateConfiguration(config,getContext().getResources().getDisplayMetrics());
                MyApp.getAppContext().getResources().updateConfiguration(config, MyApp.getAppContext().getResources().getDisplayMetrics());
                getFragmentManager().beginTransaction().detach(FragSettingsOption.this).attach(FragSettingsOption.this)
                        .commit();
                //isBan=true;
                MainActivity.instance.updateMenu();
                //MainActivity.instance.updateActionBar();
                MainActivity.instance.PrepareBottomPlayerUpdate();
                //getActivity().finish();
                //getActivity().recreate();
                new Handler().post(new Runnable() {

                    @Override
                    public void run() {
                        Intent intent = getActivity().getIntent();
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        getActivity().overridePendingTransition(0, 0);
                        getActivity().finish();

                        getActivity().overridePendingTransition(0, 0);
                        startActivity(intent);
                    }
                });


            }

        });

        btnEnglish.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.LANGUAGE, Globals.ENGLISH);

                //isBan=false;
                sDefSystemLanguage = Locale.getDefault().getLanguage();
                Log.e("LANGUAGE", ":" + sDefSystemLanguage);
                mLocale = new Locale(LOCALE_ENGLISH);
                Locale.setDefault(mLocale);
                config = new Configuration();
                config.locale = mLocale;

                editor = sharedpreferences.edit();
                editor.putString("language", "ENG");
                editor.commit();
                //getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
                MyApp.getAppContext().getResources().updateConfiguration(config, MyApp.getAppContext().getResources().getDisplayMetrics());
                //getActivity().getBaseContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
                //MyApp.getAppContext().getResources().updateConfiguration(config, MyApp.getAppContext().getResources().getDisplayMetrics());
                getFragmentManager().beginTransaction().detach(FragSettingsOption.this).attach(FragSettingsOption.this)
                        .commit();
                //isBan=false;
                MainActivity.instance.updateMenu();
                //MainActivity.instance.updateActionBar();
                MainActivity.instance.PrepareBottomPlayerUpdate();
                //getActivity().recreate();
                new Handler().post(new Runnable() {

                    @Override
                    public void run() {
                        Intent intent = getActivity().getIntent();
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        getActivity().overridePendingTransition(0, 0);
                        getActivity().finish();

                        getActivity().overridePendingTransition(0, 0);
                        startActivity(intent);
                    }
                });

            }
        });
        //v.invalidate();
        layContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.CONTACT_US, Globals.ACTION);

                Intent intent = new Intent(getContext(), OpenWebLinks.class);
                intent.putExtra("web_url", "http://ideas.mobioapp.com/");
                startActivity(intent);
            }
        });

        layRate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.RATE_ON_GOOGLE, Globals.ACTION);
                Intent intent = new Intent(getContext(), OpenWebLinks.class);
                intent.putExtra("web_url", "https://play.google.com//store/apps/details?id=com.mobioapp.baajna");
                startActivity(intent);
            }
        });

        layCredits.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.CREDITS, Globals.ACTION);

                Intent intent = new Intent(getActivity(), Credits.class);
                startActivity(intent);
            }
        });

        return v;
    }


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);

        menu.clear();

        getActivity().getMenuInflater().inflate(R.menu.menu_main, menu);
        SearchManager searchManager = (SearchManager) getActivity().getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.menu_search).getActionView();
        searchView.setSearchableInfo(searchManager.getSearchableInfo(getActivity().getComponentName()));
        searchView.setOnQueryTextFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {

                if (hasFocus) {
                    ((MainActivity) getActivity()).replaceFrag(FragSearch.getInstance(), getContext().getResources().getString(R.string.drawer_search));
                    /*Intent i= new Intent(getContext(),SearchActivity.class);
                    startActivity(i);*/
                }
            }
        });
        //return true;
        super.onCreateOptionsMenu(menu, inflater);


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {


        switch (item.getItemId()) {


            case android.R.id.home:

                startActivity(new Intent(getActivity(), MainActivity.class));
                getActivity().finish();


                return true;


            case R.id.action_end_page:


                return true;

            default:

                return super.onOptionsItemSelected(item);

        }

    }


}

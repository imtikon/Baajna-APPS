package baajna.scroll.owner.mobioapp.activity;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.support.design.widget.NavigationView;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.util.Util;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.datamodel.MoSongCount;
import baajna.scroll.owner.mobioapp.fragment.FragAlbum;
import baajna.scroll.owner.mobioapp.fragment.FragArtist;
import baajna.scroll.owner.mobioapp.fragment.FragDownload;
import baajna.scroll.owner.mobioapp.fragment.FragHomePage;
import baajna.scroll.owner.mobioapp.fragment.FragMusicPlayer;
import baajna.scroll.owner.mobioapp.fragment.FragMyPlaylist;
import baajna.scroll.owner.mobioapp.fragment.FragNewRelease;
import baajna.scroll.owner.mobioapp.fragment.FragSearch;
import baajna.scroll.owner.mobioapp.fragment.FragSettingsOption;
import baajna.scroll.owner.mobioapp.interfaces.OnUpdateUI;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.MyOnlineTask;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.NameValuePair;


public class MainActivity extends AppCompatActivity implements MyOnlineTask.OnLoadingOnline, NavigationView.OnNavigationItemSelectedListener {


    public static SlidingUpPanelLayout mLayout;
    public static MainActivity instance;
    public static String MyPREFERENCES = "Baajna";
    public static String sDefSystemLanguage;
    public static String LOCALE_BANGLA = "bn";
    public static String LOCALE_ENGLISH = "en";
    public static int firstTimeLoaderInPlayerBottom = 0;
    public ActionBar actionBar;
    public MusicService musicService;
    String latestVersion = "";
    String appVersionName = "";
    String latest_version_link = "";
    Configuration config;
    private AlertDialog alertDialog;
    private ImageView imageView_SongBar, imgEdit;
    private TextView tvSongTitle, tvSongAlbum;
    private Button btnSave, songbarPlayButton, btnCancel;
    private Activity activity;
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private FragmentManager fm;
    private ArrayList<String> titles;
    private NavigationView navigationView;
    private String title, album, imageSong;
    private OnUpdateUI onUpdateUI;
    private MoSong runningSong;
    private int runningSongID;
    private MyOnlineTask myTask;
    private Context context;
    private boolean isBan, isSlide;
    private Locale currentLocale;
    private int itemValue;
    private String fragmentFlag;
    private String activeFragmentName;
    private boolean loadFragment = false;
    private Fragment fragment = null;
    private SharedPreferences sharedpreferences;
    private Locale mLocale;
    private boolean songbarPlayBtnFlag = false;
    private String lastSongPos,lastId;
    private boolean flag=false;
    public boolean imgEditTag=false;
    //private String mnuHome, mnuMyPlayList, mnuArtists, mnuAlbums, mnuMyDownloads, mnuSearch, mnuSettings;
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            musicService = ((MusicService.MyBinder) service).getService();
            DbManager mydb = new DbManager(MainActivity.this);
            musicService.setSongList(mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING));
            mydb.close();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        CheckVersion();
        languageStatusCheck();
        init();
        //isLogged();
        isStoragePermissionGranted();

        isSlide = false;
        //callOnline();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (new PreferenceUtil(context).isLogin() == true) {
            navigationView.getMenu().findItem(R.id.d_menu_login).setVisible(false);
            navigationView.getMenu().findItem(R.id.d_menu_logout).setVisible(true);


        } else if (new PreferenceUtil(context).isLogin() == false) {
            new PreferenceUtil(context).setLoginStatus(false);
            navigationView.getMenu().findItem(R.id.d_menu_login).setVisible(true);
            navigationView.getMenu().findItem(R.id.d_menu_logout).setVisible(false);

            //finish();
        } else {

        }

        startMusicService();


    }


    @Override
    public void afterLoadingOnlineData(boolean result, String json_data) {
        if (result) {
            saveVersion(json_data);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        unbindService(serviceConnection);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Intent intent = new Intent(context, MusicService.class);
        //intent.setAction(MusicService.STARTFOREGROUND_ACTION);
        startService(intent);
    }

    public void languageStatusCheck() {
        sharedpreferences = getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);
        String language = sharedpreferences.getString("language", "ENG");


        if (language.equals("ENG") && language != null) {
            mLocale = new Locale(LOCALE_ENGLISH);
        } else if (language.equals("BN") && language != null) {
            mLocale = new Locale(LOCALE_BANGLA);
        }
        Locale.setDefault(mLocale);
        config = new Configuration();
        config.locale = mLocale;
        MyApp.getAppContext().getResources().updateConfiguration(config, MyApp.getAppContext().getResources().getDisplayMetrics());

        //MainActivity.instance.updateMenu();
        //MainActivity.instance.updateActionBar();
        //MainActivity.instance.PrepareBottomPlayerUpdate();
        //getActivity().setTitle(R.string.drawer_home);
    }

    private void init() {

        context = this;
        activity = this;
        instance = this;
        syncSongInfo();
        fm = getSupportFragmentManager();


        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
        //getSupportActionBar().setTitle(R.string.drawer_home);


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar = getSupportActionBar();

        navigationView = (NavigationView) findViewById(R.id.navigationView);
        drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        //isBan = CommonFunc.getLanguage() == 1 ? true : false;


        //navigationView.setNavigationItemSelectedListener(this);

        alertDialog = new AlertDialog.Builder(activity).create();
        imageView_SongBar = (ImageView) findViewById(R.id.img_songbar_albumArt);
        tvSongTitle = (TextView) findViewById(R.id.tv_songbar_title);
        tvSongAlbum = (TextView) findViewById(R.id.tv_songbar_album);
        imgEdit = (ImageView) findViewById(R.id.img_edit);


        songbarPlayButton = (Button) findViewById(R.id.button_playpause);
        btnSave = (Button) findViewById(R.id.btn_save);
        btnCancel = (Button) findViewById(R.id.btn_cancel);
        mLayout = (SlidingUpPanelLayout) findViewById(R.id.sliding_layout);
        mLayout.setDragView(R.id.dragView);


        updateMenu();
        PrepareBottomPlayerUpdate();


        if (titles == null)
            titles = new ArrayList<>();

        fragmentFlag = getResources().getString(R.string.drawer_home);
        activeFragmentName="FragHomePage";


                // Close Drawer then load data for this method used
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(View drawerView) {

            }

            @Override
            public void onDrawerClosed(View drawerView) {

                if (loadFragment) {
                    Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.container);
                    Log.e("Class","_________________________"+currentFragment);

                    String Current = currentFragment.toString();
                    String className = Current.substring(0, Current.indexOf("{"));
                    Log.e("Class Name" , "==="+ className);
                    Log.e("Class Name new" , "==="+ activeFragmentName);
                    if(!className.equals(activeFragmentName)) {
                        replaceFrag(fragment, fragmentFlag);
                        loadFragment = false;

                        //for google analytics
                        Utils.eventList.clear();
                        Utils.setEventList(Globals.HOME);
                        Utils.setEventList(Globals.MENU+"-"+fragmentFlag);
                    }
                }
            }


            @Override
            public void onDrawerStateChanged(int newState) {

            }
        });


        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                menuItem.setChecked(true);
                drawerLayout.closeDrawers();

                switch (menuItem.getItemId()) {

                    case R.id.d_menu_home:

                        //if (fragmentFlag.equals(getResources().getString(R.string.drawer_home))) {
                        fragmentFlag = getResources().getString(R.string.drawer_home);
                        loadFragment = true;
                        fragment = FragHomePage.getInstance();
                        activeFragmentName="FragHomePage";
                        //}
                        //menuItem.setTitle(R.string.drawer_home);
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_home));
                        //itemValue= R.id.d_menu_home;
//                        replaceFrag(FragHomePage.getInstance(), getResources().getString(R.string.drawer_home));
//                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_home));
                        break;

                    case R.id.d_menu_donwload:


                        //if (fragmentFlag.equals(getResources().getString(R.string.drawer_my_downloads))) {
                        fragmentFlag = getResources().getString(R.string.drawer_my_downloads);
                        loadFragment = true;
                        fragment = FragDownload.getInstance();
                        activeFragmentName="FragDownload";
                        //}
                        //menuItem.setTitle(R.string.drawer_my_downloads);
//                        replaceFrag(FragDownload.getInstance(), getResources().getString(R.string.drawer_my_downloads));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_my_downloads));
                        break;

                    case R.id.d_menu_new_release:
                        //  if (fragmentFlag.equals(getResources().getString(R.string.drawer_new_release))) {
                        fragmentFlag = getResources().getString(R.string.drawer_new_release);
                        loadFragment = true;
                        fragment = FragNewRelease.getInstance();
                        activeFragmentName="FragNewRelease";
                        //}
                        //menuItem.setTitle(R.string.drawer_new_release);
//                        replaceFrag(new FragNewRelease(), getResources().getString(R.string.drawer_new_release));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_new_release));
                        break;

                    case R.id.d_menu_album:

                        //if (fragmentFlag.equals(getResources().getString(R.string.drawer_albums))) {
                        fragmentFlag = getResources().getString(R.string.drawer_albums);
                        loadFragment = true;
                        fragment = FragAlbum.getInstance();
                        activeFragmentName="FragAlbum";
                        //  }
                        //menuItem.setTitle(R.string.drawer_albums);
//                        replaceFrag(new FragAlbum(), getResources().getString(R.string.drawer_albums));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_albums));
                        break;

                    case R.id.d_menu_artist:

                        // if (fragmentFlag.equals(getResources().getString(R.string.drawer_artists))) {
                        fragmentFlag = getResources().getString(R.string.drawer_artists);
                        loadFragment = true;
                        fragment = FragArtist.getInstance();
                        activeFragmentName="FragArtist";
                        // }
                        //menuItem.setTitle(R.string.drawer_artists);
//                        replaceFrag(new FragArtist(), getResources().getString(R.string.drawer_artists));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_artists));
                        break;

                    case R.id.d_menu_playlist:
                        //if (fragmentFlag.equals(getResources().getString(R.string.drawer_my_playlist))) {
                        fragmentFlag = getResources().getString(R.string.drawer_my_playlist);
                        loadFragment = true;
                        fragment = FragMyPlaylist.getInstance();
                        activeFragmentName="FragMyPlaylist";
                        //}
                        //menuItem.setTitle(R.string.drawer_my_playlist);
//                        replaceFrag(new FragMyPlaylist(), getResources().getString(R.string.drawer_my_playlist));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_my_playlist));
                        break;

                    case R.id.d_menu_search:
                        // if (fragmentFlag.equals(getResources().getString(R.string.drawer_search))) {
                        fragmentFlag = getResources().getString(R.string.drawer_search);
                        loadFragment = true;
                        fragment = FragSearch.getInstance();
                        activeFragmentName="FragSearch";
                        // }
                        //menuItem.setTitle(R.string.drawer_search);
//                        replaceFrag(new FragSearch(), getResources().getString(R.string.drawer_search));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_search));
                        break;

                    case R.id.d_menu_setting:
                        // if (fragmentFlag.equals(getResources().getString(R.string.drawer_settings))) {
                        fragmentFlag = getResources().getString(R.string.drawer_settings);
                        loadFragment = true;
                        fragment = FragSettingsOption.getInstance();
                        activeFragmentName="FragSettingsOption";
                        // }
                        //menuItem.setTitle(R.string.drawer_settings);
//                        replaceFrag(new FragSettingsOption(), getResources().getString(R.string.drawer_settings));
                        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_settings));
                        break;

                    case R.id.d_menu_login:
                        startActivity(new Intent(MainActivity.this, LoginActivity.class).putExtra("isMenu", true));
                        //replaceFrag(new FragLogin(), getResources().getString(R.string.drawer_login));
                        //getSupportActionBar().setTitle(getResources().getString(R.string.drawer_login));
                        Utils.setEventList(Globals.MENU+"-"+Globals.SIGNIN_ACTIVITY);

                        break;
                    case R.id.d_menu_logout:
                        startActivity(new Intent(MainActivity.this, LoginActivity.class).putExtra("isMenu", false));
                        new PreferenceUtil(context).setLoginStatus(false);
                        //replaceFrag(new FragLogin(), getResources().getString(R.string.drawer_login));
                        //getSupportActionBar().setTitle(getResources().getString(R.string.drawer_login));

                        Utils.setEventList(Globals.MENU+"-"+Globals.SIGNIN_ACTIVITY);

                        break;
                }


                // Newly Added for close SlidingUpPanelLayout
                if (mLayout != null && (mLayout.getPanelState() == SlidingUpPanelLayout.PanelState.EXPANDED || mLayout.getPanelState() == SlidingUpPanelLayout.PanelState.ANCHORED)) {
                    mLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
                }
                return true;
            }
        });


        mLayout.setPanelSlideListener(new SlidingUpPanelLayout.PanelSlideListener() {
            @Override
            public void onPanelSlide(View panel, float slideOffset) {
                isSlide = true;
            }

            @Override
            public void onPanelCollapsed(View panel) {
                imgEditTag=false;

                if (imgEdit.getVisibility() != View.VISIBLE) {

                    imgEdit.setVisibility(View.GONE);
                }

                imgEdit.setVisibility(View.GONE);
                btnSave.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);

                if (MusicService.playerState == MusicService.STATE_NOT_READY) {
                   // songbarPlayButton.setBackgroundResource(R.drawable.loading);
                    songbarPlayButton.setVisibility(View.VISIBLE);
                    songbarPlayButton.setEnabled(false);
                    //FragMusicPlayer.adapter.setSongs(FragMusicPlayer.songList,false);
                } else {

                    songbarPlayButton.setEnabled(true);
                    songbarPlayButton.setVisibility(View.VISIBLE);
                }

                //for google analytics
                if(Utils.eventList.size()>0) {
                    if(Utils.eventList.get(Utils.eventList.size()-1).equals(Globals.MUSIC_PLAYER))
                    {
                        Utils.eventList.remove(Utils.eventList.size()-1);
                        Log.e("STAG BackPress","_____________-"+"onBackPressed is on onPanelCollapsed");
                    }


                }

            }

            @Override
            public void onPanelExpanded(View panel) {


                // for google analytics
                Utils.addScreenViewOnGoogleAnalytics(Globals.MUSIC_PLAYER);
                Utils.setEventList(Globals.MUSIC_PLAYER);

                FragMusicPlayer.instance.editMode=false;

                songbarPlayButton.clearAnimation();
                songbarPlayButton.setVisibility(View.GONE);
                FragMusicPlayer.adapter.isEditable(false);
                if (btnSave.getVisibility() != View.VISIBLE) {
                    imgEdit.setVisibility(View.VISIBLE);
                    imgEditTag=true;
                   // Log.e("MusicPlayerExpanded", "false");
                } else {
                    imgEdit.setVisibility(View.GONE);
                    imgEditTag=false;
                    FragMusicPlayer.adapter.setSongs(FragMusicPlayer.songList, true);

                }

                if (onUpdateUI != null) {
                    onUpdateUI.updateUI(imgEdit, btnSave, btnCancel);
                }
            }

            @Override
            public void onPanelAnchored(View panel) {

            }

            @Override
            public void onPanelHidden(View panel) {

            }

        });
        getDBData();

        prepareBottomPlayer(runningSong);

        songbarPlayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getDBData();
               // Log.e("last Song pos",""+lastSongPos);
              //  Log.e("last Song id",""+lastId);

                if(!lastSongPos.equals("na") || (!lastId.equals("na")))
                {
                    initialLoadingImage();
                    Intent intent = new Intent(context, MusicService.class);
                    intent.setAction(MusicService.PLAY_ACTION);
                    startService(intent);
                }
                else
                {
                    customToast(getString(R.string.songbar_songtitle));
                }

            }
        });

        replaceFrag(FragHomePage.getInstance(), getResources().getString(R.string.drawer_home));
    }


    public void updateMenu() {
        Menu menu = navigationView.getMenu();
        MenuItem menu_home = menu.findItem(R.id.d_menu_home);
        menu_home.setTitle(getResources().getString(R.string.drawer_home));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_home));


        MenuItem menu_myplaylist = menu.findItem(R.id.d_menu_playlist);
        menu_myplaylist.setTitle(getResources().getString(R.string.drawer_my_playlist));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_my_playlist));

        MenuItem menu_artists = menu.findItem(R.id.d_menu_artist);
        menu_artists.setTitle(getResources().getString(R.string.drawer_artists));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_artists));

        MenuItem menu_albums = menu.findItem(R.id.d_menu_album);
        menu_albums.setTitle(getResources().getString(R.string.drawer_albums));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_albums));

        MenuItem menu_newrelease = menu.findItem(R.id.d_menu_new_release);
        menu_newrelease.setTitle(getResources().getString(R.string.drawer_new_release));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_new_release));

        MenuItem menu_downloads = menu.findItem(R.id.d_menu_donwload);
        menu_downloads.setTitle(getResources().getString(R.string.drawer_my_downloads));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_my_downloads));

        MenuItem menu_search = menu.findItem(R.id.d_menu_search);
        menu_search.setTitle(getResources().getString(R.string.drawer_search));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_search));

        MenuItem menu_settings = menu.findItem(R.id.d_menu_setting);
        menu_settings.setTitle(getResources().getString(R.string.drawer_settings));
        getSupportActionBar().setTitle(getResources().getString(R.string.drawer_settings));

        MenuItem menu_login = menu.findItem(R.id.d_menu_login);
        menu_login.setTitle(getResources().getString(R.string.drawer_login));

        MenuItem menu_logout = menu.findItem(R.id.d_menu_logout);
        menu_logout.setTitle(getResources().getString(R.string.drawer_logout));
        //getSupportActionBar().setTitle(getResources().getString(R.string.drawer_login));

    }


    public void setOnUpdateUI(OnUpdateUI onUpdateUI) {
        this.onUpdateUI = onUpdateUI;
    }


    @Override
    public void onBackPressed() {

//        Log.e("BackPressed",getSupportFragmentManager().getBackStackEntryCount()+"");

        //Toast.makeText(this, "Back Press Value  "+fm.getBackStackEntryCount(), Toast.LENGTH_SHORT).show();
        Log.e("Screen BackPress","____________________"+fm.getBackStackEntryCount()+"");

       if(fm.getBackStackEntryCount()>1)
       {
           if(Utils.screenNameList.size()>0) {
               Utils.screenNameList.remove(Utils.screenNameList.size() - 1);
           }
           if(Utils.eventList.size()>0) {
                Utils.eventList.remove(Utils.eventList.size()-1);
               Log.e("STAG BackPress","_____________-"+"onBackPressed is called");
           }
       }



        Log.e("total back stack count","__________________"+fm.getBackStackEntryCount());

        if (getFragmentManager().getBackStackEntryCount() > 0) {
            getFragmentManager().popBackStack();
        }
        if (mLayout != null && (mLayout.getPanelState() == SlidingUpPanelLayout.PanelState.EXPANDED || mLayout.getPanelState() == SlidingUpPanelLayout.PanelState.ANCHORED)) {
            mLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
        } else if (drawerLayout.isDrawerOpen(navigationView)) {
            drawerLayout.closeDrawers();
        } else {
            if (getSupportFragmentManager().getBackStackEntryCount() < 2)
                finish();
            super.onBackPressed();
           // Log.e("BackPress", titles.size() + "");
            if (titles != null && titles.size() > 1) {
                titles.remove(titles.size() - 1);
                setActionbarTitle(titles.get(titles.size() - 1));

            }
        }
    }

    private void getDBDataLanguage() {
        DbManager db = DbManager.getInstance();
        Boolean isBan = db.getSettings().getLanguage() == 1 ? true : false;
        db.close();
    }


    private void getDBData() {
        lastId = CommonFunc.getPref(context, "lastId");
        DbManager db = new DbManager(context);
        if (!lastId.equals("na"))
            runningSong = db.getSong(Integer.valueOf(lastId));
        db.close();

        lastSongPos = CommonFunc.getPref(context, "lastPos");
      //  Log.e("MA", lastSongPos);
        if (!lastSongPos.equals("na"))
            MusicService.songPosn = Integer.valueOf(lastSongPos);

    }

    public boolean isLogged() {
        String granted = CommonFunc.getPref(context, "isLogged");
        if (granted != null && granted.equals("true")) {
            Globals.isLogged = true;
            return true;
        } else {
            CommonFunc.savePref(context, "isLogged", "true");
            Globals.isLogged = true;
            return true;
        }

    }

    public boolean isStoragePermissionGranted() {
        String granted = CommonFunc.getPref(context, "isGranted");
        if (granted != null && granted.equals("true")) {
            Globals.isStoragePerGranted = true;
            return true;
        }


        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {

                return true;
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            CommonFunc.savePref(context, "isGranted", "true");
            Globals.isStoragePerGranted = true;
            return true;
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Globals.isStoragePerGranted = true;
            CommonFunc.savePref(context, "isGranted", "true");
            //resume tasks needing this permission
        }
    }

    public void prepareBottomPlayer(MoSong _runningSong) {
      //  Log.e("Jewel", "update call");
        runningSong = _runningSong;
//        if (runningSong == null) {
//            initialLoadingImage();
//            return;
//        }
        String language = new LanguageStatusCheck().checkLanguage(context);

        if (MusicService.playerState == MusicService.STATE_PLAYING && MusicService.exoPlayer != null) {
            Log.e("state_mLayout","________________"+"STATE_PLAYING");

            songbarPlayButton.setEnabled(true);
            songbarPlayButton.clearAnimation();
            songbarPlayButton.setBackgroundResource(R.drawable.pause_icon);

            flag=false;
        }
        if (MusicService.playerState == MusicService.STATE_PLAYING && MusicService.exoPlayer != null && imgEditTag==true) {

            Log.e("state_mLayout","imgEditTag is true");

            if (btnSave.getVisibility() != View.VISIBLE) {
                imgEdit.setEnabled(true);
                imgEdit.clearAnimation();
                imgEdit.setVisibility(View.VISIBLE);
                imgEdit.setBackgroundResource(R.drawable.menu_edit);
                imgEditTag = false;
            }

        }
        else if (MusicService.playerState == MusicService.STATE_NOT_READY && !flag) {
            Log.e("state_mLayout","STATE_NOT_READY METHOD");
            flag=true;
            //songbarPlayButton.setVisibility(View.GONE);
            imgEdit.setVisibility(View.GONE);
            songbarPlayButton.clearAnimation();
            songbarPlayButton.setBackgroundResource(R.drawable.loading);
            RotateAnimation anim = new RotateAnimation(0.0f, 360.0f , Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(Animation.INFINITE);
            anim.setDuration(3000);
            songbarPlayButton.setAnimation(anim);
            songbarPlayButton.startAnimation(anim);
            songbarPlayButton.setEnabled(true);

        } else if (MusicService.playerState == MusicService.STATE_PAUSE) {
            //Log.e("Jewel", " pause");
            //imgPlay.clearAnimation();
            songbarPlayButton.setBackgroundResource(R.drawable.play_icon);
            songbarPlayButton.setEnabled(true);
            //imgPlay.clearAnimation();

        } else if (MusicService.playerState == MusicService.STATE_STOP) {
            //Log.d("Jewel", " Stop");
            songbarPlayButton.clearAnimation();
            songbarPlayButton.setBackgroundResource(R.drawable.play_icon);
            songbarPlayButton.setEnabled(true);

        }

         if (runningSong != null && runningSongID != runningSong.getId()) {
            runningSongID = runningSong.getId();

             Log.e("Running Song","___________________"+runningSongID);

             if (language.equals("BN")) {
                 tvSongTitle.setText(runningSong.getTitle_bangla());
                 tvSongAlbum.setText(runningSong.getArtist_name_Bangla());
             } else {
                 tvSongTitle.setText(runningSong.getTitle());
                 tvSongAlbum.setText(runningSong.getArtist_name());
             }

            String url = runningSong.getImgUrl();
            if (!TextUtils.isEmpty(url) && url.contains("/")) {
                //url = Urls.BASE_URL + Urls.IMG_SONG;
            } else {
                url = Urls.BASE_URL + Urls.IMG_SONG + url;
            }

            Picasso.with(context)
                    .load(url)
                    .placeholder(R.drawable.sync_icon)
                    .into(imageView_SongBar);

        }

    }

    public void PrepareBottomPlayerUpdate() {
        tvSongTitle.setText(R.string.songbar_songtitle);
        tvSongAlbum.setText(R.string.artist_name);
    }


    public void replaceFrag(Fragment fragment, String title) {
        fm.beginTransaction()
                .add(R.id.container, fragment)
                .addToBackStack("")
                .commit();
        setActionbarTitle(title);
        titles.add(title);
    }

    private void setActionbarTitle(String title) {
        getSupportActionBar().setTitle(title);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

       // Log.e("MENU", "call");
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()) {
            case android.R.id.home:

                drawerLayout.openDrawer(GravityCompat.START);
                return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void startMusicService() {
        Intent startIntent = new Intent(this, MusicService.class);
        startIntent.setAction(MusicService.NORMAL_ACTION);
        startService(startIntent);
        bindService(startIntent, serviceConnection, Context.BIND_AUTO_CREATE);

    }

    private void syncSongInfo() {
        DbManager db = new DbManager(this);
        final ArrayList<MoSongCount> songCounts;
        songCounts = db.getSongsCount();
        db.close();

        if (InternetConnectivity.isConnectedToInternet(this)) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();


            JSONObject j = new JSONObject();
            try {
                JSONObject jsonObject = new JSONObject();
                JSONArray jsonArray = new JSONArray();
                for (int i = 0; i < songCounts.size(); i++) {
                    jsonObject = new JSONObject();
                    jsonObject.put("song_id", songCounts.get(i).getSongId());
                    jsonObject.put("user_app_id", "");
                    jsonObject.put("action", songCounts.get(i).getAction());
                    jsonObject.put("sync_time", songCounts.get(i).getLastMod());

                    jsonArray.put(jsonObject);
                }
                j.put("song_list", jsonArray);
                //Log.e("JSON", j.toString());

            } catch (JSONException e) {
                e.printStackTrace();
            }
          //  Log.e("SONG_LIST", j.toString());
            params.put("song_list", j.toString());
            client.post(Urls.BASE_URL + "index.php/api/songs_count", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                    super.onSuccess(statusCode, headers, response);
                 //   Log.e("JSON______", response.toString());

                    ArrayList<MoSongCount> ss = new ArrayList<MoSongCount>();
                    for (int i = 0; i < songCounts.size(); i++) {
                        MoSongCount s = new MoSongCount();
                        s.setSongId(songCounts.get(i).getSongId());
                        s.setStatus(1);
                        ss.add(s);
                    }
                    DbManager db = new DbManager(MainActivity.this);
                    db.updateSongsCountList(ss);
                    db.close();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                   // Log.e("JSON______", responseString);
                }
            });

        }
    }

    void CheckVersion() {
        //init..
        if (CommonFunc.isInternetOn(this)) {
            myTask = new MyOnlineTask(new ArrayList<NameValuePair>());
            myTask.setOnLoading(this);
            myTask.execute(Urls.BASE_URL + "index.php/api/getVersion");
        }

        //getting app version no...
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            appVersionName = packageInfo.versionName;
          //  Log.e("appVersionName", appVersionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    void saveVersion(String all_json_data) {

        JSONObject obj;
        try {
            obj = new JSONObject(all_json_data);
            JSONArray version_array = obj.getJSONArray("tbl_version");


            for (int i = 0; i < version_array.length(); i++) {
                JSONObject jObj = version_array.getJSONObject(i);

                //latestVersion = jObj.getInt("version_no");
                latestVersion = jObj.getString("version_no");
                latest_version_link = jObj.getString("version_link");

            }

            CompareVersion(latestVersion, latest_version_link);


        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    void CompareVersion(String latestVersion, final String latest_version_link) {


        if (!appVersionName.equals(latestVersion) && Globals.isUpdateMandatory) {
            Dialog prefDialog = new AlertDialog.Builder(this)
                    .setTitle("New Version Available!")
                    .setMessage("Version " + latestVersion + " is available " + "in the Android Market, please update!")
                    .setCancelable(true)
                    .setPositiveButton("Update", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                            String url = latest_version_link;
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);
                        }
                    })
                    .setNegativeButton("Later", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                        }
                    }).create();
            prefDialog.show();

        }
    }


    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        return false;
    }

    public void initialLoadingImage() {

        if (firstTimeLoaderInPlayerBottom == 0) {
            songbarPlayButton.setBackgroundResource(R.drawable.loading);
            RotateAnimation anim = new RotateAnimation(0.0f, 360.0f, Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(Animation.INFINITE);
            anim.setDuration(3000);
            songbarPlayButton.setAnimation(anim);
            songbarPlayButton.startAnimation(anim);
            songbarPlayButton.setEnabled(false);

            firstTimeLoaderInPlayerBottom = 1;
        }
    }

    private void customToast(String text)
    {
        Context context= MyApp.getAppContext();
        LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View customToastroot =inflater.inflate(R.layout.custom_toast_player, null);
        TextView textView =(TextView) customToastroot.findViewById(R.id.text1);
        textView.setText(text);
        Toast customtoast=new Toast(context);

        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_LONG);
        customtoast.show();
    }

}

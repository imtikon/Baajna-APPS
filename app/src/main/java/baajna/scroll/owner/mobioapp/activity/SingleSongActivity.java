package baajna.scroll.owner.mobioapp.activity;

import android.Manifest;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.Spannable;
import android.text.SpannableString;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.adapter.AdPopupList;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.fragment.FragMusicPlayer;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;

import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.AlphaForeGroundColorSpan;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.MyCallback;
import baajna.scroll.owner.mobioapp.utils.ScrollViewHelper;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

import static baajna.scroll.owner.mobioapp.services.MusicService.*;

/**
 * Created by Sajal on 1/17/2016.
 */
public class SingleSongActivity extends AppCompatActivity {

    //private View view = null;
    public static int song_id;
    MoAlbum album;
    MoSong song;
    private PackageInfo pInfo = null;
    private Toolbar toolbar;
    private ActionBar actionBar;
    private LinearLayout laySingleSongView;
    private LinearLayout laySingleSongOptions;
    private LinearLayout laySingleSongAddToQueue;
    private LinearLayout laySingleSongAddToPlaylist;
    private LinearLayout laySingleSongDownload;
    private LinearLayout laySingleSongLike;
    private TextView tvSingleSongAlbumName;
    private TextView tvSingleSongArtistName;
    private TextView tvSingleSongComposerName;
    private TextView tvSingleSongDescription;
    private TextView tvSingleSongArtists;
    private ImageView imgSingleSongCover;
    private ImageView imgSingleSongPlay;
    private ArrayList<MoAlbum> albums;
    private ArrayList<MoSong> songs;
    /**
     * Alpha Toolbar
     **/
    private AlphaForeGroundColorSpan mAlphaForegroundColorSpan;
    private SpannableString mSpannableString;


    private Context context;

    private MusicService musicService;
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            musicService = ((MusicService.MyBinder) service).getService();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lay_single_song_view);

        // for google analytics
        Utils.addScreenViewOnGoogleAnalytics(Globals.SINGLE_SONG_ACTIVITY);

        initialize();
        prepareDis();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
//        unbindService(serviceConnection);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // NavUtils.navigateUpFromSameTask(this);
            onBackPressed();
            this.finish();

        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        Log.e("STAG","_______________"+"onBackPressed is called");
        super.onBackPressed();
            if(Utils.screenNameList.size()>0) {
                Utils.screenNameList.remove(Utils.screenNameList.size() - 1);
            }
        if(Utils.eventList.size()>0) {
            Utils.eventList.remove(Utils.eventList.size() - 1);
            Log.e("STAG","______ in if con "+Utils.eventList);

        }

    }

    private void initialize() {
        musicService = MainActivity.instance.musicService;
        context = this;

        Bundle bundle = getIntent().getExtras();
        if (bundle != null && bundle.containsKey("song_id")) {
            song_id = bundle.getInt("song_id");
        }

        getDBData();
        Log.d("Sajal", "song id:" + song_id);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        int colors[] = {0xff0099CC, 0xff32CBCC};
        final GradientDrawable cd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);

        String title = song.getTitle();
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setTitle("");
        actionBar.setBackgroundDrawable(cd);

        cd.setAlpha(0);

        ScrollViewHelper scrollViewHelper = (ScrollViewHelper) findViewById(R.id.scrollViewHelper);
        scrollViewHelper.setOnScrollViewListener(new ScrollViewHelper.OnScrollViewListener() {

            @Override
            public void onScrollChanged(ScrollViewHelper v, int l, int t, int oldl, int oldt) {
                setTitleAlpha(255 - getAlphaforActionBar(v.getScrollY()));
                cd.setAlpha(getAlphaforActionBar(v.getScrollY()));
            }

            private int getAlphaforActionBar(int scrollY) {
                int minDist = 0, maxDist = 550;
                if (scrollY > maxDist) {

                    return 255;
                } else {
                    if (scrollY < minDist) {
                        return 0;
                    } else {
                        return (int) ((255.0 / maxDist) * scrollY);
                    }
                }
            }


        });

        mSpannableString = new SpannableString(title);
        mAlphaForegroundColorSpan = new AlphaForeGroundColorSpan(0xFFFFFF);


        //about_version = (TextView) findViewById(R.id.txt_app_version_name);
        laySingleSongView = (LinearLayout) findViewById(R.id.lay_single_song_view);
        laySingleSongOptions = (LinearLayout) findViewById(R.id.lay_single_song_options);
        laySingleSongAddToQueue = (LinearLayout) findViewById(R.id.lay_single_song_add_to_queue);
        laySingleSongAddToPlaylist = (LinearLayout) findViewById(R.id.lay_single_song_add_to_playlist);
        laySingleSongDownload = (LinearLayout) findViewById(R.id.lay_single_song_download);
        //laySingleSongLike = (LinearLayout) findViewById(R.id.lay_single_song_star);

        tvSingleSongAlbumName = (TextView) findViewById(R.id.tv_single_song_album);
        tvSingleSongArtistName = (TextView) findViewById(R.id.tv_single_song_artist);
        //tvSingleSongComposerName = (TextView) findViewById(R.id.tv_single_song_composer);
        tvSingleSongDescription = (TextView) findViewById(R.id.tv_test_description);
        //tvSingleSongArtists = (TextView) findViewById(R.id.tv_single_song_artists);

        imgSingleSongCover = (ImageView) findViewById(R.id.img_single_song_cover);
        imgSingleSongPlay = (ImageView) findViewById(R.id.img_single_song_play);

        //song_id = getArguments().getInt("song_id");
        Log.d("Sajal", song_id + " album");
    }

    private void setTitleAlpha(float alpha) {
        if (alpha < 1) {
            alpha = 1;
        }
        mAlphaForegroundColorSpan.setAlpha(alpha);
        mSpannableString.setSpan(mAlphaForegroundColorSpan, 0, mSpannableString.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        getSupportActionBar().setTitle(mSpannableString);
    }

    private void getDBData() {
        song = new MoSong();
        DbManager myDb = new DbManager(this);
        song = myDb.getSong(song_id);
        Log.e("TAG",":"+song.getId());
        Log.e("TAG",":"+song.getTitle());
        Log.e("TAG",":"+song.getArtist_name());
        Log.e("TAG",":"+song.getFileName());
        Log.e("TAG Details",":"+song.getSongDetails());
        Log.e("TAG Details BN",":"+song.getSongDetails_Bangla());
        myDb.close();
    }

    public boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {

                return true;
            } else {


                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }


    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Globals.isStoragePerGranted = true;
            //resume tasks needing this permission
        }
    }

    private void prepareDis() {
        final int position;
        getDBData();


        String language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {
            tvSingleSongAlbumName.setText(song.getTitle_bangla());
            Log.e("SONG__ID", ":" + song.getId());
            Log.e("SONG__ID",":"+song.getTitle());
            tvSingleSongArtistName.setText(song.getArtist_name_Bangla());
            tvSingleSongDescription.setText(song.getSongDetails_Bangla());

        }
        else
        {
            tvSingleSongAlbumName.setText(song.getTitle());
            Log.e("SONG__ID", ":" + song.getId());
            Log.e("SONG__ID",":"+song.getTitle());
            tvSingleSongArtistName.setText(song.getArtist_name());
            tvSingleSongDescription.setText(song.getSongDetails());


        }

        //tvSingleSongComposerName.setText(" ");

        //tvSingleSongArtists.setText(" ");

        try{
            String imgUrl = song.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_SONG + song.getImgUrl();
            Picasso.with(context)
                    .load(imgUrl)
                    .placeholder(R.drawable.sync_icon)
                    .into(imgSingleSongCover);
        }
        catch (Exception e){
            Log.e("Exception",":"+e);
        }


        imgSingleSongPlay.setBackgroundResource(R.drawable.img_btn_play);

        /*imgSingleSongPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DbManager mydb = new DbManager(context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);


                playList.setSongId(song.getId());
                long result = mydb.addToPlaylist(playList);
                MusicService.songs = mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                MusicService.songPosn = MusicService.songs.size() - 1;
                mydb.close();
                // songs = MusicService.songs;
                for (int i = 0; i < MusicService.songs.size(); i++) {
                    if (playList.getSongId() == MusicService.songs.get(i).getId()) {
                        MusicService.songPosn = i;
                        break;
                    }
                }
                if (musicService.isRunning) {
                    musicService.playSong(MusicService.songPosn);
                } else {

                    startMusicService();
                }

            }
        });*/
        imgSingleSongPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, song.getTitle(), Globals.PLAY);

                /*if (v == imgSingleSongPlay) {
                    imgSingleSongPlay.setBackgroundResource(MusicService.player.isPlaying() ? R.drawable.ico_pause : R.drawable.ico_play);
                }*/
                DbManager mydb = new DbManager(context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);

                playList.setSongId(song.getId());
                long result = mydb.addToPlaylist(playList);
                MusicService.songs = mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                MusicService.songPosn = MusicService.songs.size() - 1;
                Log.e("Song_posn",": "+songPosn);
                mydb.close();
                //songs = MusicService.songs;
                for (int i = 0; i < MusicService.songs.size(); i++) {
                    if (playList.getSongId() == MusicService.songs.get(i).getId()) {
                        MusicService.songPosn = i;
                        break;
                    }
                }
                try
                {
                    //MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                    if (musicService.isRunning) {
                        Log.e("Song_posn1",": "+MusicService.songPosn);
                        musicService.playSong(MusicService.songPosn);
                        Log.e("MONIR MONDAL","isRunning method is true");
                    }
                    else {

                        startMusicService();
                        Log.e("MONIR MONDAL","isRunning method is false");
                    }
                }
                catch (Exception e){
                    Log.e("Exception ",": "+e);
                }

            }


        });



        laySingleSongAddToQueue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, song.getTitle(), Globals.ADD_TO_QUEUE);

                DbManager mydb = new DbManager(context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);
                playList.setSongId(song_id);
                long result = mydb.addToPlaylist(playList);
                Log.e("QUEUE_ADD_BEFORE","________________________"+MusicService.songs.size());
                //musicService.setSongList(mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING));
                MusicService.songs = (mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING));
                mydb.close();
                Log.e("QUEUE_ADD_AFTER","________________________"+MusicService.songs.size());
                //Toast.makeText(context, "Added player Queue", Toast.LENGTH_LONG).show();
                Context context = MyApp.getAppContext();
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot = inflater.inflate(R.layout.custom_toast, null);

                Toast customtoast = new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();

            }
        });

        laySingleSongAddToPlaylist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, song.getTitle(), Globals.ADD_TO_PLAYLIST);

                final Dialog dialog = new Dialog(SingleSongActivity.this);
                dialog.setContentView(R.layout.popup_playlist);
                dialog.setTitle("Add to playlist");

                //dialog.getWindow().setMargin(Margin.BOTTOM);
                //dialog.getWindow().setGravity(Gravity.TOP | Gravity.RIGHT);
                dialog.getWindow().setTitleColor(getResources().getColor(R.color.white));
                dialog.getWindow().setBackgroundDrawableResource(R.color.pop_up_color);


                DbManager db = new DbManager(context);
                final ArrayList<MoPlayList> playList1 = db.getPlayListName();
                db.close();


                RecyclerView listView = (RecyclerView) dialog.findViewById(R.id.recycler_view);
                listView.setLayoutManager(new LinearLayoutManager(context));
                AdPopupList adapter = new AdPopupList(SingleSongActivity.this) {
                    @Override
                    public void onAfterClick(final int position) {

                        int playlistId = playList1.get(position).getId();
                        //final int viewPos=position;
                        //int albumId=albums.get(viewPos).getId();
                        DbManager db = new DbManager(context);
                        //ArrayList<MoSong> songs=db.getSongsByAlbum(playlistId);

                        ArrayList<MoPlayList> playLists = new ArrayList<MoPlayList>();
                        MoPlayList playList;
                        //for(int i=0;i<songs.size();i++){
                        playList = new MoPlayList();
                        playList.setId(playlistId);
                        playList.setSongId(song_id);

                        playLists.add(playList);
                        //}
                        db.addPlayLists(playLists);
                        db.close();
                        Log.d("Jewel", "a " + playLists.size() + ": " + song_id);
                        dialog.dismiss();
                        Context context = MyApp.getAppContext();
                        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                        View customToastroot = inflater.inflate(R.layout.custom_toast_playlist, null);

                        Toast customtoast = new Toast(context);

                        customtoast.setView(customToastroot);
                        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                        customtoast.setDuration(Toast.LENGTH_LONG);
                        customtoast.show();
                    }
                };
                adapter.setData(playList1);
                //listView.setAdapter(new ArrayAdapter<String>(getContext(),android.R.layout.simple_list_item_1,data ));
                listView.setAdapter(adapter);


                TextView tvCreate = (TextView) dialog.findViewById(R.id.tv_new_playlist);
                tvCreate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        final Dialog mDialog = new Dialog(SingleSongActivity.this);
                        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        mDialog.setContentView(R.layout.popup_create_playlist);
                        Button btnSave = (Button) mDialog.findViewById(R.id.btn_save);
                        Button btnCancel = (Button) mDialog.findViewById(R.id.btn_close_popup);

                        btnSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                EditText editText = (EditText) mDialog.findViewById(R.id.edt_album);
                                String name = editText.getText().toString().trim();
                                if (!name.isEmpty()) {
                                    DbManager db = new DbManager(MyApp.getAppContext());
                                    db.createPlaylist(name);
                                    db.close();
                                    mDialog.dismiss();
                                } else {
                                    Toast.makeText(context, "Empty name !!", Toast.LENGTH_LONG).show();
                                }

                            }
                        });
                        btnCancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                mDialog.dismiss();
                            }
                        });
                        mDialog.show();
                    }
                });
                dialog.show();
            }
        });

        laySingleSongDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                download();
                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, song.getTitle(), Globals.DOWNLOAD);

            }
        });
    }

    private boolean isRegistered() {
        String myToken = CommonFunc.getPref(this, Globals.USER_LOGIN);
        if (!myToken.equals("na")) {
            return true;
        }

        return false;
    }

    public void download() {



        if (InternetConnectivity.isConnectedToInternet(context)) {

            if (Globals.isStoragePerGranted) {

                if (!new PreferenceUtil(context).isLogin()) {
                    FragMusicPlayer.instance.customToast("Please Login First");
                    //Toast.makeText(context, "Please Login First", Toast.LENGTH_SHORT).show();
                    context.startActivity(new Intent(context, LoginActivity.class).putExtra("isMenu", true));
                } else {

                    if (!new Utils().getSharedPref(Globals.USER_ID).equals("na")) {
                        // CommunicationLayer.getInstance().getDownloadFile(moSong.getId() + "");
                        Log.e("Sajal", "Else");
                        CommunicationLayer.getUserStatusNew(context, new MyCallback() {
                            @Override
                            public void onUpdate(String status) {
                                Log.e("Sajal", "Status:" + status);
                                Log.e("Status","___________________"+status);
                                if (status.equals("1")) {
                                    // able to download
                                    CommunicationLayer.getInstance().getDownloadFile( song_id + "");
                                } else {
                                    context.startActivity(new Intent(context, SubscriptionActivity.class));
                                    // Toast.makeText(context, "You are getting trial for 30 days", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

                    }
                    else
                        FragMusicPlayer.instance.customToast("Please Login First");
                }
            } else {
                isStoragePermissionGranted();
                //Toast.makeText(_context,"Please at first allow required permission",Toast.LENGTH_LONG).show();

            }

        }

        if (!InternetConnectivity.isConnectedToInternet(context)) {
            Toast.makeText(context, "Please turn on your internet", Toast.LENGTH_SHORT).show();
            //imgSongDownload.setImageResource(R.drawable.download_512);
        }
    }


    private void startMusicService() {
        Intent startIntent = new Intent(context, MusicService.class);
        startIntent.setAction(MAIN_ACTION);
        context.startService(startIntent);

    }

}






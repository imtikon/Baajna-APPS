package baajna.scroll.owner.mobioapp.services;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.support.v7.app.NotificationCompat;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.Toast;

import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.ExoPlayerFactory;
import com.google.android.exoplayer2.PlaybackParameters;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.Timeline;
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory;
import com.google.android.exoplayer2.source.ExtractorMediaSource;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelection;
import com.google.android.exoplayer2.trackselection.TrackSelectionArray;
import com.google.android.exoplayer2.trackselection.TrackSelector;
import com.google.android.exoplayer2.upstream.BandwidthMeter;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.TransferListener;
import com.google.android.exoplayer2.util.Util;
import com.mobioapp.baajna.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.datamodel.MoSongCount;
import baajna.scroll.owner.mobioapp.interfaces.IMusic;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Decryption;
import baajna.scroll.owner.mobioapp.utils.ExoPlayerControl;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.SparkleApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

public class MusicService extends Service implements ExoPlayer.EventListener {


    public static final int STATE_NOT_READY = 1;
    public static final int STATE_PLAYING = 2;
    public static final int STATE_PAUSE = 3;
    public static final int STATE_STOP = 4;
    public static final int STATE_LOADING = 5;
    //notification id
    private static final int NOTIFY_ID = 1;
    public static IMusic iMusic;

    //action
    public static String NORMAL_ACTION = "com.jewel.sparkle.music_player.action.normal";
    public static String MAIN_ACTION = "com.jewel.sparkle.music_player.action.menu_myplaylist";
    public static String PREV_ACTION = "com.jewel.sparkle.music_player.action.prev";
    public static String PLAY_ACTION = "com.jewel.sparkle.music_player.action.play";
    public static String PAUSE_ACTION = "com.jewel.sparkle.music_player.action.pause";
    public static String NEXT_ACTION = "com.jewel.sparkle.music_player.action.next";
    public static String STARTFOREGROUND_ACTION = "com.jewel.sparkle.music_player.action.start_foreground";
    public static String STOPFOREGROUND_ACTION = "com.jewel.sparkle.music_player.action.stop_foreground";
    //media player
    public static MediaPlayer player;

    //Exo Player
    public static SimpleExoPlayer exoPlayer;
    //song list
    public static ArrayList<MoSong> songs;
    //current position
    public static int songPosn;
    public static int playerState;
    public static MoSong runningSong;
    public static boolean shuffle = false, isRunning;
    private static int firstPlaySongFlags = 0;
    private static boolean isCreated;
    //title of current song
    private static String songTitle = "";
    private static Random rand;
    private static Context context;
    public int interval = 1000;
    public BandwidthMeter bandwidthMeter;
    public TrackSelection.Factory audioTrackSelectionFactory;
    public ExoPlayerControl playerControl;
    //shuffle flag and random
    public boolean isRepeat = true;
    private TrackSelector trackSelector;
    private boolean flag = false;
    private NotificationCompat.Builder builder;
    private RemoteViews notificationView;
    private Notification not;
    private NotificationManager mNotificationManager;
    private boolean isPaused = false;
    private PhoneStateListener phoneStateListener;
    private TelephonyManager telephonyManager;
    private IBinder mBinder = new MyBinder();
    private Handler handler, myHandler;
    private String languageStatus;
    private Runnable updateLocalSongInfo = new Runnable() {
        @Override
        public void run() {
            Log.e("SERVICE", "handler running");
            prepareNotification();
            if (iMusic != null)
                iMusic.onUpdate(exoPlayer, runningSong);
            handler.postDelayed(this, 1000);
        }
    };

    Runnable bufferRunnable = new Runnable() {
        @Override
        public void run() {
            try {

                modifyNotification();

              //  prepareNotification();
                if (iMusic != null) {
                    iMusic.onUpdate(exoPlayer, runningSong);
                   // Log.e("ThreadCall", "__________________" + "Thread Called");
                }
               // Log.e("ExoPlayer", exoPlayer.getBufferedPercentage() + " %");
               /* Log.e("ExoPlayer",  exoPlayer.getBufferedPosition() + " %");
                Log.e("ExoPlayer",  playerControl.getDuration()+"");*/
            } finally {
                if (exoPlayer.getBufferedPercentage() <= 100) {
                    myHandler.postDelayed(bufferRunnable, interval);

                } else {
                    stopBufferUpdatingTask();
                }
            }
        }
    };

    @Override
    public void onCreate() {
        //create the service
        super.onCreate();

        rand = new Random();
        context = this;
        //initialize
        initMusicPlayer();


    }

    //activity will bind to service
    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {


        telephonyManager = (TelephonyManager) getSystemService(context.TELEPHONY_SERVICE);

        phoneStateListener = new PhoneStateListener() {

            @Override
            public void onCallStateChanged(int state, String incomingNumber) {

                switch (state) {
                    case TelephonyManager.CALL_STATE_OFFHOOK:

                    case TelephonyManager.CALL_STATE_RINGING:
                        if (exoPlayer != null && playerControl.isPlaying()) {
                            pauseMedia();
                            //playerState = STATE_STOP;
                            if (iMusic != null) {
                                iMusic.onUpdate(exoPlayer, runningSong);
                            }
                            isPaused = true;

                        }
                        break;
                    case TelephonyManager.CALL_STATE_IDLE:
                        if (exoPlayer != null) {
                            if (isPaused) {
                                isPaused = false;
                                Handler handler = new Handler();
                                handler.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {

                                       // playerState =STATE_NOT_READY ;
                                        playMedia();
                                        if (iMusic != null) {
                                            iMusic.onUpdate(exoPlayer, runningSong);
                                        }
                                    }
                                }, 3000);


                            } else {


                            }


                        }

                        break; //


                }
            }
        };

        telephonyManager.listen(phoneStateListener, phoneStateListener.LISTEN_CALL_STATE);

        if (exoPlayer == null)
            initMusicPlayer();
        if (intent != null && intent.getAction() != null) {

            if (intent.getAction().equals(MAIN_ACTION)) {
                //Log.e("Jewel", "S-MAIN");
                if (!playerControl.isPlaying()) {
                    playSong(songPosn);
                } else {
                    playerControl.start();
                }
            } else if (intent.getAction().equals(PREV_ACTION)) {
               // Log.e("Jewel", "S-REV");
                playPrev();
                modifyNotification();
            } else if (intent.getAction().equals(PLAY_ACTION)) {
               // Log.e("Jewel", "S-PLAY-pause :" + songPosn);

                if (playerControl.isPlaying()) {
                  //  Log.e("Jewel", "1 isPlaying Method is True");
                    playPause();
                    stopBufferUpdatingTask();
                    firstPlaySongFlags++;

                } else {
                    //  Log.e("Jewel", "2 isPlaying Method is False");

                        Log.e("songPos", "_____________________" + songPosn);
                        if (firstPlaySongFlags == 0) {
                            playSong(songPosn);
                            firstPlaySongFlags++;
                            // flag = false;
                            // FragMusicPlayer.instance.initialLoadingImage();

                        } else {

                            playerControl.start();
                            playerState = STATE_PLAYING;
                            isRunning = true;
                            startBufferUpdatingTask();
                        }


                }

                modifyNotification();

            } else if (intent.getAction().equals(NEXT_ACTION)) {
              //  Log.e("Jewel", "S-NEXT");
                playNext();
                modifyNotification();
            } else if (intent.getAction().equals(STARTFOREGROUND_ACTION)) {
               // Log.e("Jewel", "S-START");
                if (not != null)
                    startForeground(1, not);
            } else if (intent.getAction().equals(STOPFOREGROUND_ACTION)) {
                if (not != null && notificationView != null) {
                    if (runningSong != null)
                        CommonFunc.savePref(getApplicationContext(), "lastId", runningSong.getId() + "");
                    CommonFunc.savePref(getApplicationContext(), "lastPos", songPosn + "");
                    isRunning = false;
                    stopForeground(true);
                    mNotificationManager.cancel(NOTIFY_ID);
                    playerState=STATE_PAUSE;
                  //  Log.e("Jewel", "S-En");
//                    if (myHandler != null) {
//                        myHandler.removeCallbacksAndMessages(null);
//                        myHandler = null;
//                    } else {
//
//                    }
                    //System.exit(0);
                }
            } else if (intent.getAction().equals(NORMAL_ACTION)) {
               // Log.e("Jewel", "S-normal");

            }

        } else {
           // Log.e("Jewel", "S-Nothing");
           /* if (not != null && notificationView != null) {
                isRunning = false;
                stopForeground(true);
                mNotificationManager.cancel(NOTIFY_ID);
            }*/

        }
        return START_STICKY;
    }

    public void setUpdateInterface(IMusic _iMusic) {

        iMusic = _iMusic;
    }

    //media player
    public void playSong(int pos) {

        if(pos<0)
            return;

        MainActivity.instance.firstTimeLoaderInPlayerBottom=1;

        flag = false;
        if (exoPlayer == null)
            initMusicPlayer();
        isRunning = false;

        playerState = STATE_NOT_READY;
        if (iMusic != null) {
            iMusic.onUpdate(exoPlayer, runningSong);
        }
        DbManager myDb = new DbManager(MyApp.getAppContext());
        songs = myDb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
        myDb.close();


        songPosn = pos > songs.size() - 1 ? 0 : pos;
        //player.reset();

        //Here some code added for ExoPlayer reset... Must do it...
        // ExoPlayerReset();
        if (playerControl.isPlaying()) {
            exoPlayer.stop();

        }
        //get song

        if (songs != null && songs.size() > 0) {

            //problem ArrayIndexOutOfBoundsException: length=27; index=-1

            runningSong = songs.get(songPosn);
           // Log.e("SERVICE_running", ":::" + runningSong.getId());
           // Log.e("SERVICE", runningSong.getAlbum_name());
            //get title
            songTitle = runningSong.getTitle();

            CommonFunc.savePref(getApplicationContext(), "lastId", runningSong.getId() + "");
            CommonFunc.savePref(getApplicationContext(), "lastPos", songPosn + "");

            if (runningSong.getIsDownloaded() == 1) {

                try {
                    Log.e("LOG_PERINT","getIsDownloaded Method");
                    Decryption decryption = new Decryption();
                    byte[] data = decryption.decrypt(decryption.getAudioFileFromSdCard(songs.get(songPosn).getFileName()));
                    Log.e("SERVICE", "0");
                    playMp3(data);
                    Log.e("SERVICE", "1");
                    saveSongStatus(songs.get(songPosn).getId(), "offline", 0);
                    Log.e("SERVICE", "2");
                } catch (Exception e) {
                    Log.e("SERVICE", e.toString());
                    Toast.makeText(context, "File may be deleted.. Please download again..", Toast.LENGTH_LONG).show();
                }


            } else {
                //set the data source
                try {

                    if (CommonFunc.isInternetOn(getApplicationContext())) {
                        if (handler != null) {
                            Log.e("SERVICE", "handler remove");
                            handler.removeCallbacksAndMessages(null);
                        }


                        DefaultDataSourceFactory dataSourceFactory = new DefaultDataSourceFactory(this, Util.getUserAgent(this, "mediaPlayerSample"), (TransferListener<? super DataSource>) bandwidthMeter);
                        DefaultExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();
                        ExtractorMediaSource mediaSource = new ExtractorMediaSource(Uri.parse(SparkleApp.getInstance().getSongUrl(runningSong.getFileName())), dataSourceFactory, extractorsFactory, null, null);

                        // player.setDataSource(MyApp.getAppContext(), Uri.parse(SparkleApp.getInstance().getSongUrl(runningSong.getFileName())));

                        saveSongStatus(songs.get(songPosn).getId(), "live", 0);
                        exoPlayer.prepare(mediaSource);
                        exoPlayer.addListener(((ExoPlayer.EventListener) context));
                        //playerControl.start();


                        // player.prepareAsync();
                    } else {
                        playerState = STATE_STOP;

                        if (iMusic != null)
                            iMusic.onUpdate(exoPlayer, runningSong);
                        modifyNotification();
                        CommonFunc.showMessage(context, "Internet connection is not available");
                    }


                } catch (Exception e) {
                    Log.e("MUSIC SERVICE", "Error setting data source", e);
                }


            }
        }


    }

    public void playMedia() {

        if (!playerControl.isPlaying()) {
            playerControl.start();
        }
    }

    public void pauseMedia() {

        if (playerControl.isPlaying()) {
            playerControl.pause();
        }
    }


    private void playMp3(byte[] mp3SoundByteArray) {

        try {

            // create temp file that will hold byte array
          //  Log.e("LOG_PERINT","playMp3 Method mp3SoundByteArray Value"+"___________________"+mp3SoundByteArray);

            File tempMp3 = File.createTempFile("kurchina", "mp3", MyApp.getAppContext().getCacheDir());

            tempMp3.deleteOnExit();

            FileOutputStream fos = new FileOutputStream(tempMp3);

            fos.write(mp3SoundByteArray);

            fos.close();


            // Tried reusing instance of media player

            // but that resulted in system crashes...


            FileInputStream fis = new FileInputStream(tempMp3);

            bandwidthMeter = new DefaultBandwidthMeter();
            audioTrackSelectionFactory = new AdaptiveTrackSelection.Factory(bandwidthMeter);
            trackSelector = new DefaultTrackSelector(audioTrackSelectionFactory);
            exoPlayer = ExoPlayerFactory.newSimpleInstance(context, trackSelector);
            playerControl = new ExoPlayerControl(exoPlayer);


            DefaultDataSourceFactory dataSourceFactory = new DefaultDataSourceFactory(this, Util.getUserAgent(this, "mediaPlayerSample"), (TransferListener<? super DataSource>) bandwidthMeter);
            DefaultExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();
            ExtractorMediaSource mediaSource = new ExtractorMediaSource(Uri.fromFile(tempMp3), dataSourceFactory, extractorsFactory, null, null);


            exoPlayer.prepare(mediaSource);
            exoPlayer.addListener(((ExoPlayer.EventListener) context));

            //player.start();
           // playerControl.start();
           // exoPlayer.setPlayWhenReady(true);
            //Toast.makeText(context, "Player", Toast.LENGTH_SHORT).show();

//            if (handler == null)
//                handler = new Handler();
//            handler.postDelayed(updateLocalSongInfo, 100);
           // myHandler = new Handler();
           // startBufferUpdatingTask();

        } catch (IOException ex) {


            ex.printStackTrace();

        }

    }

    //skip to previous track
    public void playPrev() {
        if (exoPlayer == null || songs == null || songs.size() <= 0)
            return;

        isRunning = false;
        songPosn--;
        if (songPosn < 0) songPosn = songs.size() - 1;
        playSong(songPosn);

        if (iMusic != null) {
            iMusic.onUpdate(exoPlayer, runningSong);
        }
    }

    //skip to remoteNext
    public void playNext() {
        if (exoPlayer == null || songs == null || songs.size() <= 0)
            return;

        isRunning = false;
        if (shuffle) {
            int newSong = songPosn;
            while (newSong == songPosn) {
                newSong = rand.nextInt(songs.size());
            }
            songPosn = newSong;
            playSong(songPosn);

        } else {

            songPosn++;
            if (songPosn >= songs.size())
                songPosn = 0;
            playSong(songPosn);
        }
        if (isRepeat) {
            //songPosn++;
            if (songPosn >= songs.size())
                songPosn = 0;
            playSong(songPosn);
        } else {
            //songPosn++;
            if (songPosn > songs.size())
                playerState = MusicService.STATE_STOP;
            //Log.e("song_posn", "player stopped");
        }


        if (iMusic != null) {
            iMusic.onUpdate(exoPlayer, runningSong);
        }
    }

    public void playPause() {
      //  Log.e("SERVICE", "Play/pause");

        if (playerState == STATE_NOT_READY || playerState == STATE_STOP || playerState == 0) {
            playSong(songPosn);
           // Log.e("Jewel", "Call first: " + playerState);


        } else if (exoPlayer != null && playerControl.isPlaying()) {
           // Log.e("Jewel", "Call s: " + playerState);
            isRunning = false;
            playerControl.pause();
            playerState = STATE_PAUSE;

        } else if (exoPlayer != null && !playerControl.isPlaying()) {
            if (notificationView == null)

                //
                playerState = STATE_PLAYING;
            playerControl.start();

        }

        if (iMusic != null) {
            iMusic.onUpdate(exoPlayer, runningSong);
        }
    }

    public void seek(int posn) {

        exoPlayer.seekTo(posn);
    }

    //set the song
    public void setSong(int songIndex) {
        Log.e("SERVICE", "cal");
        songPosn = songIndex;
    }

    public void initMusicPlayer() {


        //create player
        bandwidthMeter = new DefaultBandwidthMeter();
        audioTrackSelectionFactory = new AdaptiveTrackSelection.Factory(bandwidthMeter);
        trackSelector = new DefaultTrackSelector(audioTrackSelectionFactory);
        exoPlayer = ExoPlayerFactory.newSimpleInstance(context, trackSelector);
        playerControl = new ExoPlayerControl(exoPlayer);
        myHandler = new Handler();

        //set listeners
        //exoPlayer.addListener((ExoPlayer.EventListener) context);
        Handler handler = new Handler();

    }

    //pass song list
    public void setSongList(ArrayList<MoSong> theSongs) {
        songs = theSongs;
    }


    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.e("Service","App killed");
        //Toast.makeText(getApplicationContext(), "APP KILLED", Toast.LENGTH_LONG).show(); // here your app is killed by user

        try {
           // stopService(new Intent(this, this.getClass()));
            mNotificationManager.cancel(NOTIFY_ID);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            super.onTaskRemoved(rootIntent);
        } else{}
    }



    @Override
    public void onDestroy() {

        Log.e("SERVICE_DESTROY", "destroy service");
        if (songs != null) {
            new Utils().saveSharedPref(Globals.LAST_SONG_ID, songs.get(songPosn).getId() + "");
        }
        super.onDestroy();

        isRunning = false;
        isCreated = false;
        stopForeground(true);
        exoPlayer.stop();
        exoPlayer.release();
        exoPlayer = null;
        playerState = STATE_STOP;
        mNotificationManager.cancel(NOTIFY_ID);
        if (iMusic != null) {
            iMusic.onUpdate(exoPlayer, runningSong);
        }

        if (exoPlayer != null) {
            if (playerControl.isPlaying()) {
                exoPlayer.stop();
            }
            exoPlayer.release();
        }
        if (phoneStateListener != null) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
        }
        stopBufferUpdatingTask();

    }

    private void prepareNotification() {

        String url = runningSong.getImgUrl();
        if (!TextUtils.isEmpty(url) && url.contains("/")) {
            //url = Urls.BASE_URL + Urls.IMG_SONG;
        } else {
            url = Urls.BASE_URL + Urls.IMG_SONG + url;
        }

        languageStatus=new LanguageStatusCheck().checkLanguage(context);
        Log.e("NOTIFICATION_STATUS", "___________________"+languageStatus);
        builder = new NotificationCompat.Builder(MyApp.getAppContext());
        notificationView = new RemoteViews(MyApp.getAppContext().getPackageName(), R.layout.notification_view);

        if(languageStatus.equals("BN"))
        {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle_bangla() + (exoPlayer != null && (playerControl.isPlaying()) ? " - গান চলছে" : " - গান থামানো হয়েছে"));
        }
        else
        {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle() + (exoPlayer != null && (playerControl.isPlaying()) ? " - is playing" : " - is paused"));
        }

        notificationView.setViewVisibility(R.id.not_stop, (exoPlayer != null && (playerControl.isPlaying())) ? View.GONE : View.VISIBLE);
        notificationView.setImageViewResource(R.id.not_play, (exoPlayer != null && (playerControl.isPlaying())) ? R.drawable.pause_icon : R.drawable.play_icon);

        Intent intent = new Intent(MyApp.getAppContext(), MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(MyApp.getAppContext(), 0, intent, 0);


      //  Bitmap bitmap = getBitmapFromURL(url);

        not = builder
                .setSmallIcon(R.drawable.sync_icon)
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .setContent(notificationView)
                .setPriority( NotificationCompat.PRIORITY_MIN)
                .build();


       /* notificationTarget = new NotificationTarget(
                context,
                notificationView,
                R.id.albumimage_Imageview,
                not, NotificationID.getID());

        Glide.with( context.getApplicationContext() ) // safer!
                //.load(true)
                .asBitmap()
                .into( notificationTarget );*/

        not.contentView = notificationView;

        intent = new Intent(MyApp.getAppContext(), MusicService.class);
        intent.setAction(PREV_ACTION);
        PendingIntent pPrev = PendingIntent.getService(MyApp.getAppContext(), 0, intent, 0);

        intent = new Intent(MyApp.getAppContext(), MusicService.class);
        intent.setAction(PLAY_ACTION);
        PendingIntent pPlay = PendingIntent.getService(MyApp.getAppContext(), 0, intent, 0);

        intent = new Intent(MyApp.getAppContext(), MusicService.class);
        intent.setAction(NEXT_ACTION);
        PendingIntent pNext = PendingIntent.getService(MyApp.getAppContext(), 0, intent, 0);

        intent = new Intent(MyApp.getAppContext(), MusicService.class);
        intent.setAction(STOPFOREGROUND_ACTION);
        PendingIntent pStop = PendingIntent.getService(MyApp.getAppContext(), 0, intent, 0);

        notificationView.setOnClickPendingIntent(R.id.not_play, pPlay);

        notificationView.setOnClickPendingIntent(R.id.not_stop, pStop);

        notificationView.setOnClickPendingIntent(R.id.not_next, pNext);

        notificationView.setOnClickPendingIntent(R.id.not_prev, pPrev);

       /* // set big content view for newer androids
        if (android.os.Build.VERSION.SDK_INT >= 16) {
            not.bigContentView = notificationView;
        }*/


        mNotificationManager = (NotificationManager) MyApp.getAppContext().getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(NOTIFY_ID, not);

        //startForeground(NOTIFY_ID, not);
    }

    private void modifyNotification() {

        if (notificationView == null)
            return;

        languageStatus=new LanguageStatusCheck().checkLanguage(context);

        Log.e("NOTIFICATION_STATUS", "___________________"+"modifyNotification Notification");

        if(languageStatus.equals("BN")) {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle_bangla() + (exoPlayer != null && (playerControl.isPlaying()) ?  " - গান চলছে" : " - গান থামানো হয়েছে"));
        }
        else {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle() + (exoPlayer != null && (playerControl.isPlaying()) ? " - is playing" : " - is paused"));
        }
        notificationView.setViewVisibility(R.id.not_stop, (exoPlayer != null && (playerControl.isPlaying())) ? View.GONE : View.VISIBLE);
        notificationView.setImageViewResource(R.id.not_play, (exoPlayer != null && (playerControl.isPlaying())) ? R.drawable.pause_icon : R.drawable.play_icon);


        not.contentView = notificationView;


        mNotificationManager.notify(NOTIFY_ID, not);
    }

    private void modifyNotificationWhenSongInEnded()
    {

        if (notificationView == null)
            return;

        languageStatus=new LanguageStatusCheck().checkLanguage(context);
        Log.e("NOTIFICATION_STATUS", "___________________"+"modifyNotificationWhenSongInEnded Notification");

        if(languageStatus.equals("BN")) {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle_bangla() + (exoPlayer != null && (playerControl.isPlaying()) ?  " - গান চলছে" : " - গান থামানো হয়েছে"));
        }
        else {
            notificationView.setTextViewText(R.id.songname_text, runningSong.getTitle() + (exoPlayer != null && (playerControl.isPlaying()) ? " - is playing" : " - is paused"));
        }
        notificationView.setViewVisibility(R.id.not_stop, View.VISIBLE);

        notificationView.setImageViewResource(R.id.not_play,R.drawable.play_icon);


        not.contentView = notificationView;


        mNotificationManager.notify(NOTIFY_ID, not);
    }


    private void saveSongStatus(int id, String action, int status) {
        DbManager db = new DbManager(MyApp.getAppContext());
        MoSongCount s = new MoSongCount();
        s.setSongId(id);
        s.setAction(action);
        s.setStatus(status);
        s.setLastMod(CommonFunc.getCurrentTime());
        db.addSongCount(s);
    }

    @Override
    public void onTimelineChanged(Timeline timeline, Object manifest) {

    }

    @Override
    public void onTracksChanged(TrackGroupArray trackGroups, TrackSelectionArray trackSelections) {

    }

    @Override
    public void onLoadingChanged(boolean isLoading) {

    }

    @Override
    public void onPlayerStateChanged(boolean playWhenReady, int playbackState) {


        if (playbackState == ExoPlayer.STATE_READY && !flag) {
            {
                if (myHandler != null) {
                   // Log.e("ExoPlayer", "handler Reset");
                    myHandler.removeCallbacks(null);
                }
                myHandler = new Handler();
                flag = true;

                playerState = STATE_PLAYING;
                isRunning = true;

                playerControl.start();
                prepareNotification();

                if (iMusic != null) {
                    iMusic.onUpdate(exoPlayer, runningSong);
                }

                startBufferUpdatingTask();
            }
        }
        if (playbackState == ExoPlayer.STATE_BUFFERING) {
           // Log.e("TAG", "STATE_BUFFERING");
        }
        if (playbackState == ExoPlayer.STATE_ENDED) {
           // Log.e("TAG", "STATE_ENDED");

            stopBufferUpdatingTask();
            modifyNotificationWhenSongInEnded();
            playerState = MusicService.STATE_STOP;
            //Toast.makeText(context, "STATE_ENDED", Toast.LENGTH_SHORT).show();

            if (exoPlayer.getCurrentPosition() > 0) {

                if (isRepeat) {
                    //mp.reset();
                    ExoPlayerReset();
                    playNext();
                    //Log.e("MusicPlayer", ": nextphase");

                   // Log.e("MusicPlayer", ": next");
                    if (iMusic != null) {
                        iMusic.onUpdate(exoPlayer, runningSong);
                    }
                }
                else
                {
                    if (iMusic != null) {
                        iMusic.onUpdate(exoPlayer, runningSong);
                    }

                }

            } else {

                if (iMusic != null) {
                    iMusic.onUpdate(exoPlayer, runningSong);
                }

            }

        }

    }

    @Override
    public void onPlayerError(ExoPlaybackException error) {

    }

    @Override
    public void onPositionDiscontinuity() {

    }

    @Override
    public void onPlaybackParametersChanged(PlaybackParameters playbackParameters) {

    }

    void startBufferUpdatingTask() {
        bufferRunnable.run();
    }

    void stopBufferUpdatingTask() {
        if (myHandler != null) {
            myHandler.removeCallbacks(bufferRunnable);
        }
    }

    public void ExoPlayerReset() {
        if (exoPlayer != null) {
            bandwidthMeter = new DefaultBandwidthMeter();
            audioTrackSelectionFactory = new AdaptiveTrackSelection.Factory(bandwidthMeter);
            trackSelector = new DefaultTrackSelector(audioTrackSelectionFactory);
            exoPlayer = ExoPlayerFactory.newSimpleInstance(getApplicationContext(), trackSelector);
            playerControl = new ExoPlayerControl(exoPlayer);
        }

    }

    public class MyBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }

    }



}
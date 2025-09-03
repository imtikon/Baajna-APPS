package baajna.scroll.owner.mobioapp.fragment;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.mobioapp.baajna.R;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdMusicPlayer;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.interfaces.IMusic;
import baajna.scroll.owner.mobioapp.interfaces.OnUpdateUI;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.SimpleDividerItemDecoration;
import baajna.scroll.owner.mobioapp.utils.TimeConverter;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Jewel on 1/24/2016.
 */
public class FragMusicPlayer extends Fragment implements View.OnClickListener, OnUpdateUI, IMusic {
    public static FragMusicPlayer instance;
    public LinearLayout layLoop, layPrev, layPlay, layNext, layShuffle;
    public ImageView imgPlay, imgNext, imgPrev, imgShuffle, imgLoop;
    public TextView tvTitle, tvCTime, tvTTime;
    public SeekBar seekBar;
    int count;
    private View view;
    public static ArrayList<MoSong> songList;
    private RecyclerView recyclerView;
    private AdView mAdView;
    private DbManager myDb;
    public static AdMusicPlayer adapter;
    //private Handler handler;
    private boolean isShuffle = false;
    private boolean isRepeat = false, isEditable=true;
    private int currentSong;
    private MoSong runningSong;
    private boolean isPlayingSong;
    private  boolean flag=false;
    public boolean editMode=false;


    private String lastId,lastSongPos;

    //public static boolean isPaused=true;

    private int runningSongId;
    private MusicService musicService;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            musicService = ((MusicService.MyBinder) service).getService();
            setListner();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            musicService = null;
        }
    };

    public static FragMyPlaylist getInstance() {
        FragMyPlaylist fragMyPlaylist = new FragMyPlaylist();
        return fragMyPlaylist;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_music_player, container, false);

        init();
        instance=this;
        return view;
    }


    @Override
    public void onResume() {
        super.onResume();
        Intent intent = new Intent(getContext(), MusicService.class);
        getContext().startService(intent);
        getContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        prepareList();
    }

    @Override
    public void onPause() {
        super.onPause();
        getContext().unbindService(serviceConnection);

    }

    private void setListner() {
        musicService.setUpdateInterface(this);
    }

    private void init() {
        //retrieve list view


        recyclerView = (RecyclerView) view.findViewById(R.id.recycler_view_music);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        //recyclerView.addItemDecoration(new SpacesItemDecoration(30));
        recyclerView.addItemDecoration(new SimpleDividerItemDecoration(getContext()));
        adapter = new AdMusicPlayer(getContext()) {
            @Override
            public void onClickItem(View view, int position) {
                //musicService.setSong(position);
                //musicService.playPause();

                if(editMode==false) {
                    musicService.playSong(position);

                    //for google analytics
                    MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, songList.get(position).getTitle(), Globals.PLAY);

                    //  MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                    //    Toast.makeText(getActivity(), "Paly Song", Toast.LENGTH_SHORT).show();

                    //initialLoadingImage();
                    MainActivity.instance.imgEditTag = true;
                }
                else {
                    customToast(getString(R.string.edit_mode));
                }

            }
        };
        recyclerView.setAdapter(adapter);


        //instantiate list
        songList = new ArrayList<MoSong>();

        tvTitle = (TextView) view.findViewById(R.id.tv_player_title);
        tvCTime = (TextView) view.findViewById(R.id.tv_player_ctime);
        tvTTime = (TextView) view.findViewById(R.id.tv_player_ttime);
        seekBar = (SeekBar) view.findViewById(R.id.seekBar);

        layLoop = (LinearLayout) view.findViewById(R.id.lay_player_loop);
        layPrev = (LinearLayout) view.findViewById(R.id.lay_player_prev);
        layPlay = (LinearLayout) view.findViewById(R.id.lay_player_play);
        layNext = (LinearLayout) view.findViewById(R.id.lay_player_next);
        layShuffle = (LinearLayout) view.findViewById(R.id.lay_player_shuffle);

        imgPlay = (ImageView) view.findViewById(R.id.img_player_play);
        imgPrev = (ImageView) view.findViewById(R.id.img_player_prev);
        imgNext = (ImageView) view.findViewById(R.id.img_player_next);
        imgShuffle = (ImageView) view.findViewById(R.id.img_player_shuffle);
        imgLoop = (ImageView) view.findViewById(R.id.img_player_loop);

        mAdView = (AdView) view.findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        // Start loading the ad in the background.
        mAdView.loadAd(adRequest);

        imgPlay.setOnClickListener(this);
        imgPrev.setOnClickListener(this);
        imgNext.setOnClickListener(this);
        imgShuffle.setOnClickListener(this);
        imgLoop.setOnClickListener(this);

        layPlay.setOnClickListener(this);
        layPrev.setOnClickListener(this);
        layNext.setOnClickListener(this);
        layShuffle.setOnClickListener(this);
        layLoop.setOnClickListener(this);


        seekBar.setClickable(false);


        prepareList();

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser)
                    musicService.seek(progress);
                seekBar.getProgress();
                Log.d("Current Progress = ", " " + progress);
                //Log.d("Sajal","Progress"+seekBar.getProgress());
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        ((MainActivity) getActivity()).setOnUpdateUI(this);
    }

    private void updateMusicPlayer() {
        Log.e("Jewel_vai", "update call updateMusicPlayer");
        if(runningSong==null) {
            initialLoadingImage();
            return;
        }

        if (MusicService.playerState == MusicService.STATE_PLAYING && MusicService.exoPlayer != null) {

            tvTTime.setText(TimeConverter.getTime(musicService.exoPlayer.getDuration()));
            tvCTime.setText(TimeConverter.getTime(MusicService.exoPlayer.getCurrentPosition()));

            seekBar.setMax((int) MusicService.exoPlayer.getDuration());
            seekBar.setProgress((int) MusicService.exoPlayer.getCurrentPosition());

            imgPlay.setEnabled(true);
            imgPlay.clearAnimation();
            imgPlay.setBackgroundResource(R.drawable.pause_icon);

            Log.e("STAG SeekBar","______________"+seekBar.getProgress()+"");
            Log.e("STAG SeekBar max","______________"+((seekBar.getMax()) * 70) / 100+"");

            if ((seekBar.getProgress() >= ((seekBar.getMax()) * 70) / 100)) {
                count++;

                Log.e("STAG SeekBar if","______________"+seekBar.getProgress()+"");

            }
            flag=false;
        } else if (MusicService.playerState == MusicService.STATE_NOT_READY && !flag) {
            flag=true;
            Log.d("AAAA", " not ready");
            imgPlay.setBackgroundResource(R.drawable.loading);
            RotateAnimation anim = new RotateAnimation(0.0f, 360.0f , Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(Animation.INFINITE);
            anim.setDuration(3000);
            imgPlay.setAnimation(anim);
            imgPlay.startAnimation(anim);
            imgPlay.setEnabled(false);

        } else if (MusicService.playerState == MusicService.STATE_PAUSE) {
            Log.e("Jewel", " pause");
            //imgPlay.clearAnimation();
            imgPlay.setBackgroundResource(R.drawable.play_icon);
            imgPlay.setEnabled(true);
            //imgPlay.clearAnimation();

        } else if (MusicService.playerState == MusicService.STATE_STOP) {
            Log.d("Jewel", " Stop");
            imgPlay.clearAnimation();
            imgPlay.setBackgroundResource(R.drawable.play_icon);
            imgPlay.setEnabled(true);

        }


        if(runningSongId!=runningSong.getId()) {
            runningSongId=runningSong.getId();
            adapter.notifyDataSetChanged();
        }
    }


    @Override
    public void onClick(View v) {
        Intent startIntent;
        switch (v.getId()) {
            case R.id.img_player_play:

                if(songList.size()<=0)
                {
                    customToast(getString(R.string.playlist_status));
                }
                else {

                 /*   //for google analytics
                    MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, songList.get().getTitle(), Globals.PLAY);
*/
                    startIntent = new Intent(getActivity(), MusicService.class);
                    startIntent.setAction(MusicService.PLAY_ACTION);
                    getActivity().startService(startIntent);
                }


                break;
            case R.id.img_player_next:
                MainActivity.instance.imgEditTag=true;
                startIntent = new Intent(getActivity(), MusicService.class);
                startIntent.setAction(MusicService.NEXT_ACTION);
                Log.e("NEXT_ACTION","NEXT_ACTION");
                getActivity().startService(startIntent);
                break;
            case R.id.img_player_prev:
                MainActivity.instance.imgEditTag=true;
                startIntent = new Intent(getActivity(), MusicService.class);
                startIntent.setAction(MusicService.PREV_ACTION);
                getActivity().startService(startIntent);
                break;
            case R.id.img_player_shuffle:

                    if(musicService==null)
                        return;
                    musicService.shuffle=!musicService.shuffle;
                imgShuffle.setImageResource(musicService.shuffle ? R.drawable.shuffle_icon : R.drawable.shuffle_icon_inactive);
                break;
            case R.id.img_player_loop:

                if(musicService==null)
                    return;
                musicService.isRepeat=!musicService.isRepeat;
                imgLoop.setImageResource(musicService.isRepeat ? R.drawable.loop_icon : R.drawable.loop_icon_active);
                break;
                /*if(isRepeat){
                    isRepeat = false;
                    //Toast.makeText(getContext(), "Repeat is OFF", Toast.LENGTH_SHORT).show();
                    imgLoop.setImageResource(R.drawable.loop_icon);
                }
                else{
                    // make repeat to true
                    isRepeat = true;
                    //Toast.makeText(getContext(), "Repeat is ON", Toast.LENGTH_SHORT).show();
                    // make shuffle to false
                    isShuffle = false;
                    imgLoop.setImageResource(R.drawable.loop_icon_active);
                    imgShuffle.setImageResource(R.drawable.shuffle_icon);
                }*/



        }
    }


    private void prepareList() {
        //get songs from device
        getSongList();

        //create and set adapter
        //adapter.setSongs(songList, false);

        //start music service
        //startMusicService();
    }


    //method to retrieve song info from device
    public void getSongList() {

        myDb = new DbManager(getActivity());
        songList = myDb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
        myDb.close();

        //Here newly adapter is called because notifyDataSetChanged() does not appropriately work in prepareList() Method
        adapter.setSongs(songList, false);

        Log.e("SONG_LIST",songList.size()+"");
    }


    @Override
    public void onDestroy() {
        super.onDestroy();

    }


    @Override
    public void updateUI(final View imgEdit, final View btnSave, final View btnCancel) {
        getSongList();
        recyclerView.setAdapter(adapter);
        if(!isPlayingSong){

            adapter.setSongs(songList, false);
            isPlayingSong=true;
        }

        imgEdit.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View v) {

                                           imgEdit.setVisibility(View.GONE);
                                           btnSave.setVisibility(View.VISIBLE);
                                           btnCancel.setVisibility(View.VISIBLE);
                                           adapter.setSongs(songList, true);
                                           recyclerView.setAdapter(adapter);
                                           editMode=true;
                                       }


                                   }

        );


        btnCancel.setOnClickListener(new View.OnClickListener()

                                     {
                                         @Override
                                         public void onClick(View v) {
                                             getSongList();
                                             adapter.setSongs(songList, false);
                                             recyclerView.setAdapter(adapter);
                                             btnCancel.setVisibility(View.GONE);
                                             btnSave.setVisibility(View.GONE);
                                             imgEdit.setVisibility(View.VISIBLE);
                                             Globals.deletedSongIds = new ArrayList<Integer>();
                                             editMode=false;
                                         }
                                     }

        );

        btnSave.setOnClickListener(new View.OnClickListener()

                                   {
                                       @Override
                                       public void onClick(View v) {
                                           adapter.setSongs(songList, false);
                                           recyclerView.setAdapter(adapter);
                                           btnCancel.setVisibility(View.GONE);
                                           btnSave.setVisibility(View.GONE);
                                           imgEdit.setVisibility(View.VISIBLE);
                                           Log.d("Jewel", Globals.deletedSongIds.size() + " si");
                                           DbManager db = new DbManager(getContext());
                                           for (int id : Globals.deletedSongIds)
                                               db.removeFromPlaylist(id, 0);
                                           db.close();
                                           editMode=false;
                                       }
                                   }

        );
        if (MusicService.songPosn != currentSong) {

            currentSong = MusicService.songPosn;
            prepareList();

        }
    }


    @Override
    public void onUpdate(SimpleExoPlayer exoPlayer, MoSong runningSong) {

        this.runningSong = runningSong;
        updateMusicPlayer();
        try {
            ((MainActivity) getContext()).prepareBottomPlayer(runningSong);
        } catch (Exception e) {

        }

    }


    public void initialLoadingImage()
    {
        if (MusicService.playerState == MusicService.STATE_NOT_READY && !flag) {
            flag=true;
            imgPlay.setBackgroundResource(R.drawable.loading);
            RotateAnimation anim = new RotateAnimation(0.0f, 360.0f , Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(Animation.INFINITE);
            anim.setDuration(3000);
            imgPlay.setAnimation(anim);
            imgPlay.startAnimation(anim);
            imgPlay.setEnabled(false);

        }
    }

    public void customToast(String text)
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
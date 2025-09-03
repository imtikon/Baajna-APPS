package baajna.scroll.owner.mobioapp.adapter;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import baajna.scroll.owner.mobioapp.activity.LoginActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivityView;
import baajna.scroll.owner.mobioapp.activity.SubscriptionActivity;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.fragment.FragMusicPlayer;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.MyCallback;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Sajal on 1/12/2016.
 */
public class AdExpandableListGenre extends BaseExpandableListAdapter {


    private Context _context;
    private List<MoSong> _listDataHeader;
    private HashMap<String, List<String>> _listDataChild; //child data in format of header title
    private LayoutInflater infalInflater;
    private MusicService musicService;
    private String language;

    public AdExpandableListGenre(Context context, List<MoSong> listDataHeader, HashMap<String, List<String>> listDataChild, MusicService musicService) {
        this._context = context;
        this._listDataHeader = listDataHeader;
        this._listDataChild = listDataChild;
        this.musicService=musicService;
        infalInflater=LayoutInflater.from(_context);
        language=new LanguageStatusCheck().checkLanguage(_context);
    }


    public void addListItemToAdapter(List<MoSong> list) {
        //Add list to current array list of data
        _listDataHeader.addAll(list);
        //Notify UI
        this.notifyDataSetChanged();
    }
    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return 1;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public View getChildView(final int groupPosition, final int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {



        if (convertView == null) {
            convertView = infalInflater.inflate(R.layout.row_child_list_song, null);
        }

        Button buttonSongPlay = (Button) convertView.findViewById(R.id.tv_play_song);
        Button buttonSongQueue = (Button) convertView.findViewById(R.id.tv_queue_song);
        Button buttonSongLike = (Button) convertView.findViewById(R.id.tv_like_song);

        buttonSongPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DbManager mydb = new DbManager(_context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);
                playList.setSongId(_listDataHeader.get(groupPosition).getId());
                long result = mydb.addToPlaylist(playList);
                ArrayList<MoSong>songs = mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                MusicService.songPosn = MusicService.songs.size() - 1;
                mydb.close();
               // songs = MusicService.songs;
                if(CommonFunc.isInternetOn(_context)) {
                for (int i = 0; i < songs.size(); i++) {
                    if (playList.getSongId() == songs.get(i).getId()) {
                        MusicService.songPosn = i;
                        break;
                    }
                }

                    Log.e("INTERNET","on");
                    CommonFunc.showMessage(_context, "Added to player");
                   // MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                    musicService.playSong(MusicService.songPosn);

                    //for google analytics
                    MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList,  _listDataHeader.get(groupPosition).getTitle(),Globals.PLAY);
                }
                else{
                    Log.e("INTERNET","off");
                    CommonFunc.showMessage(_context,"Internet connection is not available");

                }

            }
        });




        buttonSongQueue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList,  _listDataHeader.get(groupPosition).getTitle(),Globals.ADD_TO_QUEUE);

                DbManager mydb = new DbManager(_context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);
                playList.setSongId(_listDataHeader.get(groupPosition).getId());
                long result = mydb.addToPlaylist(playList);
                MusicService.songs = mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                mydb.close();
                Context context= MyApp.getAppContext();
                LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot =inflater.inflate(R.layout.custom_toast, null);

                Toast customtoast=new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
                //Toast.makeText(_context, "Added player Queue", Toast.LENGTH_LONG).show();


            }
        });
        buttonSongLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context= MyApp.getAppContext();
                LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot =inflater.inflate(R.layout.custom_toast_like, null);

                Toast customtoast=new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
            }
        });


        return convertView;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return 1;
    }


    @Override
    public MoSong getGroup(int groupPosition) {
        return this._listDataHeader.get(groupPosition);
    }


    @Override
    public int getGroupCount() {
        return this._listDataHeader.size();
    }


    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }


    @Override
    public View getGroupView(final int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        final String headerTitle;
        final String artistTitle;
        final String albumTitle;

        if(language.equals("BN"))
        {
            headerTitle = getGroup(groupPosition).getTitle_bangla();
            artistTitle=getGroup(groupPosition).getArtist_name_Bangla();
            albumTitle=getGroup(groupPosition).getAlbum_name_Bangla();
        }
        else
        {
            headerTitle = getGroup(groupPosition).getTitle();
            artistTitle=getGroup(groupPosition).getArtist_name();
            albumTitle=getGroup(groupPosition).getAlbum_name();
        }




        final MoSong selectedSong = _listDataHeader.get(groupPosition);
        if (convertView == null) {
            convertView = infalInflater.inflate(R.layout.row_songlist_genre_view, parent,false);
        }

        TextView lblListHeader = (TextView) convertView.findViewById(R.id.tv_song_title);
        TextView lblListArtist=(TextView) convertView.findViewById(R.id.tv_artist_title);
                ((TextView) convertView.findViewById(R.id.tv_song_serial)).setText(groupPosition + 1 + "");
        lblListHeader.setTypeface(null, Typeface.BOLD);
        lblListHeader.setText(headerTitle);
        lblListArtist.setText(artistTitle+"-"+albumTitle);



        //ImageView imgSongDetails = (ImageView) convertView.findViewById(R.id.img_song_details);
        LinearLayout laySongDetails= (LinearLayout) convertView.findViewById(R.id.lay_song_details);


        laySongDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //for google analytics
                Utils.setEventList(Globals.SINGLE_SONG_ACTIVITY);

                MoSong song=_listDataHeader.get(groupPosition);
                //((MainActivity)_context).replaceFrag(FragSingleSong.getInstance(song.getId()), song.getTitle());
                _context.startActivity(new Intent(_context, SingleSongActivityView.class).putExtra("song_id", song.getId()));
            }
        });

        final ImageView imgSongDownload = (ImageView) convertView.findViewById(R.id.img_song_download);
        final LinearLayout laySongDownload= (LinearLayout) convertView.findViewById(R.id.lay_song_download);

        if(_listDataHeader.get(groupPosition).isDownloadedActive()) {
            imgSongDownload.setImageResource(R.drawable.download_512_active);
        } else {
            imgSongDownload.setImageResource(R.drawable.download_512);
        }

        laySongDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                if(_listDataHeader.get(groupPosition).isDownloadedActive()) {
                    _listDataHeader.get(groupPosition).setIsDownloadedActive(false);
                    //update field in DB -> false
                } else {
                    _listDataHeader.get(groupPosition).setIsDownloadedActive(true);
                    //update field in DB-> true
                }

                AdExpandableListGenre.this.notifyDataSetChanged();

                if (InternetConnectivity.isConnectedToInternet(_context)) {

                    if (Globals.isStoragePerGranted) {

                        if (!new PreferenceUtil(_context).isLogin()) {
                            FragMusicPlayer.instance.customToast("Please Login First");
                            //Toast.makeText(context, "Please Login First", Toast.LENGTH_SHORT).show();
                            _context.startActivity(new Intent(_context, LoginActivity.class).putExtra("isMenu", true));
                        } else {

                            if (!new Utils().getSharedPref(Globals.USER_ID).equals("na")) {
                                // CommunicationLayer.getInstance().getDownloadFile(moSong.getId() + "");
                                Log.e("Sajal", "Else");
                                CommunicationLayer.getUserStatusNew(_context, new MyCallback() {
                                    @Override
                                    public void onUpdate(String status) {
                                        Log.e("Sajal", "Status:" + status);
                                        Log.e("Status","___________________"+status);
                                        if (status.equals("1")) {
                                            // able to download
                                            CommunicationLayer.getInstance().getDownloadFile(selectedSong.getId() + "");

                                            //for google analytics
                                            MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList,  _listDataHeader.get(groupPosition).getTitle(),Globals.DOWNLOAD);


                                        } else {
                                            _context.startActivity(new Intent(_context, SubscriptionActivity.class));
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


                if(!InternetConnectivity.isConnectedToInternet(_context)){
                    Toast.makeText(_context,"Please turn on your internet",Toast.LENGTH_SHORT).show();
                    imgSongDownload.setImageResource(R.drawable.download_512);
                }

            }
        });



        return convertView;
    }


    @Override
    public boolean hasStableIds() {
        return true;
    }


    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    public  boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(_context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {

                return true;
            } else {


                ActivityCompat.requestPermissions((Activity) _context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                return false;
            }
        }
        else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }


    }



}

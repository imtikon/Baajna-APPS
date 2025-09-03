package baajna.scroll.owner.mobioapp.fragment;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.app.Fragment;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdExpandableList;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.AlphaForeGroundColorSpan;
import baajna.scroll.owner.mobioapp.utils.BlurTransformation;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.ScrollViewHelper;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Sajal on 6/30/2016.
 */
public class FragExpandableAlbumNew extends Fragment {

    MoAlbum album;
    AdExpandableList listAdapter;
    ExpandableListView expandableListView;
    private ProgressBar progressBar;
    List<MoSong> listDataHeader;
    ImageView imgSongDetails,imgButton;
    Button btnPlay;
    ImageView img_Expandable, img_Expandable_Blur;
    LinearLayout lay_song_download, lay_song_details;
    private int lastExpandedPosition = -1, albumId, type;
    private HashMap<String, List<String>> listDataChild;
    private View view;
    private String language;
    /**
     * Alpha Toolbar
     **/
    private AlphaForeGroundColorSpan mAlphaForegroundColorSpan;
    private SpannableString mSpannableString;
    private Context context;
    private static final String TYPE = "type", ALBUM = "album_id";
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

    public static FragExpandableAlbumNew getInstance(int albumId, int type) {
        FragExpandableAlbumNew fragExpandable = new FragExpandableAlbumNew();
        Bundle bundle = new Bundle();
        bundle.putInt(ALBUM, albumId);
        bundle.putInt(TYPE, type);
        fragExpandable.setArguments(bundle);
        return fragExpandable;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_expandable_list_frag_album, container, false);
        context = getActivity();

        // for google analytics
        Utils.addScreenViewOnGoogleAnalytics(Globals.NEW_RELEASE);
        init();

        return view;
    }


    @Override
    public void onResume() {
        super.onResume();

        Intent intent = new Intent(getContext(), MusicService.class);
        intent.setAction(MusicService.NORMAL_ACTION);
        getContext().startService(intent);
        getContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onPause() {
        super.onPause();
        getContext().unbindService(serviceConnection);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // NavUtils.navigateUpFromSameTask(this);

            getActivity().finish();


        }

        return super.onOptionsItemSelected(item);
    }
    private void init() {
        // get the listview
        musicService = ((MainActivity) getContext()).musicService;
        context=getActivity();
        expandableListView = (ExpandableListView)view.findViewById(R.id.exp_list_view);
        progressBar = (ProgressBar) view.findViewById(R.id.progressBar);
        img_Expandable = (ImageView)view.findViewById(R.id.img_expandable_album);
        img_Expandable_Blur=(ImageView)view.findViewById(R.id.img_expandable_album_blur);
        imgSongDetails = (ImageView) view.findViewById(R.id.img_song_details);
        lay_song_download = (LinearLayout) view.findViewById(R.id.lay_song_download);
        lay_song_details = (LinearLayout) view.findViewById(R.id.lay_song_details);
        btnPlay= (Button) view.findViewById(R.id.btn_play_all);
        //imgButton= (ImageView) view.findViewById(R.id.btn_play_all);
        language=new LanguageStatusCheck().checkLanguage(context);

        listDataHeader = new ArrayList<MoSong>();
        listDataChild = new HashMap<String, List<String>>();

        albumId = getArguments().getInt(ALBUM);
        type = getArguments().getInt(TYPE);
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, album.getTitle() ,Globals.PLAY_ALL);

                musicService = ((MainActivity) context).musicService;
                getDBData();

                DbManager db = new DbManager(context);
                ArrayList<MoSong> songs = db.getSongsByAlbum(albumId);
                ArrayList<MoPlayList> playLists = new ArrayList<MoPlayList>();
                MoPlayList playList;
                for (int i = 0; i < songs.size(); i++) {
                    playList = new MoPlayList();
                    playList.setId(0);
                    playList.setSongId(songs.get(i).getId());
                    playLists.add(playList);
                }
                db.addPlayLists(playLists);
                MusicService.songs = db.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                db.close();

                for (int i = 0; i < MusicService.songs.size(); i++) {
                    Log.d("SajalSong", ": " + songs.get(0).getId());
                    if (songs.get(0).getId() == MusicService.songs.get(i).getId()) {
                        Log.d("SajalSong", ": " + songs.get(0).getId());
                        //Log.d("SajalSong",": "+songs.get(i).getId());
                        MusicService.songPosn = i;
                        break;
                    }
                }
                //MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                if (musicService.isRunning) {
                    musicService.playSong(MusicService.songPosn);
                } else {
                    Intent startIntent = new Intent(context, MusicService.class);
                    startIntent.setAction(MusicService.MAIN_ACTION);
                    context.startService(startIntent);
                }
                //Toast.makeText(MyApp.getAppContext(), "Added to music player", Toast.LENGTH_LONG).show();
                Context context = MyApp.getAppContext();
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot = inflater.inflate(R.layout.custom_toast_player, null);

                Toast customtoast = new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
                //popupWindow.dismiss();
            }
        });
        getDBData();

        //Toolbar toolbar = (Toolbar) view.findViewById(R.id.toolbar);
        //((AppCompatActivity)getActivity()).setSupportActionBar(toolbar);
        int colors[] = {0xff0099CC, 0xff32CBCC};
        final GradientDrawable cd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);

        String title;
        if(language.equals("BN")){

            title = album.getTitle_Bangla();
        }
        else
        {
            title = album.getTitle();
        }

       // String title = album.getTitle();
        ActionBar actionBar = ((AppCompatActivity)getActivity()).getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setTitle("" + title);
        actionBar.setBackgroundDrawable(cd);

        cd.setAlpha(150);

        ScrollViewHelper scrollViewHelper = (ScrollViewHelper) view.findViewById(R.id.scrollViewHelper);
        scrollViewHelper.setOnScrollViewListener(new ScrollViewHelper.OnScrollViewListener() {

            @Override
            public void onScrollChanged(ScrollViewHelper v, int l, int t, int oldl, int oldt) {
                setTitleAlpha(255 - getAlphaforActionBar(v.getScrollY()));
                cd.setAlpha(getAlphaforActionBar(v.getScrollY()));
            }

            private int getAlphaforActionBar(int scrollY) {
                int minDist = 255, maxDist = 550;
                if (scrollY > maxDist) {

                    return 255;
                } else {
                    if (scrollY < minDist) {
                        return 255;
                    } else {
                        return (int) ((255.0 / maxDist) * scrollY);
                    }
                }
            }


        });

        //getDBData();
        try{
            mSpannableString = new SpannableString(title);
        }
        catch (Exception e){
            Log.e("Exception",":"+e);
        }

        mAlphaForegroundColorSpan = new AlphaForeGroundColorSpan(0xFFFFFF);


        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressBar.getVisibility() != View.VISIBLE)
                progressBar.setVisibility(View.VISIBLE);
            //loadData();
            loadDataNew();
            expandableListView = (ExpandableListView) view.findViewById(R.id.exp_list_view);
            Log.e("MusicService init","______________"+musicService);
            listAdapter = new AdExpandableList(context, listDataHeader, listDataChild, musicService);

            // setting list adapter
            expandableListView.setAdapter(listAdapter);

            setListViewHeight(expandableListView,-1);
            // Listview Group click listener
            expandableListView.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {

                @Override
                public boolean onGroupClick(ExpandableListView parent, View v,
                                            int groupPosition, long id) {

                    setListViewHeight(parent, groupPosition);
                    return false;
                }
            });
        } else {
            prepareListData();
        }


    }

    private void setTitleAlpha(float alpha) {
        if (alpha < 1) {
            alpha = 1;
        }
        mAlphaForegroundColorSpan.setAlpha(alpha);
        mSpannableString.setSpan(mAlphaForegroundColorSpan, 0, mSpannableString.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle(mSpannableString);
    }

    public void btnPlay(){

    }


    private void setListViewHeight(ExpandableListView listView,
                                   int group) {
        listAdapter = (AdExpandableList) listView.getExpandableListAdapter();
        int totalHeight = 0;
        int desiredWidth = View.MeasureSpec.makeMeasureSpec(listView.getWidth(),
                View.MeasureSpec.EXACTLY);

        for (int i = 0; i < listAdapter.getGroupCount(); i++) {

            View groupItem = listAdapter.getGroupView(i, false, null, listView);
            groupItem.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED);
            Log.e("Height_group", ": " + listAdapter.getGroupCount());
            totalHeight += groupItem.getMeasuredHeight()*1.5;


            if (((listView.isGroupExpanded(i)) && (i != group))
                    || ((!listView.isGroupExpanded(i)) && (i == group))) {
                for (int j = 0; j < listAdapter.getChildrenCount(i); j++) {
                    View listItem = listAdapter.getChildView(i, j, false, null,
                            listView);
                    listItem.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED);

                    totalHeight += listItem.getMeasuredHeight()*1.5;
                    //totalHeight += listItem.getHeight();
                }
            }
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        int height = totalHeight
                + (listView.getDividerHeight() * (listAdapter.getGroupCount() - 1));

        Log.e("Height",": " +height);
        if (height < 10)
            height = 200;
        params.height = height;
        listView.setLayoutParams(params);
        listView.requestLayout();

    }


    private void loadData() {

        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("album_id", albumId);
        client.post(Urls.BASE_URL + "index.php/api/song_list", params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                Log.e("SONG_ALBUM", response.toString());
                if (progressBar.getVisibility() == View.VISIBLE)
                    progressBar.setVisibility(View.GONE);
                try {
                    if (CommunicationLayer.parseSongListPostNew(response.toString(), false) == 1) {

                    } else {

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                prepareListData();
            }
        });

    }

    private void loadDataNew() {

        Log.e("Album ID","_____________ "+albumId);
        AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("album_id", albumId);
        client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "purpose_wise_song_list", params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                Log.e("SONG_ALBUM", response.toString());
                if (progressBar.getVisibility() == View.VISIBLE)
                    progressBar.setVisibility(View.GONE);
                try {
                    if (CommunicationLayer.parseSongListPostNew(response.toString(), false) == 1) {

                    } else {

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                prepareListData();
            }
        });

    }
    private void getDBData() {
        DbManager db = new DbManager(getContext());
        album = new MoAlbum();
        album = db.getAlbumCache(albumId);

        if (type == Globals.TYPE_EXP_PLAYLIST) {
            listDataHeader = db.getSongs(albumId);
            Log.e("IF", "header: " + listDataHeader.size());
        } else {
            listDataHeader = db.getSongsByAlbum(albumId);
            Log.e("IF", "header else : " + listDataHeader.size());
        }

        db.close();

    }

    private void prepareListData() {

        getDBData();

        String imgUrlBlur = TextUtils.isEmpty(album.getImgUrl()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ALBUM + album.getImgUrl();

        Picasso
                .with(context)
                .load(imgUrlBlur)
                .transform(new BlurTransformation(context))
                .into(img_Expandable_Blur);

        String imgUrl = TextUtils.isEmpty(album.getImgUrl()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ALBUM + album.getImgUrl();

        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.main_myplaylist)
                .into(img_Expandable);

        Log.e("MusicService prepared","______________"+musicService);
        listAdapter = new AdExpandableList(context, listDataHeader, listDataChild, musicService);

        // setting list adapter
        expandableListView.setAdapter(listAdapter);

        setListViewHeight(expandableListView,-1);
        // Listview Group click listener
        expandableListView.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {

            @Override
            public boolean onGroupClick(ExpandableListView parent, View v,
                                        int groupPosition, long id) {

                setListViewHeight(parent, groupPosition);
                return false;
            }
        });

        // Listview Group expanded listener
        expandableListView.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {

            @Override
            public void onGroupExpand(int groupPosition) {
                if (lastExpandedPosition != -1
                        && groupPosition != lastExpandedPosition) {
                    expandableListView.collapseGroup(lastExpandedPosition);
                }
                lastExpandedPosition = groupPosition;
            }
        });

        // Listview Group collasped listener
        expandableListView.setOnGroupCollapseListener(new ExpandableListView.OnGroupCollapseListener() {

            @Override
            public void onGroupCollapse(int groupPosition) {


            }
        });


        // Listview on child click listener
        expandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {

            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {

                return true;
            }
        });


    }
}

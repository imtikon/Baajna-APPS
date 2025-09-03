package baajna.scroll.owner.mobioapp.activity;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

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

import baajna.scroll.owner.mobioapp.adapter.AdExpandableList;
import baajna.scroll.owner.mobioapp.adapter.AdExpandableListArtist;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.AlphaForeGroundColorSpan;
import baajna.scroll.owner.mobioapp.utils.BlurTransformation;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.ScrollViewHelper;
import baajna.scroll.owner.mobioapp.utils.SparkleApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Sajal on 6/30/2016.
 */
public class ExpandableActivityArtists extends AppCompatActivity {

    MoAlbum album;
    MoGenres genre;
    MoArtist artist;
    AdExpandableListArtist listAdapter;
    ExpandableListView expandableListView;
    private ProgressBar progressBar;
    List<MoSong> listDataHeader;
    ImageView imgSongDetails;
    ImageView img_Expandable,img_Expandable_Blur;
    LinearLayout lay_song_download, lay_song_details;
    private int lastExpandedPosition = -1, albumId, genreId, artistId, type;
    private HashMap<String, List<String>> listDataChild;
    private View view;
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
        setContentView(R.layout.lay_expandable_list_genre);
        context = this;
        init();

    }

    @Override
    public void onResume() {
        super.onResume();
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.NORMAL_ACTION);
        this.startService(intent);
        this.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onPause() {
        super.onPause();
        this.unbindService(serviceConnection);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // NavUtils.navigateUpFromSameTask(this);
            this.finish();

        }
        return super.onOptionsItemSelected(item);
    }
    private void init() {
        // get the listview
        context=this;
        expandableListView = (ExpandableListView)findViewById(R.id.exp_list_view);
        progressBar = (ProgressBar) findViewById(R.id.progressBar);
        img_Expandable = (ImageView)findViewById(R.id.img_expandable_genre);
        img_Expandable_Blur=(ImageView)findViewById(R.id.img_expandable_genre_blur);
        imgSongDetails = (ImageView) findViewById(R.id.img_song_details);
        lay_song_download = (LinearLayout) findViewById(R.id.lay_song_download);
        lay_song_details = (LinearLayout) findViewById(R.id.lay_song_details);
        listDataHeader = new ArrayList<MoSong>();
        listDataChild = new HashMap<String, List<String>>();

        Bundle bundle = getIntent().getExtras();
        if (bundle != null && bundle.containsKey("artist_id")) {
            artistId = bundle.getInt("artist_id");
        }

        getDBData();

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        int colors[] = {0xff0099CC, 0xff32CBCC};
        final GradientDrawable cd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);

        String title = artist.getName();
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setTitle(""+title);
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


        if (InternetConnectivity.isConnectedToInternet(this)) {
            if (progressBar.getVisibility() != View.VISIBLE)
                progressBar.setVisibility(View.VISIBLE);
            loadData();
            expandableListView = (ExpandableListView) findViewById(R.id.exp_list_view);
            listAdapter = new AdExpandableListArtist(context, listDataHeader, listDataChild, musicService);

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
        getSupportActionBar().setTitle(mSpannableString);
    }



    private void setListViewHeight(ExpandableListView listView,
                                   int group) {
        listAdapter = (AdExpandableListArtist) listView.getExpandableListAdapter();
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
        params.put("artist_id", artistId);
        client.post(Urls.BASE_URL + "index.php/api/song_list", params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                Log.e("FRAGExpan", response.toString());
                Log.e("FRAGExpan", "id "+artistId);
                //Log.e("FRAGExpanAlbum", "id "+album.getTitle());
                if (progressBar.getVisibility() == View.VISIBLE)
                    progressBar.setVisibility(View.GONE);
                try {
                    if (CommunicationLayer.parseSongListArtistPost(response.toString(), false) == 1) {
                        if (SparkleApp.getInstance().getSongList() != null) {

                            Globals.playlist = SparkleApp.getInstance().getSongList();

                           /* DbManager mydb = new DbManager(getActivity());
                            mydb.addSongs(SparkleApp.getInstance().getSongList());
                            mydb.close();*/

                        } else {

                        }
                    }
                    else
                    {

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
        DbManager db = new DbManager(this);
        artist = new MoArtist();
        artist = db.getArtist(artistId);
        if (type == Globals.TYPE_EXP_PLAYLIST) {
            listDataHeader = db.getSongs(artistId);
        } else
        {
            listDataHeader = db.getSongsByArtist(artistId);
        }

        db.close();

    }

    private void prepareListData() {

        getDBData();

        String imgUrlBlur = TextUtils.isEmpty(artist.getImge()) ? Urls.BASE_URL + Urls.IMG_ARTIST + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ARTIST + artist.getImge();

        Picasso
                .with(context)
                .load(imgUrlBlur)
                .transform(new BlurTransformation(context))
                .into(img_Expandable_Blur);

        String imgUrl = TextUtils.isEmpty(artist.getImge()) ? Urls.BASE_URL + Urls.IMG_ARTIST + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ARTIST + artist.getImge();

        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.main_myplaylist)
                .into(img_Expandable);

        listAdapter = new AdExpandableListArtist(context, listDataHeader, listDataChild, musicService);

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

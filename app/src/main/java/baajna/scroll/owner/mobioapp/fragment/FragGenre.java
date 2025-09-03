package baajna.scroll.owner.mobioapp.fragment;

/**
 * Created by Sajal
 */

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.gson.Gson;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;

import baajna.scroll.owner.mobioapp.activity.LoginActivity;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.activity.SubscriptionActivity;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;

import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.datamodel.MoSubGenre;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.BlurTransformation;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.MyCallback;
import baajna.scroll.owner.mobioapp.utils.SparkleApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

import static android.R.attr.type;
import static com.mobioapp.baajna.R.id.progressBar;

public class FragGenre extends Fragment {
    private static final String GENRE = "genre_id";
    private static final String ALBUM = "album_id";
    private static FragGenre fragArtistSingleView;
    public int genreId, albumId;

    MoGenres moGenres;
    MoSubGenre moSubGenre;
    LinearLayout lay_Album_Top;
    LinearLayout lay_Song_Top;
    ImageView viewAll;
    private LinearLayout mainLay, layTop, layTrend, layMoods, layMidle;
    private RecyclerView recyclerView;
    private ImageView imgArtistCover,img_Artist_Blur;
    private Context context;
    private View view;
    private ProgressBar progressbar;
    private ArrayList<MoAlbum> albumTop;
    private ArrayList<MoSong> songTop;
    private ArrayList<MoGenres> genres;
    private ArrayList<MoSubGenre> subGenres;
    private LayoutInflater inflater;
    private AdView mAdView;
    private FrameLayout rowHome2;
    private Boolean isDownloaded=false;
    private MusicService musicService;
    private int start_count;
    private  String language;

    public static FragGenre getInstance(int genreId) {

        fragArtistSingleView = new FragGenre();
        Bundle bundle = new Bundle();
        bundle.putInt(GENRE, genreId);
        fragArtistSingleView.setArguments(bundle);
        return fragArtistSingleView;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_single_artist, container, false);

        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        //for google analytics
        Utils.addScreenViewOnGoogleAnalytics(Globals.GENRE);

        initViews();
        Log.e("TEST","g:"+genreId);

        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressbar.getVisibility() != View.VISIBLE)
                progressbar.setVisibility(View.VISIBLE);
//            loadData();
            getGenreListOnline();
            getDbData();
            if(songTop.size()!=0)
            {
                prepareDisplay();
                getGenreSonglistOnlineNew();

            }
            else
            {
                getGenreSonglistOnlineNewMethod();
                //prepareDisplay();
            }

            //getSonglistOnline();
//            getGenreSonglistOnline();


        } else {
            prepareDisplay();
        }


    }


    private void initViews() {
        musicService = ((MainActivity) getContext()).musicService;
        context = getActivity();
        inflater = LayoutInflater.from(context);
        language=new LanguageStatusCheck().checkLanguage(context);

        genreId = getArguments().getInt(GENRE);
        Log.e("Sajal", "artist ID : " + genreId);
        albumTop = new ArrayList<>();
        songTop = new ArrayList<>();
        //Toast.makeText(context, ""+genreId, Toast.LENGTH_SHORT).show();

        //albumsMoods = new ArrayList<>();

        progressbar = (ProgressBar) view.findViewById(progressBar);

        mainLay = (LinearLayout) view.findViewById(R.id.layMain);
        imgArtistCover = (ImageView) view.findViewById(R.id.img_artist_view);
        img_Artist_Blur=(ImageView)view.findViewById(R.id.img_artist_background);
        lay_Album_Top = (LinearLayout) view.findViewById(R.id.lay_album_more);
        lay_Song_Top = (LinearLayout) view.findViewById(R.id.lay_more);
        viewAll = (ImageView) view.findViewById(R.id.img_more);

        rowHome2 = (FrameLayout) view.findViewById(R.id.row_albumhome2);

        layTop = new LinearLayout(getContext());
        layTop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layTop.setOrientation(LinearLayout.VERTICAL);

        layMidle = new LinearLayout(getContext());
        layMidle.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layMidle.setOrientation(LinearLayout.VERTICAL);

        layTrend = new LinearLayout(getContext());
        layTrend.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layTrend.setOrientation(LinearLayout.VERTICAL);

        mainLay.addView(layMidle);
        mainLay.addView(layTop);

        mainLay.addView(layTrend);

        mAdView = (AdView) view.findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        // Start loading the ad in the background.
        mAdView.loadAd(adRequest);

//        AdPlayBind addPlay= new AdPlayBind();
//        mAdView.addView(addPlay.BannerFlt("42468241-07D5-4DDA-B0AE-A831D9CA4D4E", "4088796A-01BD-4506-9AD1-31FD5E34DDB5", "61", getContext()));


    }


    public  boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(context,Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {

                return true;
            } else {


                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                return false;
            }
        }
        else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }


    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(grantResults[0]== PackageManager.PERMISSION_GRANTED){
            Globals.isStoragePerGranted=true;
            //resume tasks needing this permission
        }
    }

    private void getGenreListOnline(){
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            Log.e("TEST","g:"+genreId);
            final AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);

            client.post(context,Urls.BASE_URL + "index.php/api/sub_genre_list",params,new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    //progressbar.setVisibility(View.GONE);
                    Gson gson=new Gson();
                    try
                    {
                        MoSubGenre[] genres=gson.fromJson(response.getJSONArray("sub_genre_list").toString(), MoSubGenre[].class);
                        DbManager db=new DbManager(context);
                        db.addSubGenres(new ArrayList<MoSubGenre>(Arrays.asList(genres)));
                        db.close();
                        //prepareDisplay();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }
    }
    /*private void getSonglistOnline(){

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            Log.e("TESTGenre","g:"+genreId);
            final AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);
            //params.put("start",start_count + " ");
            //params.put("sync_time","2014-08-11");
            client.post(context,Urls.BASE_URL + "index.php/api/song_list1",params,new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("SAJAL","GENERESIZE: "+response.toString());
                    progressbar.setVisibility(View.GONE);
                    Gson gson=new Gson();
                    try {
                        MoSong[] songs=gson.fromJson(response.getJSONArray("user_data").toString(), MoSong[].class);
                        //MoSong[] songs=gson.fromJson(response.getJSONArray(""))

                        DbManager db=new DbManager(context);
                        db.addSongs(new ArrayList<MoSong>(Arrays.asList(songs)));
                        db.close();
                        prepareDisplay();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }

    }*/
    private void getGenreSonglistOnline(){

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            Log.e("TESTGenre","g:"+genreId);
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);
            client.post(Urls.BASE_URL + "index.php/api/song_list1", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("FRAGExpan", response.toString());
                    Log.e("FRAGExpan", "id " + genreId);

                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    try {
                        if (CommunicationLayer.parseSongListGenrePost(response.toString(), false) == 1) {
                            if (SparkleApp.getInstance().getSongList() != null) {

                                Globals.playlist = SparkleApp.getInstance().getSongList();

                           /* DbManager mydb = new DbManager(getActivity());
                            mydb.addSongs(SparkleApp.getInstance().getSongList());
                            mydb.close();*/

                            } else {

                            }
                        } else {

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    prepareDisplay();
                }
            });


        }

    }

    private void getGenreSonglistOnlineNew(){

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            Log.e("TESTGenre","g:"+genreId);
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);
            params.put("limit", 10);
            client.post(Urls.BASE_URL + "index.php/api/purpose_wise_song_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                   // Log.e("FRAGExpan", "id " + genreId);

                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    try {
                        if (CommunicationLayer.parseSongListGenrePostNew(response.toString(), false,genreId+"") == 1) {
                            if (SparkleApp.getInstance().getSongList() != null) {

                                Globals.playlist = SparkleApp.getInstance().getSongList();

                           /* DbManager mydb = new DbManager(getActivity());
                            mydb.addSongs(SparkleApp.getInstance().getSongList());
                            mydb.close();*/

                            } else {

                            }
                        } else {

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    //prepareDisplay();
                }
            });


        }

    }

    private void getGenreSonglistOnlineNewMethod(){


        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            Log.e("TESTGenre","g:"+genreId);
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);
            params.put("limit", 10);
            client.post(Urls.BASE_URL + "index.php/api/purpose_wise_song_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                   // Log.e("LLL", response.toString());
                    // Log.e("FRAGExpan", "id " + genreId);

                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    try {
                        if (CommunicationLayer.parseSongListGenrePostNew(response.toString(), false,genreId+"") == 1) {
                            if (SparkleApp.getInstance().getSongList() != null) {

                                Globals.playlist = SparkleApp.getInstance().getSongList();

                           /* DbManager mydb = new DbManager(getActivity());
                            mydb.addSongs(SparkleApp.getInstance().getSongList());
                            mydb.close();*/

                            } else {

                            }
                        } else {

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    prepareDisplay();
                }
            });


        }

    }


    private void loadData() {


        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("genre_id", genreId);

            client.post(Urls.BASE_URL + "index.php/api/sub_genre_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTopAlbumArtistData(response) == 1) {
                        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {
                            AsyncHttpClient client = new AsyncHttpClient();
                            RequestParams params = new RequestParams();
                            params.put("genre_id", genreId);
                            client.post(Urls.BASE_URL + "index.php/api/artist_top_songs", params, new JsonHttpResponseHandler() {
                                @Override
                                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                                    super.onSuccess(statusCode, headers, response);
                                    if (CommunicationLayer.parseTopSongArtistData(response) == 1) {
                                        prepareDisplay();
                                    }
                                }


                            });

                        }
                    }
                }
            });

        }


    }

    private void getDbData()
    {
        moGenres=new MoGenres();
        moSubGenre = new MoSubGenre();
        DbManager db = DbManager.getInstance();
        moGenres = db.getGenre(genreId);
        subGenres = db.getSubGenres(genreId);
        if (type == Globals.TYPE_EXP_PLAYLIST) {
            songTop = db.getSongs(genreId);
            Log.e("SAJAL","top: "+songTop.size());
        } else {
            songTop = db.getSongsByGenres(genreId);
            Log.e("SAJAL","top: "+songTop.size());
        }
        genres=db.getGenres(DbManager.SQL_GENRES);
        start_count=genres.size();
        Log.e("SAJAL","GENERE: "+start_count);
        db.close();

    }

    public void prepareDisplay() {

        getDbData();


        if (subGenres.size() > 0) {

            layTop.addView(prepareTextViewTopAlbums("SUB GENRES"));
            int lenAlbums = subGenres.size();
            if (lenAlbums > 4) {
                lenAlbums = 4;
            }

            for (int i = 0; i < lenAlbums - 1; i = i + 2) {
                MoSubGenre moAlbum1 = new MoSubGenre();
                moAlbum1.setId1(subGenres.get(i).getId());
                moAlbum1.setName1(subGenres.get(i).getName());
                moAlbum1.setName_bn1(subGenres.get(i).getName_bn());
                moAlbum1.setImage1(subGenres.get(i).getImage());

                if ((i + 1) < lenAlbums) {
                    moAlbum1.setId2(subGenres.get(i + 1).getId());
                    moAlbum1.setName2(subGenres.get(i + 1).getName());
                    moAlbum1.setName_bn2(subGenres.get(i + 1).getName_bn());
                    moAlbum1.setImage2(subGenres.get(i + 1).getImage());
                } else {
                    //FrameLayout frameLayout2 = (FrameLayout) view.findViewById(R.id.row_albumhome2);
                    //frameLayout2.setVisibility(view.GONE);

                }
                layTop.addView(prepareViewArtistTopAlbums(moAlbum1));
            }

            //layTop.addView(prepareViewArtistTopAlbums(moAlbum2));
            //layTop.addView(prepareViewArtist(moAlbum3));
            layTop.addView(prepareTextViewInside());
            layTop.addView(prepareMoreViewArtistAlbums());
            layTop.addView(prepareTextViewInside());
            layTop.addView(prepareTextViewTopSongs("TOP SONGS"));
        }


        if (songTop.size() > 0) {

            int lenSongs = songTop.size();
            if (lenSongs > 10) {
                lenSongs = 10;
            }

            for (int i = 0; i < lenSongs; i++) {
                MoSong moSong1 = new MoSong();
                moSong1.setId(songTop.get(i).getId());
                moSong1.setTitle(songTop.get(i).getTitle());
                moSong1.setTitle_bangla(songTop.get(i).getTitle_bangla());
                moSong1.setArtist_name_Bangla(songTop.get(i).getArtist_name_Bangla());
                moSong1.setImgUrl(songTop.get(i).getImgUrl());


                layTrend.addView(prepareViewArtistTopSongs(moSong1));
            }

            layTrend.addView(prepareTextViewInside());

        }

        String imgUrlback = TextUtils.isEmpty(moGenres.getImgUrl()) ? Urls.BASE_URL + Urls.IMG_GENRE_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moGenres.getImgUrl();
        Log.e("SAJAL", "img:" + imgUrlback);
        Picasso
                .with(context)
                .load(imgUrlback)
                .transform(new BlurTransformation(context))
                .into(img_Artist_Blur);

        String imgUrl = TextUtils.isEmpty(moGenres.getImgUrl()) ? Urls.BASE_URL + Urls.IMG_GENRE_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moGenres.getImgUrl();
        Log.e("SAJAL", "img:" + imgUrl);
        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.main_myplaylist)
                .into(imgArtistCover);


        lay_Song_Top.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                Utils.setEventList(Globals.ALL_SONGS);

                if(language.equals("BN")) {
                    //((MainActivity)context).replaceFrag(FragExpandable.getInstance(album.getId(),1),album.getTitle());
                    ((MainActivity) context).replaceFrag(FragExpandableGenre.getInstance(genreId, 1), moGenres.getTitle_Bangla());
                    //context.startActivity(new Intent(context, ExpandableActivityArtists.class).putExtra("artist_id", moArtist.getId()));

                }
                else
                {
                    ((MainActivity) context).replaceFrag(FragExpandableGenre.getInstance(genreId, 1), moGenres.getTitle());
                }
            }
        });

    }

    private TextView prepareTextViewTopAlbums(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.sub_genres);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        tv.setGravity(Gravity.CENTER);
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#F6F6F6"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewTopSongs(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.artist_top_songs);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        tv.setGravity(Gravity.CENTER);
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#F6F6F6"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewblank(String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(10);
        tv.setTextColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return tv;
    }

    private TextView prepareTextViewInside() {
        TextView tv = new TextView(context);
        //tv.setBackgroundColor(context.getResources().getColor(R.color.app_bar));
        tv.setBackgroundColor(Color.parseColor("#d9d9d9"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2));
        return tv;
    }

    private LinearLayout prepareMoreViewArtistAlbums() {
        LinearLayout laymore = (LinearLayout) inflater.inflate(R.layout.row_more, null);
        //laymore.setPadding(0, 10, 0, 10);
        TextView textViewMore = (TextView) laymore.findViewById(R.id.tv_more);
        ImageView imageViewMore = (ImageView) laymore.findViewById(R.id.img_more);
        textViewMore.setTextSize(13);
        textViewMore.setTypeface(Typeface.DEFAULT);
        textViewMore.setTextColor(Color.parseColor("#626262"));
        laymore.setBackgroundResource(R.drawable.btn_press_gradient);

        textViewMore.setText(R.string.all_sub_genres);
        imageViewMore.setImageResource(R.drawable.more_icon);
        laymore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Utils.setEventList(Globals.ALL_SUB_GENRES);

                if(language.equals("BN")) {
                    ((MainActivity) context).replaceFrag(FragSubGenres.getInstance(moGenres.getId()), "সকল সাব জেনার");
                }
                else
                {
                    ((MainActivity) context).replaceFrag(FragSubGenres.getInstance(moGenres.getId()), "All Subgenres");
                }

                Log.d("Sajal", "2 clicked" + genreId);

            }
        });
        return laymore;

    }


    private LinearLayout prepareViewArtistTopAlbums(final MoSubGenre moAlbum) {

        LinearLayout lay = (LinearLayout) inflater.inflate(R.layout.row_top_trend, null);
        lay.setPadding(0, 10, 0, 10);
        FrameLayout frameLayout1 = (FrameLayout) lay.findViewById(R.id.row_albumhome1);
        FrameLayout frameLayout2 = (FrameLayout) lay.findViewById(R.id.row_albumhome2);

        TextView textView1 = (TextView) lay.findViewById(R.id.tv_new_release_title1);
        TextView textView2 = (TextView) lay.findViewById(R.id.tv_new_release_title2);

        if(language.equals("BN"))
        {
            textView1.setText(moAlbum.getName_bn1());
            textView2.setText(moAlbum.getName_bn2());
        }
        else
        {
            textView1.setText(moAlbum.getName1());
            textView2.setText(moAlbum.getName2());
        }

        frameLayout1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                Utils.setEventList(Globals.SUB_GENRE_ALBUM+" - "+moAlbum.getName1());

                if(language.equals("BN")) {
                    ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(moAlbum.getId1(), 1), moAlbum.getName_bn1());
                    //context.startActivity(new Intent(context, FragExpandableAlbum.class).putExtra("album_id", moAlbum.getId1()));
                }
                else
                {
                    ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(moAlbum.getId1(), 1), moAlbum.getName1());
                }
                Log.d("Sajal", "1 clicked");
                Log.d("Sajal", "album on disk1" + moAlbum.getId1());
            }
        });
        frameLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                //for google analytics
                Utils.setEventList(Globals.SUB_GENRE_ALBUM+" - "+moAlbum.getName2());

                if(language.equals("BN")) {
                    ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(moAlbum.getId2(), 1), moAlbum.getName_bn2());
                    //context.startActivity(new Intent(context, FragExpandableAlbum.class).putExtra("album_id", moAlbum.getId2()));
                    Log.d("Sajal", "2 clicked");
                    Log.d("Sajal", "album on disk2" + moAlbum.getId2());
                }
                else {
                    ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(moAlbum.getId2(), 1), moAlbum.getName2());
                }
            }
        });
        ImageView imageView1 = (ImageView) lay.findViewById(R.id.img_new_albums1);
        ImageView imageView2 = (ImageView) lay.findViewById(R.id.img_new_albums2);


        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width=(display.getWidth())/2-28;


        ViewGroup.LayoutParams params=imageView1.getLayoutParams();
        params.width= width;
        params.height=width;

        ViewGroup.LayoutParams params1=imageView2.getLayoutParams();
        params1.width= width;
        params1.height=width;

        String imgUrl1 = TextUtils.isEmpty(moAlbum.getImage1()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moAlbum.getImage1();
        //String imgUrl= moArtist.getImge().isEmpty()?Urls.BASE_URL+Urls.IMG_ALBUM +"6e83e5d5fee89ad93c147322a1314076.jpg":/*Urls.BASE_URL+Urls.IMG_ALBUM +*/artist.getImge();

       // String imageUrl1 = Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImage1();
        Log.d("Image", "" + imgUrl1);
        Picasso.with(context)
                .load(imgUrl1)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView1);
        String imgUrl2 = TextUtils.isEmpty(moAlbum.getImage2()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moAlbum.getImage2();
        ///String imageUr2= Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImage2();;
        Log.d("Image", "" + imgUrl2);
        Picasso.with(context)
                .load(imgUrl2)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView2);

//        imageView1.setImageResource(R.drawable.sync_icon);
//        imageView2.setImageResource(R.drawable.sync_icon);

        return lay;


    }

    private LinearLayout prepareViewArtistTopSongs(final MoSong moSong) {

        LinearLayout lay = (LinearLayout) inflater.inflate(R.layout.row_song_list_artist, null);
        lay.setPadding(0, 10, 0, 10);
        ImageView img = (ImageView) lay.findViewById(R.id.img_song_album_cover);
        LinearLayout lay_Song_Detail = (LinearLayout) lay.findViewById(R.id.lay_song_detail);
        ImageView imgOptions = (ImageView) lay.findViewById(R.id.img_song_detail_view_icon);
        LinearLayout laySong = (LinearLayout) lay.findViewById(R.id.lay_song_id_artist);
        final ImageView imgDownload= (ImageView) lay.findViewById(R.id.img_song_download_icon);
        //FrameLayout frameLayout2 = (FrameLayout) lay.findViewById(R.id.row_albumhome2);

        TextView textView1 = (TextView) lay.findViewById(R.id.tv_song_title);
        TextView textView2 = (TextView) lay.findViewById(R.id.tv_song_album);


        if(language.equals("BN"))
        {
            textView1.setText(moSong.getTitle_bangla());
            textView2.setText(moSong.getArtist_name_Bangla());
        }
        else {
            textView1.setText(moSong.getTitle());
            textView2.setText(moSong.getArtist_name());
        }



        laySong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, moSong.getTitle(), Globals.PLAY);

                DbManager mydb = new DbManager(context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);

                playList.setSongId(moSong.getId());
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
                }
                else {

                    startMusicService();
                }

            }
        });

        imgDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v == imgDownload) {
                    isDownloaded=true;
                    imgDownload.setImageResource(R.drawable.download_512_active);

                }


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
                                            CommunicationLayer.getInstance().getDownloadFile(moSong.getId() + "");

                                            //for google analytics
                                            MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, moSong.getTitle(), Globals.DOWNLOAD);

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

                if(!InternetConnectivity.isConnectedToInternet(context)){
                    Toast.makeText(context,"Please turn on your internet",Toast.LENGTH_SHORT).show();
                    imgDownload.setImageResource(R.drawable.download_512);
                }
            }
        });



        lay_Song_Detail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MoSong song = new MoSong();
                //((MainActivity)_context).replaceFrag(FragSingleSong.getInstance(song.getId()), song.getTitle());

                //for google analytics
                Utils.setEventList(Globals.SINGLE_SONG_ACTIVITY);


                context.startActivity(new Intent(context, SingleSongActivity.class).putExtra("song_id", moSong.getId()));
                Log.d("Sajal", "2 clicked" + moSong.getId());
            }
        });

        String imgUrl = moSong.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_SONG_CUSTOM + moSong.getImgUrl();
        //String imgUrl= moArtist.getImge().isEmpty()?Urls.BASE_URL+Urls.IMG_ALBUM +"6e83e5d5fee89ad93c147322a1314076.jpg":/*Urls.BASE_URL+Urls.IMG_ALBUM +*/artist.getImge();
        Log.e("Sajal", "foundUrl" +imgUrl);
        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.main_myplaylist)
                .into(img);

        return lay;


    }

    private void startMusicService() {
        Intent startIntent = new Intent(context, MusicService.class);
        startIntent.setAction(MusicService.MAIN_ACTION);
        context.startService(startIntent);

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
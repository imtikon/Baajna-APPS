package baajna.scroll.owner.mobioapp.fragment;

/**
 * Created by Sajal
 */

import android.Manifest;
import android.app.Dialog;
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
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;


import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.LoginActivity;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.activity.SubscriptionActivity;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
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
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

public class FragArtistSingleView extends Fragment {
    private static final String ARTIST = "artist_id";
    private static final String ALBUM = "album_id";
    private static FragArtistSingleView fragArtistSingleView;
    public int artistId, albumId;
    MoArtist moArtist;
    LinearLayout lay_Album_Top;
    LinearLayout lay_Song_Top;
    ImageView viewAll;
    private LinearLayout mainLay, layTop, layTrend, layMoods, layMidle;
    private RecyclerView recyclerView;
    private ImageView imgArtistCover, img_Artist_Blur;
    private Context context;
    private View view;
    private ProgressBar progressbar;
    private ArrayList<MoArtist> artistTop, artistTrend;
    private ArrayList<MoAlbum> albumTop;
    private ArrayList<MoSong> songTop;
    private ArrayList<MoGenres> genres;
    private LayoutInflater inflater;
    private AdView mAdView;
    private FrameLayout rowHome2;
    private Boolean isDownloaded = false;
    private MusicService musicService;

    private String language;

    public static FragArtistSingleView getInstance(int artistId, int albumId) {

        fragArtistSingleView = new FragArtistSingleView();
        Bundle bundle = new Bundle();
        bundle.putInt(ARTIST, artistId);
        bundle.putInt(ALBUM, albumId);
        fragArtistSingleView.setArguments(bundle);
        return fragArtistSingleView;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_single_artist, container, false);

        initViews();
        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressbar.getVisibility() != View.VISIBLE)
                progressbar.setVisibility(View.VISIBLE);

            // for google analytics
            Utils.addScreenViewOnGoogleAnalytics(Globals.TOP_ARTIST);


            // loadData();

            // First time Check the Database & no data found the loadDataNew() is called
            getDbData();
            if (albumTop.size() < 4 || songTop.size() < 10) {
                loadDataNew();
            } else {
                prepareDisplayWithLoadData();
            }


        } else {
            prepareDisplay();
        }

        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }


    private void initViews() {
        musicService = ((MainActivity) getContext()).musicService;
        context = getActivity();
        inflater = LayoutInflater.from(context);

        language = new LanguageStatusCheck().checkLanguage(context);

        artistId = getArguments().getInt(ARTIST);
        Log.e("Sajal", "artist ID : " + artistId);
        albumId = getArguments().getInt(ALBUM);
        albumTop = new ArrayList<>();
        songTop = new ArrayList<>();
        artistTrend = new ArrayList<>();
        //albumsMoods = new ArrayList<>();

        progressbar = (ProgressBar) view.findViewById(R.id.progressBar);

        mainLay = (LinearLayout) view.findViewById(R.id.layMain);
        imgArtistCover = (ImageView) view.findViewById(R.id.img_artist_view);
        img_Artist_Blur = (ImageView) view.findViewById(R.id.img_artist_background);
        lay_Album_Top = (LinearLayout) view.findViewById(R.id.lay_album_more);
        lay_Song_Top = (LinearLayout) view.findViewById(R.id.lay_more);
        viewAll = (ImageView) view.findViewById(R.id.img_more);


        //don't find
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
//        AdPlayBind addPlay = new AdPlayBind();
//        mAdView.addView(addPlay.BannerFlt("42468241-07D5-4DDA-B0AE-A831D9CA4D4E", "4088796A-01BD-4506-9AD1-31FD5E34DDB5", "61", getContext()));


    }


    public boolean isStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {

                return true;
            } else {


                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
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


    /*
     Action: This API returns 4 album & 10 top songs of this artist
     Param: artist_id,type
      */
    private void loadDataNew() {

        Log.e("ARTIST_ID", artistId + "");
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("artist_id", artistId);
            params.put("type", -1);
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "artist_id_wise_top_song_or_album_or_both_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("STAG Artist res","____"+response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTopAlbumAndTopSongsArtistData(response) == 1) {

                        prepareDisplay();

                    } else {

                    /*    customDialog(context);*/

                        if (albumTop.size() > 0 && songTop.size() > 0) {
                            view.findViewById(R.id.tv_empty).setVisibility(View.GONE);

                        } else
                            view.findViewById(R.id.tv_empty).setVisibility(View.VISIBLE);

                    }
                }
            });

        }


    }

    private void loadDataNewMethod() {

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("artist_id", artistId);
            params.put("type", -1);

            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "artist_id_wise_top_song_or_album_or_both_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("STAG Artist","____"+response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTopAlbumAndTopSongsArtistData(response) == 1) {


                    }
                }
            });

        }


    }


    private void loadData() {

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("artist_id", artistId);

            client.post(Urls.BASE_URL + "index.php/api/artist_top_album", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTopAlbumArtistData(response) == 1) {
                        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {
                            AsyncHttpClient client = new AsyncHttpClient();
                            RequestParams params = new RequestParams();
                            params.put("artist_id", artistId);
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

    public void getDbData() {
        moArtist = new MoArtist();
        DbManager db = DbManager.getInstance();
        moArtist = db.getArtist(artistId); // why use
        albumTop = db.getTopAlbums(artistId);
        songTop = db.getTopSongsByArtist(artistId);
        db.close();

     /*   for(int i=0;i<songTop.size();i++) {
            Log.e("Artist Song id", "________________- " + songTop.get(i).getId());
            Log.e("Artist Song index", "________________- " + songTop.get(i).getIndex());
            Log.e("Artist Song name", "________________- " + songTop.get(i).getTitle());
            Log.e("Artist Song name BN", "________________- " + songTop.get(i).getTitle_bangla());
            Log.e("Artist Song File NM", "________________- " + songTop.get(i).getFileName());
            Log.e("Artist Song Details", "________________- " + songTop.get(i).getSongDetails());
            Log.e("Artist Song Details BN", "________________- " + songTop.get(i).getSongDetails_Bangla());
            Log.e("Artist Song Album ID", "________________- " + songTop.get(i).getAlbumId());
            Log.e("Artist Song Album Name", "________________- " + songTop.get(i).getAlbum_name());
            Log.e("Artist Song Artist ID", "________________- " + songTop.get(i).getArtistId());
            Log.e("Artist Song Artist Name", "________________- " + songTop.get(i).getArtist_name());
            Log.e("Artist Song Artist N BN", "________________- " + songTop.get(i).getArtist_name_Bangla());
            Log.e("Artist Song Genre ID", "________________- " + songTop.get(i).getGenreId());
            Log.e("Artist Song S Genre ID", "________________- " + songTop.get(i).getSubGenreId());
            Log.e("Artist Song Duration", "________________- " + songTop.get(i).getDuration());
            Log.e("Artist Song Download", "________________- " + songTop.get(i).getIsDownloaded());
            Log.e("Artist Song Last MOD", "________________- " + songTop.get(i).getLastModTime());
            Log.e("Artist Song IMG URL", "________________- " + songTop.get(i).getImgUrl());
            Log.e("Artist Song","___________________________________________________________________");
            Log.e("Artist Song","___________________________________________________________________");

        }
*/

    }


    private void prepareDisplayWithLoadData() {

        loadDataNewMethod();
        // getDbData();
        //allContentShowInUI();
        prepareDisplay();
    }

    public void prepareDisplay() {

        getDbData();

        allContentShowInUI();
    }

    private void allContentShowInUI() {


        if (albumTop.size() > 0) {

            layTop.addView(prepareTextViewTopAlbums("TOP ALBUMS"));
            int lenAlbums = albumTop.size();
            if (lenAlbums > 4) {
                lenAlbums = 4;
            }
            for (int i = 0; i < lenAlbums - 1; i = i + 2) {
                MoAlbum moAlbum1 = new MoAlbum();
                moAlbum1.setId1(albumTop.get(i).getId());
                moAlbum1.setTitle1(albumTop.get(i).getTitle());
                moAlbum1.setTitle1_Bangla(albumTop.get(i).getTitle_Bangla());
                moAlbum1.setImgUrl1(albumTop.get(i).getImgUrl());

                if ((i + 1) < lenAlbums) {
                    moAlbum1.setId2(albumTop.get(i + 1).getId());
                    moAlbum1.setTitle2(albumTop.get(i + 1).getTitle());
                    moAlbum1.setTitle2_Bangla(albumTop.get(i + 1).getTitle_Bangla());
                    moAlbum1.setImgUrl2(albumTop.get(i + 1).getImgUrl());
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
                moSong1.setArtist_name(songTop.get(i).getArtist_name());
                moSong1.setArtist_name_Bangla(songTop.get(i).getArtist_name_Bangla());
                moSong1.setImgUrl(songTop.get(i).getImgUrl());


                layTrend.addView(prepareViewArtistTopSongs(moSong1));
            }

            layTrend.addView(prepareTextViewInside());

        }

        String imgUrlback = TextUtils.isEmpty(moArtist.getImge()) ? Urls.BASE_URL + Urls.IMG_ARTIST + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ARTIST + moArtist.getImge();
        Log.e("SAJAL", "img:" + imgUrlback);
        Picasso
                .with(context)
                .load(imgUrlback)
                .transform(new BlurTransformation(context))
                .into(img_Artist_Blur);

        String imgUrl = TextUtils.isEmpty(moArtist.getImge()) ? Urls.BASE_URL + Urls.IMG_ARTIST + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ARTIST + moArtist.getImge();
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

                if (language.equals("BN")) {
                    //((MainActivity)context).replaceFrag(FragExpandable.getInstance(album.getId(),1),album.getTitle());
                    ((MainActivity) context).replaceFrag(FragExpandableArtist.getInstance(artistId, 1), moArtist.getArtistName_Bangla());
                    //context.startActivity(new Intent(context, ExpandableActivityArtists.class).putExtra("artist_id", moArtist.getId()));

                    Log.d("Sajal", "artistID-view all " + moArtist.getId());
                    Log.d("Sajal", "artistIdall" + moArtist.getArtistDetails());
                } else {
                    ((MainActivity) context).replaceFrag(FragExpandableArtist.getInstance(artistId, 1), moArtist.getName());
                }
            }
        });
    }


    private TextView prepareTextViewTopAlbums(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.artist_top_albums);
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

        textViewMore.setText(R.string.artist_all_albums);
        imageViewMore.setImageResource(R.drawable.more_icon);
        laymore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Utils.setEventList(Globals.ALL_ALBUM);
                if (language.equals("BN")) {
                    ((MainActivity) context).replaceFrag(FragArtistAlbums.getInstance(moArtist.getId()), ((moArtist.getArtistName_Bangla())));
                } else {
                    ((MainActivity) context).replaceFrag(FragArtistAlbums.getInstance(moArtist.getId()), ((moArtist.getName())));
                }

                Log.d("Sajal", "2 clicked" + artistId);
                Log.d("Sajal", "artistID-more " + moArtist.getId());
                Log.d("Sajal", "artistId_all" + moArtist.getName());
            }
        });
        return laymore;

    }


    private LinearLayout prepareViewArtistTopAlbums(final MoAlbum moAlbum) {

        LinearLayout lay = (LinearLayout) inflater.inflate(R.layout.row_top_trend, null);
        lay.setPadding(0, 10, 0, 10);
        FrameLayout frameLayout1 = (FrameLayout) lay.findViewById(R.id.row_albumhome1);
        FrameLayout frameLayout2 = (FrameLayout) lay.findViewById(R.id.row_albumhome2);

        TextView textView1 = (TextView) lay.findViewById(R.id.tv_new_release_title1);
        TextView textView2 = (TextView) lay.findViewById(R.id.tv_new_release_title2);


        Log.e("LANGUAGE", "_____________________________" + language);

        if (language.equals("BN")) {
            textView1.setText(moAlbum.getTitle1_Bangla());
            textView2.setText(moAlbum.getTitle2_Bangla());
        } else {
            textView1.setText(moAlbum.getTitle1());
            textView2.setText(moAlbum.getTitle2());
        }


        frameLayout1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Utils.setEventList(Globals.ALBUM + " - " + moAlbum.getTitle1());

                if (language.equals("BN")) {

                    ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(moAlbum.getId1(), 1), moAlbum.getTitle1_Bangla());
                    //context.startActivity(new Intent(context, FragExpandableAlbum.class).putExtra("album_id", moAlbum.getId1()));
                    Log.d("Sajal", "1 clicked");
                    Log.d("Sajal", "album on disk1" + moAlbum.getId1());
                } else {
                    ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(moAlbum.getId1(), 1), moAlbum.getTitle1());
                }
            }
        });
        frameLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Utils.setEventList(Globals.ALBUM + " - " + moAlbum.getTitle2());

                if (language.equals("BN")) {
                    ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(moAlbum.getId2(), 1), moAlbum.getTitle2_Bangla());
                    //context.startActivity(new Intent(context, FragExpandableAlbum.class).putExtra("album_id", moAlbum.getId2()));
                    Log.d("Sajal", "2 clicked");
                    Log.d("Sajal", "album on disk2" + moAlbum.getId2());
                } else {
                    ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(moAlbum.getId2(), 1), moAlbum.getTitle2());
                }
            }
        });
        ImageView imageView1 = (ImageView) lay.findViewById(R.id.img_new_albums1);
        ImageView imageView2 = (ImageView) lay.findViewById(R.id.img_new_albums2);


        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width = (display.getWidth()) / 2 - 28;


        ViewGroup.LayoutParams params = imageView1.getLayoutParams();
        params.width = width;
        params.height = width;

        ViewGroup.LayoutParams params1 = imageView2.getLayoutParams();
        params1.width = width;
        params1.height = width;

        String imgUrl1 = Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImgUrl1();
        String imgUrl2 = Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImgUrl2();
        String im1 = "http://54.218.116.9/uploads/cover_images/album/android/" + moAlbum.getImgUrl1();
        String im2 = "http://54.218.116.9/uploads/cover_images/album/android/" + moAlbum.getImgUrl2();
        Log.e("MONIR1", im1);
        Log.e("MONIR2", im2);

        // String imgUrl1 = TextUtils.isEmpty(moAlbum.getImgUrl1()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImgUrl1();
        //String imgUrl= moArtist.getImge().isEmpty()?Urls.BASE_URL+Urls.IMG_ALBUM +"6e83e5d5fee89ad93c147322a1314076.jpg":/*Urls.BASE_URL+Urls.IMG_ALBUM +*/artist.getImge();
        Log.d("Sajal", "foundUrl" + imgUrl1);
        Picasso.with(context)
                .load(im1)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView1);
        //  String imgUrl2 = TextUtils.isEmpty(moAlbum.getImgUrl2()) ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ALBUM + moAlbum.getImgUrl2();
        Log.d("Sajal", "foundUrl" + imgUrl1);
        Picasso.with(context)
                .load(im2)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView2);

        return lay;


    }

    private LinearLayout prepareViewArtistTopSongs(final MoSong moSong) {

        LinearLayout lay = (LinearLayout) inflater.inflate(R.layout.row_song_list_artist, null);
        lay.setPadding(0, 10, 0, 10);
        ImageView img = (ImageView) lay.findViewById(R.id.img_song_album_cover);
        LinearLayout lay_Song_Detail = (LinearLayout) lay.findViewById(R.id.lay_song_detail);
        ImageView imgOptions = (ImageView) lay.findViewById(R.id.img_song_detail_view_icon);
        LinearLayout laySong = (LinearLayout) lay.findViewById(R.id.lay_song_id_artist);
        final ImageView imgDownload = (ImageView) lay.findViewById(R.id.img_song_download_icon);
        //FrameLayout frameLayout2 = (FrameLayout) lay.findViewById(R.id.row_albumhome2);

        TextView textView1 = (TextView) lay.findViewById(R.id.tv_song_title);
        TextView textView2 = (TextView) lay.findViewById(R.id.tv_song_album);


        String language = new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE", "_____________________________" + language);

        if (language.equals("BN")) {
            textView1.setText(moSong.getTitle_bangla());
            textView2.setText(moSong.getArtist_name_Bangla());

        } else {
            textView1.setText(moSong.getTitle());
            textView2.setText(moSong.getArtist_name());

        }


        // work here

        laySong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DbManager mydb = new DbManager(context);
                MoPlayList playList = new MoPlayList();
                playList.setId(0);

                playList.setSongId(moSong.getId());
                long result = mydb.addToPlaylist(playList);
                MusicService.songs = mydb.getSongs(DbManager.SQL_SONGS_PLAYLIST_RUNNING);
                MusicService.songPosn = MusicService.songs.size() - 1;
                mydb.close();

                //New Code,
             /*    this portion added to coz when click a song for play then
                 its NOT_READY state this moment another song is not play
                */
                if (CommonFunc.isInternetOn(context)) {
                    for (int i = 0; i < MusicService.songs.size(); i++) {
                        if (playList.getSongId() == MusicService.songs.get(i).getId()) {
                            MusicService.songPosn = i;
                            break;
                        }
                    }
                    Log.e("INTERNET", "on");
                    // MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                    musicService.playSong(MusicService.songPosn);

                    //for google analytics
                    MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, moSong.getTitle(), Globals.PLAY);
                } else {
                    Log.e("INTERNET", "off");
                    CommonFunc.showMessage(context, "Internet connection is not available");
                }


                //Previous Code...
               /* // songs = MusicService.songs;
                for (int i = 0; i < MusicService.songs.size(); i++) {
                    if (playList.getSongId() == MusicService.songs.get(i).getId()) {
                        MusicService.songPosn = i;
                        break;
                    }
                }

                // For testing Purpose used ..
//                musicService.playSong(MusicService.songPosn);

                MainActivity.instance.initialLoadingImageOfsongbarPlayButton();

                if (musicService.isRunning) {
                    musicService.playSong(MusicService.songPosn);
                    Log.e("music service","_________________________"+"music service isRunning is true");
                } else {

                    startMusicService();
                    Log.e("music service","_________________________"+"music service isRunning is false");
                }
*/
            }

        });

        imgDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v == imgDownload) {
                    isDownloaded = true;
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
                                        Log.e("Status", "___________________" + status);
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

                            } else
                                FragMusicPlayer.instance.customToast("Please Login First");
                        }
                    } else {
                        isStoragePermissionGranted();
                        //Toast.makeText(_context,"Please at first allow required permission",Toast.LENGTH_LONG).show();

                    }

                }
                if (!InternetConnectivity.isConnectedToInternet(context)) {
                    Toast.makeText(context, "Please turn on your internet", Toast.LENGTH_SHORT).show();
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

                //for google analytics
                // Utils.eventList
            }
        });

        String imgUrl = moSong.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_SONG + moSong.getImgUrl();
        //String imgUrl= moArtist.getImge().isEmpty()?Urls.BASE_URL+Urls.IMG_ALBUM +"6e83e5d5fee89ad93c147322a1314076.jpg":/*Urls.BASE_URL+Urls.IMG_ALBUM +*/artist.getImge();
        Log.d("Sajal", "foundUrl" + imgUrl);
        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.main_myplaylist)
                .into(img);

        return lay;

    }

    private void startMusicService() {

        //MainActivity.instance.initialLoadingImage();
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

    private void customDialog(Context context) {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.custom_dialog_layout_empty_artist);

        Button ok = (Button) dialog.findViewById(R.id.ok);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                getActivity().onBackPressed();

            }
        });

        dialog.setCancelable(true);
        dialog.show();
    }


}
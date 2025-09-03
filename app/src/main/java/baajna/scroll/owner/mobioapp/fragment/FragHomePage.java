package baajna.scroll.owner.mobioapp.fragment;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.widget.SearchView;
import android.support.v7.widget.SearchView.OnQueryTextListener;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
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

import com.mobioapp.baajna.BuildConfig;
import com.mobioapp.baajna.R;


import baajna.scroll.owner.mobioapp.adapter.HAdAlbum;
import baajna.scroll.owner.mobioapp.adapter.HAdArtist;
import baajna.scroll.owner.mobioapp.adapter.HAdNewRelease;
import baajna.scroll.owner.mobioapp.adapter.HAdSongs;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;

import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.util.TextUtils;

/**
 * Created by Sajal on 2/24/2016.
 */
public class FragHomePage extends Fragment implements OnQueryTextListener {

    private static FragHomePage fragHomePage;
    private LinearLayout mainLay, layTop, layNewRelease, layMoods, layMiddle, layArtist, layTrending;
    private HAdAlbum adapter;
    private HAdArtist adArtist;
    private HAdSongs adSongs;
    private HAdNewRelease adapterNew;
    private Context context;
    private View view;
    private ProgressBar progressbar;
    private ArrayList<MoSong> songs_Trend;
    private ArrayList<MoAlbum> albumsUp, albumsTop;
    private ArrayList<MoArtist> artistTop;
    private ArrayList<MoGenres> albumsMoods;
    private LayoutInflater inflater;
    private AdView mAdView;
    private boolean restartingForLocaleChangeFlag;



    private int tag=0;

    public static FragHomePage getInstance() {

        fragHomePage = new FragHomePage();
        return fragHomePage;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_home, container, false);
        //getVersionInfo();
        Log.e("STAG HOME","____________________- onCreateView is called");

        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setHasOptionsMenu(true);

        initViews();

        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressbar.getVisibility() != View.VISIBLE)
                progressbar.setVisibility(View.VISIBLE);

            // for google analytics
            Utils.screenNameList.clear();
            Utils.addScreenViewOnGoogleAnalytics(Globals.HOME_PAGE);
            Utils.eventList.clear();
            Utils.setEventList(Globals.HOME);

            Log.e("STAG HOME","____________________- onActivityCreated is called");
            //loadData();

            // Load data when the app is open
            loadDataNew();

        } else {
            prepareDisplay();
        }
    }


    @Override
    public void onResume() {
        super.onResume();

        int count = (int) System.currentTimeMillis();
    }

    private void initViews() {
        context = getActivity();
        inflater = LayoutInflater.from(context);

        albumsTop = new ArrayList<>();
        albumsUp = new ArrayList<>();
        albumsMoods = new ArrayList<>();
        artistTop = new ArrayList<>();

        progressbar = (ProgressBar) view.findViewById(R.id.progressBar);

        mainLay = (LinearLayout) view.findViewById(R.id.layMain);
        layTop = new LinearLayout(getContext());
        layTop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layTop.setOrientation(LinearLayout.VERTICAL);
        layNewRelease = new LinearLayout(getContext());
        layNewRelease.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layNewRelease.setOrientation(LinearLayout.VERTICAL);

        layMoods = new LinearLayout(getContext());
        layMoods.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layMoods.setOrientation(LinearLayout.VERTICAL);
        layArtist = new LinearLayout(getContext());
        layArtist.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layArtist.setOrientation(LinearLayout.VERTICAL);
        layTrending = new LinearLayout(getContext());
        layTrending.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layTrending.setOrientation(LinearLayout.VERTICAL);

        mainLay.addView(layTrending);
        mainLay.addView(layArtist);
        mainLay.addView(layTop);
        mainLay.addView(layNewRelease);
        mainLay.addView(layMoods);


        mAdView = (AdView) view.findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        // Start loading the ad in the background.
        mAdView.loadAd(adRequest);


//        AdPlayBind addPlay = new AdPlayBind();
//        mAdView.addView(addPlay.BannerFlt("42468241-07D5-4DDA-B0AE-A831D9CA4D4E", "4088796A-01BD-4506-9AD1-31FD5E34DDB5", "61", getContext()));
//

        //AdRequest adRequest = new AdRequest.Builder().build();
        // Start loading the ad in the background.
        //mAdView.loadAd(adRequest);

    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {

        menu.clear();

        getActivity().getMenuInflater().inflate(R.menu.menu_main, menu);
        SearchManager searchManager = (SearchManager) getActivity().getSystemService(Context.SEARCH_SERVICE);
        SearchView searchView = (SearchView) menu.findItem(R.id.menu_search).getActionView();
        searchView.setSearchableInfo(searchManager.getSearchableInfo(getActivity().getComponentName()));
        searchView.setOnQueryTextFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {

                if (hasFocus) {
                    ((MainActivity) context).replaceFrag(FragSearch.getInstance(), getContext().getResources().getString(R.string.drawer_search));
                    /*Intent i= new Intent(getContext(),SearchActivity.class);
                    startActivity(i);*/
                }
            }
        });
        //return true;
        super.onCreateOptionsMenu(menu, inflater);

    }


    public boolean onQueryTextChange(String newText) {

        return false;
    }


    public boolean onQueryTextSubmit(String query) {
        return false;
    }


    private void getDBData() {
        DbManager db = new DbManager(getActivity());
        albumsMoods = db.getGenres(DbManager.SQL_GENRES);
        artistTop = db.getTopArtists(DbManager.SQL_TOP_ARTISTS_NEW);
       // albumsTop = db.getAlbums(DbManager.SQL_TOP_ALBUMS);
        albumsUp = db.getNewreleases(DbManager.SQL_NEW_RELEASE_HOME);
        songs_Trend = db.getTrendingBaajna(DbManager.SQL_TRENDING_BAAJNA);
        db.close();

    }

    private void getVersionInfo() {

        TextView textViewVersionInfo = (TextView) view.findViewById(R.id.textview_version_info);
        //Use the following code to get the version info from the Gradle build file.
        String versionName = BuildConfig.VERSION_NAME;
        //int versionCode = BuildConfig.VERSION_CODE;
        textViewVersionInfo.setText(textViewVersionInfo.getText() + String.format("\n version name = %s", versionName));

    }


    private void loadDataNew() {

        // Check value in the local database
        getDBData();

        Log.e("songs_Trend",songs_Trend.size()+"");
        Log.e("artistTop",artistTop.size()+"");
        Log.e("albumsUp",albumsUp.size()+"");
        Log.e("albumsMoods",albumsMoods.size()+"");


        // First time when the apps is install this time if contition is true otherwise else condition check
        if(songs_Trend.size() == 0 || artistTop.size() == 0 || albumsUp.size() == 0 ||albumsMoods.size() == 0)
        {

            parseDataInitialAll();
        }
        else {
            // all the view is created & put in the value
            if (songs_Trend.size() > 0) {

                layTrending.addView(prepareTextViewTrending("TRENDING BAAJNA"));
                layTrending.addView(makeHorizentalGridSongs(songs_Trend));
                layTrending.addView(prepareTextViewInside());
                //layArtist.addView(prepareMoreViewArtists());
                layTrending.addView(prepareTextViewInside());

            }

            if (artistTop.size() > 0) {

                MoArtist artist = new MoArtist();
                artist.setId(0);
                artistTop.add(artist);
                layArtist.addView(prepareTextViewArtist("ARTISTS"));
                layArtist.addView(makeHorizentalGridArtists(artistTop));
                layArtist.addView(prepareTextViewInside());
                layArtist.addView(prepareMoreViewArtists());
                layArtist.addView(prepareTextViewInside());

            }


            if (albumsUp.size() > 0) {
                MoAlbum album = new MoAlbum();
                album.setId(0);
                albumsUp.add(album);
                layNewRelease.addView(prepareTextViewNewReleases("NEW RELEASED ALBUMS"));
                layNewRelease.addView(makeHorizentalGridNewRelease(albumsUp));
                layNewRelease.addView(prepareTextViewInside());
                layNewRelease.addView(prepareMoreViewNewRelease());
                layNewRelease.addView(prepareTextViewInside());
            }

            if (albumsMoods.size() > 0) {
                layMoods.addView(prepareTextViewGenres("MOODS & GENRES"));
                int lenGenres = albumsMoods.size();
                if (lenGenres > 14) {
                    lenGenres = 14;
                }
                for (int i = 0; i < lenGenres - 1; i = i + 2) {
                    MoGenres moGenres1 = new MoGenres();
                    moGenres1.setId1(albumsMoods.get(i).getId());
                    moGenres1.setTitle1(albumsMoods.get(i).getTitle());
                    moGenres1.setTitle1_Bangla(albumsMoods.get(i).getTitle_Bangla());
                    moGenres1.setImgUrl1(albumsMoods.get(i).getImgUrl());
                    if ((i + 1) < lenGenres) {
                        moGenres1.setId2(albumsMoods.get(i + 1).getId());
                        moGenres1.setTitle2(albumsMoods.get(i + 1).getTitle());
                        moGenres1.setTitle2_Bangla(albumsMoods.get(i + 1).getTitle_Bangla());
                        moGenres1.setImgurl2(albumsMoods.get(i + 1).getImgUrl());
                    }

                    layMoods.addView(prepareViewMoodsGenres(moGenres1));
                }

            }

            parseDataAll();



        }
    }

    // Only parse the data & store in local database
    private void parseDataAll()
    {
        // parse data for home page only post method
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "baajna_home", params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseAllDataForHomePage(response) == 1) {

                        //getDBData();
                       // adArtist.setData(artistTop);


                    }
                }
            });
        }
    }
    // parse the data, store in local database, view created & put value in the this view
    private void parseDataInitialAll()
    {
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "baajna_home", params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseAllDataForHomePage(response) == 1) {

                        getDBData();

                        if (songs_Trend.size() > 0) {

            /*MoSong song = new MoSong();
            song.setId(0);
            songs_Trend.add(song);*/
                            layTrending.addView(prepareTextViewTrending("TRENDING BAAJNA"));
                            layTrending.addView(makeHorizentalGridSongs(songs_Trend));
                            layTrending.addView(prepareTextViewInside());
                            //layArtist.addView(prepareMoreViewArtists());
                            layTrending.addView(prepareTextViewInside());

                        }

                        if (artistTop.size() > 0) {

                            MoArtist artist = new MoArtist();
                            artist.setId(0);
                            artistTop.add(artist);
                            layArtist.addView(prepareTextViewArtist("ARTISTS"));
                            layArtist.addView(makeHorizentalGridArtists(artistTop));
                            layArtist.addView(prepareTextViewInside());
                            layArtist.addView(prepareMoreViewArtists());
                            layArtist.addView(prepareTextViewInside());

                        }


                        if (albumsUp.size() > 0) {
                            MoAlbum album = new MoAlbum();
                            album.setId(0);
                            albumsUp.add(album);
                            layNewRelease.addView(prepareTextViewNewReleases("NEW RELEASED ALBUMS"));
                            layNewRelease.addView(makeHorizentalGridNewRelease(albumsUp));
                            layNewRelease.addView(prepareTextViewInside());
                            layNewRelease.addView(prepareMoreViewNewRelease());
                            layNewRelease.addView(prepareTextViewInside());
                        }

                        if (albumsMoods.size() > 0) {
                            layMoods.addView(prepareTextViewGenres("MOODS & GENRES"));
                            int lenGenres = albumsMoods.size();
                            if (lenGenres > 14) {
                                lenGenres = 14;
                            }
                            for (int i = 0; i < lenGenres - 1; i = i + 2) {
                                MoGenres moGenres1 = new MoGenres();
                                moGenres1.setId1(albumsMoods.get(i).getId());
                                moGenres1.setTitle1(albumsMoods.get(i).getTitle());
                                moGenres1.setImgUrl1(albumsMoods.get(i).getImgUrl());
                                if ((i + 1) < lenGenres) {
                                    moGenres1.setId2(albumsMoods.get(i + 1).getId());
                                    moGenres1.setTitle2(albumsMoods.get(i + 1).getTitle());
                                    moGenres1.setImgurl2(albumsMoods.get(i + 1).getImgUrl());
                                }

                                layMoods.addView(prepareViewMoodsGenres(moGenres1));
                            }

                        }


                    }
                }
            });
        }
    }


    private void loadData() {

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();

            client.post(Urls.BASE_URL + "index.php/api/baajna_home", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("SONGTREND skd", response.toString());
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTrendingListData(response) == 1) {
                        getDBData();

                        Log.e("Songtrendskd", response.toString());
                        if (songs_Trend.size() > 0) {

                            /*MoSong song = new MoSong();
                            song.setId(0);
                            songs_Trend.add(song);*/
                            layTrending.addView(prepareTextViewTrending("TRENDING BAAJNA"));
                            layTrending.addView(makeHorizentalGridSongs(songs_Trend));
                            layTrending.addView(prepareTextViewInside());
                            //layArtist.addView(prepareMoreViewArtists());
                            layTrending.addView(prepareTextViewInside());

                        }
                    }
                }
            });

        }

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("sync_time", "2014-04-04");
            client.post(Urls.BASE_URL + "index.php/api/top_artist_new", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseTopArtistListData(response) == 1) {
                        getDBData();
                        if (artistTop.size() > 0) {

                            MoArtist artist = new MoArtist();
                            artist.setId(0);
                            artistTop.add(artist);
                            layArtist.addView(prepareTextViewArtist("ARTISTS"));
                            layArtist.addView(makeHorizentalGridArtists(artistTop));
                            layArtist.addView(prepareTextViewInside());
                            layArtist.addView(prepareMoreViewArtists());
                            layArtist.addView(prepareTextViewInside());

                        }
                    }
                }
            });

        }
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            client.post(Urls.BASE_URL + "index.php/api/top_album", new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (CommunicationLayer.parseTopAlbumData(response) == 1) {
                        getDBData();
                        if (albumsTop.size() > 0) {

                            MoAlbum album = new MoAlbum();
                            album.setId(0);
                            albumsTop.add(album);
                            layTop.addView(prepareTextViewTopAlbums("TOP RATED ALBUMS"));
                            layTop.addView(makeHorizentalGrid(albumsTop));
                            layTop.addView(prepareTextViewInside());
                            layTop.addView(prepareMoreViewAlbums());
                            layTop.addView(prepareTextViewInside());
                        }
                    }
                }
            });

        }

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            client.post(Urls.BASE_URL + "index.php/api/new_releas", new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);
                    if (CommunicationLayer.parseNewRelease(response) == 1) {
                        //Globals.releaseDateLimit = CommunicationLayer.parseNewReleaseDate(response);

                        Log.e("SAJAL", "NEW_RELEASE" + response.toString());
                        getDBData();

                        Log.e("AlbumNewReleaseskd", response.toString());
                        if (albumsUp.size() > 0) {
                            MoAlbum album = new MoAlbum();
                            album.setId(0);
                            albumsUp.add(album);
                            layNewRelease.addView(prepareTextViewNewReleases("NEW RELEASED ALBUMS"));
                            layNewRelease.addView(makeHorizentalGridNewRelease(albumsUp));
                            layNewRelease.addView(prepareTextViewInside());
                            layNewRelease.addView(prepareMoreViewNewRelease());
                            layNewRelease.addView(prepareTextViewInside());
                        }

                    }
                }
            });

        }


        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.add("sync_time", "2015-04-04");
            client.post(Urls.BASE_URL + "index.php/api/get_genre_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("GENRE skd", response.toString());

                    if (CommunicationLayer.parseGenreListData(response) == 1) {
                        getDBData();
                        if (albumsMoods.size() > 0) {
                            layMoods.addView(prepareTextViewGenres("MOODS & GENRES"));
                            int lenGenres = albumsMoods.size();
                            if (lenGenres > 14) {
                                lenGenres = 14;
                            }
                            for (int i = 0; i < lenGenres - 1; i = i + 2) {
                                MoGenres moGenres1 = new MoGenres();
                                moGenres1.setId1(albumsMoods.get(i).getId());
                                moGenres1.setTitle1(albumsMoods.get(i).getTitle());
                                moGenres1.setImgUrl1(albumsMoods.get(i).getImgUrl());
                                if ((i + 1) < lenGenres) {
                                    moGenres1.setId2(albumsMoods.get(i + 1).getId());
                                    moGenres1.setTitle2(albumsMoods.get(i + 1).getTitle());
                                    moGenres1.setImgurl2(albumsMoods.get(i + 1).getImgUrl());
                                }

                                layMoods.addView(prepareViewMoodsGenres(moGenres1));
                            }

                        }
                    }
                }
            });

        } else {

        }


    }

    public void prepareDisplay() {

        getDBData();
//
//        if (albumsTop.size() > 0) {
//
//            MoAlbum album = new MoAlbum();
//            album.setId(0);
//            albumsTop.add(album);
//            layTop.addView(prepareTextViewTopAlbums("TOP RATED ALBUMS"));
//            layTop.addView(makeHorizentalGrid(albumsTop));
//            layTop.addView(prepareTextViewInside());
//            layTop.addView(prepareMoreViewAlbums());
//            layTop.addView(prepareTextViewInside());
//        }

        if (albumsUp.size() > 0) {

            MoAlbum album = new MoAlbum();
            album.setId(0);
            albumsUp.add(album);
            layNewRelease.addView(prepareTextViewNewReleases("NEW RELEASED ALBUMS"));
            layNewRelease.addView(makeHorizentalGridNewRelease(albumsUp));
            layNewRelease.addView(prepareTextViewInside());
            layNewRelease.addView(prepareMoreViewNewRelease());
            layNewRelease.addView(prepareTextViewInside());
        }

        if (artistTop.size() > 0) {

            MoArtist artist = new MoArtist();
            artist.setId(0);
            artistTop.add(artist);
            layArtist.addView(prepareTextViewArtist("ARTISTS"));
            layArtist.addView(makeHorizentalGridArtists(artistTop));
            layArtist.addView(prepareTextViewInside());
            layArtist.addView(prepareMoreViewArtists());
            layArtist.addView(prepareTextViewInside());

        }

        if (songs_Trend.size() > 0) {

            MoSong song = new MoSong();
            song.setId(0);
            songs_Trend.add(song);
            layTrending.addView(prepareTextViewTrending("TRENDING BAAJNA"));
            layTrending.addView(makeHorizentalGridSongs(songs_Trend));
            layTrending.addView(prepareTextViewInside());
            //layArtist.addView(prepareMoreViewArtists());
            layTrending.addView(prepareTextViewInside());

        }

        if (albumsMoods.size() > 0) {
            layMoods.addView(prepareTextViewGenres("MOODS & GENRES"));
            int lenGenres = albumsMoods.size();
            if (lenGenres > 14) {
                lenGenres = 14;
            }
            for (int i = 0; i < lenGenres - 1; i = i + 2) {
                MoGenres moGenres1 = new MoGenres();
                moGenres1.setId1(albumsMoods.get(i).getId());
                moGenres1.setTitle1(albumsMoods.get(i).getTitle());
                moGenres1.setImgUrl1(albumsMoods.get(i).getImgUrl());
                if ((i + 1) < lenGenres) {
                    moGenres1.setId2(albumsMoods.get(i + 1).getId());
                    moGenres1.setTitle2(albumsMoods.get(i + 1).getTitle());
                    moGenres1.setImgurl2(albumsMoods.get(i + 1).getImgUrl());
                }

                layMoods.addView(prepareViewMoodsGenres(moGenres1));
            }

        }
    }

    private TextView prepareTextViewArtist(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.txt_top_artists);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#f6f6f6"));

        //tv.setTypeface(Typeface.DEFAULT_BOLD);

        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewTopAlbums(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.txt_top_albums);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#f6f6f6"));

        //tv.setTypeface(Typeface.DEFAULT_BOLD);

        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewNewReleases(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.txt_new_releases);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#f6f6f6"));

        //tv.setTypeface(Typeface.DEFAULT_BOLD);

        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewGenres(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.txt_moods_genres);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#f6f6f6"));

        //tv.setTypeface(Typeface.DEFAULT_BOLD);

        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }

    private TextView prepareTextViewTrending(String text) {
        TextView tv = new TextView(context);
        tv.setText(R.string.txt_trending);
        //tv.getFontFeatureSettings();
        tv.setTypeface(Typeface.DEFAULT);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#404040"));
        //tv.setTextColor(context.getResources().getColor(R.color.app_bar));
        //tv.setBackgroundColor(context.getResources().getColor(R.color.white));
        tv.setBackgroundColor(Color.parseColor("#f6f6f6"));

        //tv.setTypeface(Typeface.DEFAULT_BOLD);

        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setPadding(CommonFunc.getPixel(context, 10), CommonFunc.getPixel(context, 10), 0, CommonFunc.getPixel(context, 10));
        return tv;
    }


    private TextView prepareTextViewInside() {
        TextView tv = new TextView(context);
        //tv.setBackgroundColor(context.getResources().getColor(R.color.app_bar));
        tv.setBackgroundColor(Color.parseColor("#d9d9d9"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2));
        return tv;
    }


    private LinearLayout prepareMoreViewArtists() {
        LinearLayout laymore = (LinearLayout) inflater.inflate(R.layout.row_more, null);
        //laymore.setPadding(0, 10, 0, 10);
        TextView textViewMore = (TextView) laymore.findViewById(R.id.tv_more);
        ImageView imageViewMore = (ImageView) laymore.findViewById(R.id.img_more);

        textViewMore.setText(R.string.btn_See_All);
        textViewMore.setTextSize(13);
        textViewMore.setTypeface(Typeface.DEFAULT);
        textViewMore.setTextColor(Color.parseColor("#626262"));
        imageViewMore.setImageResource(R.drawable.more_icon);
        laymore.setBackgroundResource(R.drawable.btn_press_gradient);
        laymore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) context).replaceFrag(FragArtist.getInstance(), getContext().getResources().getString(R.string.drawer_artists));
                Log.d("Sajal", "2 clicked");
            }
        });
        return laymore;

    }

    private LinearLayout prepareMoreViewAlbums() {
        LinearLayout laymore = (LinearLayout) inflater.inflate(R.layout.row_more, null);
        //laymore.setPadding(0, 10, 0, 10);

        TextView textViewMore = (TextView) laymore.findViewById(R.id.tv_more);
        ImageView imageViewMore = (ImageView) laymore.findViewById(R.id.img_more);
        textViewMore.setTextSize(13);
        textViewMore.setTypeface(Typeface.DEFAULT);
        textViewMore.setTextColor(Color.parseColor("#626262"));
        textViewMore.setText(R.string.btn_See_All);
        imageViewMore.setImageResource(R.drawable.more_icon);
        laymore.setBackgroundResource(R.drawable.btn_press_gradient);
        laymore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) context).replaceFrag(FragAlbum.getInstance(), getContext().getResources().getString(R.string.drawer_albums));
                Log.d("Sajal", "2 clicked");
            }
        });
        return laymore;

    }


    private LinearLayout prepareMoreViewNewRelease() {
        LinearLayout laymore = (LinearLayout) inflater.inflate(R.layout.row_more, null);
        //laymore.setPadding(0, 10, 0, 10);
        TextView textViewMore = (TextView) laymore.findViewById(R.id.tv_more);
        ImageView imageViewMore = (ImageView) laymore.findViewById(R.id.img_more);
        textViewMore.setTextSize(13);
        textViewMore.setTypeface(Typeface.DEFAULT);
        textViewMore.setTextColor(Color.parseColor("#626262"));
        textViewMore.setText(R.string.btn_See_All);
        imageViewMore.setImageResource(R.drawable.more_icon);
        laymore.setBackgroundResource(R.drawable.btn_press_gradient);
        laymore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) context).replaceFrag(FragNewRelease.getInstance(), getContext().getResources().getString(R.string.drawer_new_release));
                Log.d("Sajal", "2 clicked");
            }
        });
        return laymore;

    }

    private LinearLayout prepareViewMoodsGenres(final MoGenres moGenres) {

        LinearLayout lay = (LinearLayout) inflater.inflate(R.layout.row_home_moods_genres_top, null);
        lay.setPadding(0, 12, 0, 12);
        lay.setBackgroundColor(Color.parseColor("#f6f6f6"));
        FrameLayout frameLayout1 = (FrameLayout) lay.findViewById(R.id.row_albumhome1);
        FrameLayout frameLayout2 = (FrameLayout) lay.findViewById(R.id.row_albumhome2);

        TextView textView1 = (TextView) lay.findViewById(R.id.tv_new_release_title1);
        TextView textView2 = (TextView) lay.findViewById(R.id.tv_new_release_title2);

        final String language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {
            textView1.setText(moGenres.getTitle1_Bangla());
            textView2.setText(moGenres.getTitle2_Bangla());
        }
        else
        {
            textView1.setText(moGenres.getTitle1());
            textView2.setText(moGenres.getTitle2());
        }



        frameLayout1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                Utils.setEventList(Globals.GENRE+" - "+moGenres.getTitle1());

                if(language.equals("BN"))
                {
                    ((MainActivity) context).replaceFrag(FragGenre.getInstance(moGenres.getId1()), moGenres.getTitle1_Bangla());
                    //context.startActivity(new Intent(context, FragExpandableGenre.class).putExtra("genre_id", moGenres.getId1()));
                    Log.e("SajalGENRETEST", "1 clicked" + moGenres.getTitle1());
                }
                else
                {
                    ((MainActivity) context).replaceFrag(FragGenre.getInstance(moGenres.getId1()), moGenres.getTitle1());
                    //context.startActivity(new Intent(context, FragExpandableGenre.class).putExtra("genre_id", moGenres.getId1()));
                    Log.e("SajalGENRETEST", "1 clicked" + moGenres.getTitle1());
                }



            }
        });
        frameLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                Utils.setEventList(Globals.GENRE+" - "+moGenres.getTitle2());

                if(language.equals("BN"))
                {
                    ((MainActivity) context).replaceFrag(FragGenre.getInstance(moGenres.getId2()), moGenres.getTitle2_Bangla()
                    );
                    //context.startActivity(new Intent(context, FragExpandableGenre.class).putExtra("genre_id", moGenres.getId2()));
                    Log.d("SajalGENRETEST", "2 clicked" + moGenres.getTitle2());
                }
                else
                {
                    ((MainActivity) context).replaceFrag(FragGenre.getInstance(moGenres.getId2()), moGenres.getTitle2());
                    //context.startActivity(new Intent(context, FragExpandableGenre.class).putExtra("genre_id", moGenres.getId2()));
                    Log.d("SajalGENRETEST", "2 clicked" + moGenres.getTitle2());
                }


            }
        });
        ImageView imageView1 = (ImageView) lay.findViewById(R.id.img_new_albums1);
        ImageView imageView2 = (ImageView) lay.findViewById(R.id.img_new_albums2);

        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width = (display.getWidth()) / 2;


        ViewGroup.LayoutParams params = imageView1.getLayoutParams();
        params.width = width;
        params.height = width;

        ViewGroup.LayoutParams params1 = imageView2.getLayoutParams();
        params1.width = width;
        params1.height = width;

        String imgUrl1 = TextUtils.isEmpty(moGenres.getImgUrl1()) ? Urls.BASE_URL + Urls.IMG_GENRE_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moGenres.getImgUrl1();
        Picasso.with(context)
                .load(imgUrl1)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView1);

        String imgUrl2 = TextUtils.isEmpty(moGenres.getImgurl2()) ? Urls.BASE_URL + Urls.IMG_GENRE_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_GENRE + moGenres.getImgurl2();
        Picasso.with(context)
                .load(imgUrl2)
                .placeholder(R.drawable.main_myplaylist)
                .into(imageView2);


        return lay;


    }

    private View makeHorizentalGridSongs(ArrayList<MoSong> songs) {

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        HorizontalScrollView hScroll = new HorizontalScrollView(context);

        LinearLayout lay = new LinearLayout(context);
        lay.setLayoutParams(params);
        lay.setPadding(10, 0, 10, 10);
        lay.setBackgroundColor(Color.parseColor("#f6f6f6"));
        GridView grid = new GridView(context);
        int width = (int) (CommonFunc.getPixels(150, context) * songs.size());
        //Log.e("WidthPIXEL", ":" + width);

        int height = ViewGroup.LayoutParams.WRAP_CONTENT;
        grid.setLayoutParams(new LinearLayout.LayoutParams(width, height));
        /*WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width = (display.getWidth()/2)*songs.size();
        int height= width/songs.size();*/
        grid.setLayoutParams(new LinearLayout.LayoutParams(width, height));
        grid.setNumColumns(songs.size());
        grid.setBackgroundColor(Color.parseColor("#f6f6f6"));
        grid.setHorizontalSpacing(CommonFunc.getPixel(context, 5));


        grid.setHorizontalFadingEdgeEnabled(true);
        adSongs = new HAdSongs(context, R.layout.row_artist_top, songs);
        grid.setAdapter(adSongs);

        lay.addView(grid);
        hScroll.addView(lay);

        Log.d("Sajal", songs.size() + " size on make");

        return hScroll;

    }


    private View makeHorizentalGridArtists(ArrayList<MoArtist> artists) {


        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        HorizontalScrollView hScroll = new HorizontalScrollView(context);

        LinearLayout lay = new LinearLayout(context);
        lay.setLayoutParams(params);
        lay.setPadding(10, 0, 10, 10);
        lay.setBackgroundColor(Color.parseColor("#f6f6f6"));
        GridView grid = new GridView(context);
        int width = (int) (CommonFunc.getPixels(150, context) * artists.size());
        Log.e("WidthPIXEL", ":" + width);

        int height = ViewGroup.LayoutParams.WRAP_CONTENT;
        grid.setLayoutParams(new LinearLayout.LayoutParams(width, height));
        grid.setNumColumns(artists.size());
        grid.setBackgroundColor(Color.parseColor("#f6f6f6"));
        grid.setHorizontalSpacing(CommonFunc.getPixel(context, 5));


        grid.setHorizontalFadingEdgeEnabled(true);
        adArtist = new HAdArtist(context, R.layout.row_artist_top, artists);
        grid.setAdapter(adArtist);

        lay.addView(grid);
        hScroll.addView(lay);

        Log.d("Sajal", artists.size() + " size on make");

        return hScroll;

    }


    private View makeHorizentalGrid(ArrayList<MoAlbum> albums) {

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        HorizontalScrollView hScroll = new HorizontalScrollView(context);

        LinearLayout lay = new LinearLayout(context);
        lay.setLayoutParams(params);
        lay.setPadding(10, 0, 10, 10);
        lay.setBackgroundColor(Color.parseColor("#f6f6f6"));
        GridView grid = new GridView(context);
        int width = CommonFunc.getPixel(context, 150) * albums.size();
        int height = ViewGroup.LayoutParams.WRAP_CONTENT;
        grid.setLayoutParams(new LinearLayout.LayoutParams(width, height));
        grid.setNumColumns(albums.size());
        grid.setBackgroundColor(Color.parseColor("#f6f6f6"));
        grid.setHorizontalSpacing(CommonFunc.getPixel(context, 5));


        adapter = new HAdAlbum(context, R.layout.row_home_top, albums);
        grid.setAdapter(adapter);

        lay.addView(grid);
        hScroll.addView(lay);

        Log.d("Sajal", albums.size() + " size on make");

        return hScroll;


    }

    private View makeHorizentalGridNewRelease(ArrayList<MoAlbum> albums) {

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        HorizontalScrollView hScroll = new HorizontalScrollView(context);

        LinearLayout lay = new LinearLayout(context);
        lay.setLayoutParams(params);
        lay.setPadding(10, 0, 10, 10);
        lay.setBackgroundColor(Color.parseColor("#f6f6f6"));
        GridView grid = new GridView(context);
        int width = CommonFunc.getPixel(context, 150) * albums.size();
        int height = ViewGroup.LayoutParams.WRAP_CONTENT;
        grid.setLayoutParams(new LinearLayout.LayoutParams(width, height));
        grid.setNumColumns(albums.size());
        grid.setBackgroundColor(Color.parseColor("#f6f6f6"));
        grid.setHorizontalSpacing(CommonFunc.getPixel(context, 5));

        adapterNew = new HAdNewRelease(context, R.layout.row_home_top, albums);
        grid.setAdapter(adapterNew);

        lay.addView(grid);
        hScroll.addView(lay);

        Log.d("Sajal", albums.size() + " size on make");

        return hScroll;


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
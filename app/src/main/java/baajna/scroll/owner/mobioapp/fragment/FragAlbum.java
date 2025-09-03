package baajna.scroll.owner.mobioapp.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SearchView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdAlbum;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.EndlessRecyclerViewScrollListener;
import baajna.scroll.owner.mobioapp.utils.EndlessScrollListener;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.SpacesItemDecoration;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Jewel on 1/24/2016.
 */
public class FragAlbum extends Fragment implements SearchView.OnQueryTextListener {
    private RecyclerView recyclerView;
    public static AdAlbum adapter;
    private View view;
    private int start_count;
    private ProgressBar progressBar,progressbarButtom;
    private SwipeRefreshLayout swipeRefreshLayout;
    public ArrayList<MoAlbum> albums;
    public ArrayList<MoSong> moSongs;
    private EndlessRecyclerViewScrollListener listScrollListener;

    private MusicService musicService;
    private int previousCout=0;

    public static FragAlbum getInstance() {
        FragAlbum fragAlbum = new FragAlbum();
        return fragAlbum;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.frag_recycler, container, false);
        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // for google analytics
        Utils.addScreenViewOnGoogleAnalytics(Globals.MENU_ALBUMS);

        setHasOptionsMenu(true);
        initViews();
        setListener();
        //loadData();
        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressBar.getVisibility() != View.VISIBLE)
                progressBar.setVisibility(View.VISIBLE);
            //loadData();
            loadDataNew();

        } else {
            prepareDis();
        }
    }


    private void initViews() {
        musicService = ((MainActivity) getContext()).musicService;

        progressBar = (ProgressBar) view.findViewById(R.id.progressBar);
        progressbarButtom = (ProgressBar) view.findViewById(R.id.progressBarButtom);
        recyclerView = (RecyclerView) view.findViewById(R.id.recycler_view);
        //swipeRefreshLayout = (SwipeRefreshLayout) view.findViewById(R.id.swipeRefreshLayout);


        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 2);
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.addItemDecoration(new SpacesItemDecoration(20));
        //swipeRefreshLayout.setOnRefreshListener(this);

        prepareDis();

        adapter = new AdAlbum(FragAlbum.this, getActivity(), albums);
        recyclerView.setAdapter(adapter);

        listScrollListener = new EndlessRecyclerViewScrollListener(gridLayoutManager) {
            @Override
            public void onLoadMore(int nextPage, int totalItemsCount, RecyclerView view) {
                //Do your code

                Log.e("Load_More nxt", "________________" + nextPage);
                Log.e("Load_More total", "________________" + totalItemsCount);

                  getDbData();
                    if (InternetConnectivity.isConnectedToInternet(getContext())) {
                        if (progressbarButtom.getVisibility() != View.VISIBLE)
                            progressbarButtom.setVisibility(View.VISIBLE);

                        loadDataNew();
                    }

                }

        };

        recyclerView.addOnScrollListener(listScrollListener);

    }

    private void setListener() {


    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        menu.clear();
        inflater.inflate(R.menu.menu_main, menu);

        final MenuItem item = menu.findItem(R.id.menu_search);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        searchView.setOnQueryTextListener(this);

        MenuItemCompat.setOnActionExpandListener(item,
                new MenuItemCompat.OnActionExpandListener() {
                    @Override
                    public boolean onMenuItemActionCollapse(MenuItem item) {
                        // Do something when collapsed
//                        adapter.setFilter(albums);
                        return true; // Return true to collapse action view
                    }

                    @Override
                    public boolean onMenuItemActionExpand(MenuItem item) {
                        // Do something when expanded
                        return true; // Return true to expand action view
                    }
                });
    }

    @Override
    public boolean onQueryTextChange(String newText) {

        Log.e("AlbumFilterSKD", "is filtering");
        adapter.filter(newText);

        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        Log.e("AlbumFilterSKD", "is working");
        adapter.filter(query);
        return false;
    }

    @SuppressLint("LongLogTag")
    private void loadData()
    {
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", start_count + " ");
            client.post(Urls.BASE_URL + "index.php/api/album_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("ALBUM_LIST_SKD", response.toString());
                        progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout.isRefreshing()) {
                        swipeRefreshLayout.setRefreshing(false);
                    }
                    if (CommunicationLayer.parseAlbumListPost(response) == 1) {

                        prepareDis();
                        Log.e("ALBUM_LOADED_ONLINE",":"+start_count);

                    }

                }
            });


        } else {
            prepareDis();
            Log.e("ALBUM_LOADED_ELSE",":"+start_count);
        }
    }


    @SuppressLint("LongLogTag")
    private void loadDataNew()
    {
        Log.e("Load_More","_____________ loadDataNew Count "+start_count);

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", start_count);
            params.put("limit",6);
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "album_list_with_song_info", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("Load_More JSON", response.toString());

                    if (progressbarButtom.getVisibility() == View.VISIBLE)
                        progressbarButtom.setVisibility(View.GONE);

                    if (progressBar.getVisibility() == View.VISIBLE)
                        progressBar.setVisibility(View.GONE);

                    if (CommunicationLayer.parseAlbumListPostNew(response) == 1) {
                        prepareDis();
                        Log.e("ALBUM_LOADED_ONLINE",":"+start_count);

                    }

                }
            });


        } else {
            prepareDis();
            Log.e("ALBUM_LOADED_ELSE",":"+start_count);
        }
    }


    private void getDbData()
    {
        DbManager myDb = new DbManager(getActivity());
        albums = myDb.getAlbums(DbManager.SQL_ALBUMS_TOP);
        start_count=albums.size();
    }
    private void prepareDis() {


        getDbData();

      /*  //My testing
        Log.e("Load_Album",start_count+"");
        for(int i=0;i<start_count;i++)
        {
            Log.e("____________________",""+albums.get(i).getId());
            Log.e("____________________",""+albums.get(i).getImgUrl());
            Log.e("____________________",""+albums.get(i).getTitle());
            Log.e("ArtistId____________",""+albums.get(i).getArtistId());
            Log.e("____________________",""+albums.get(i).getGenreId());
            Log.e("____________________",""+albums.get(i).getReleaseDate());
            Log.e("____________________",""+albums.get(i).getLastModTime());
        }

        Log.d("","++++++++++++++++++++");*/

       // moSongs = myDb.getSongInfo(DbManager.SQL_TABLE_SONG_INFO);

       /* Log.e("Load_Song",moSongs.size()+"");
        for(int i=0;i<moSongs.size();i++)
        {
            Log.e("ID_________",moSongs.get(i).getId()+"");
            Log.e("Index______",moSongs.get(i).getIndex()+"");
            Log.e("ImgUrl_____",moSongs.get(i).getImgUrl()+"");
            Log.e("Title______",moSongs.get(i).getTitle()+"");
            Log.e("FileName___",moSongs.get(i).getFileName()+"");
            Log.e("SongDetails_",moSongs.get(i).getSongDetails()+"");
            Log.e("Duration____",moSongs.get(i).getDuration()+"");
            Log.e("AlbumId_____",moSongs.get(i).getAlbumId()+"");
            Log.e("Album_name__",moSongs.get(i).getAlbum_name()+"");
            Log.e("GenreId_____",moSongs.get(i).getId()+"");
            Log.e("SubGenreId__",moSongs.get(i).getSubGenreId()+"");
            Log.e("ArtistId____",moSongs.get(i).getArtistId()+"");
            Log.e("Artist_name_",moSongs.get(i).getArtist_name()+"");
            Log.e("LastModTime_",moSongs.get(i).getLastModTime()+"");
            Log.e("","##################");
        }*/


        //adapter.setData(albums);

        if(adapter!=null) {
            adapter.setData(previousCout,albums);
            previousCout=albums.size();
        }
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

    /*@Override
    public void onRefresh() {
        if (InternetConnectivity.isConnectedToInternet(getContext())) {
           // loadData();
            loadDataNew();
        }
        else
            swipeRefreshLayout.setRefreshing(true);
    }*/
}
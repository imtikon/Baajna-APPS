package baajna.scroll.owner.mobioapp.fragment;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.widget.SearchView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.ExpandableListAdapter;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.HeaderContent;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import cz.msebera.android.httpclient.Header;

public class FragSearch extends Fragment implements SearchView.OnQueryTextListener, SearchView.OnCloseListener, View.OnFocusChangeListener {


    private SearchView searchView;
    private ExpandableListAdapter expandableListAdapter;
    private ExpandableListView expandableListView;
    private SearchManager searchManager;
    public ActionBar actionBar;
    private Toolbar toolbar;
    private MenuItem searchItem;
    private int start_album, start_artist, start_song;
    View view;

    private ArrayList<MoAlbum> albumList;
    private ArrayList<MoArtist> artistList;
    private ArrayList<MoSong> songList;
    private ArrayList<MoGenres> genreList;


    private boolean isLoadMore = true;

    private ArrayList<HeaderContent> parentList = new ArrayList<HeaderContent>();
    private ArrayList<HeaderContent> originalList = new ArrayList<HeaderContent>();

    public static FragSearch getInstance() {
        FragSearch fragSearch = new FragSearch();
        return fragSearch;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.lay_activity_search, container, false);

        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setHasOptionsMenu(true);
        searchManager = (SearchManager) getActivity().getSystemService(Context.SEARCH_SERVICE);
        displayList();

        //expandAll();
    }

    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        // Inflate the menu; this adds items to the action bar if it is present.
        //getActivity().getMenuInflater().inflate(R.menu.menu_main, menu);
        //getActivity().getMenuInflater().inflate(R.menu.menu_search, menu);
        menu.clear();
        inflater.inflate(R.menu.menu_search, menu);
        //final MenuItem item = menu.findItem(R.id.menu_search);

        searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) MenuItemCompat.getActionView(searchItem);
        searchView.setSearchableInfo
                (searchManager.getSearchableInfo(getActivity().getComponentName()));
        searchView.setIconifiedByDefault(false);
        searchView.setOnQueryTextListener(this);
        searchView.setOnCloseListener(this);
        searchView.requestFocus();


    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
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

    private void expandAll() {
        int count = expandableListAdapter.getGroupCount();
        for (int i = 0; i < count; i++) {
            expandableListView.expandGroup(i);
        }
    }


    //method to expand all groups
    private void displayList() {

        expandableListView = (ExpandableListView) view.findViewById(R.id.expandableList);

        //display the list
        //loadData();

        //previous Code here, its work internet connection check & load data otherwise show data in local db
       /* if (InternetConnectivity.isConnectedToInternet(getActivity())) {
        *//*if (progressBar.getVisibility() != View.VISIBLE)
                progressBar.setVisibility(View.VISIBLE);*//*

            loadData();
        } else {
            prepareDis(isLoadMore);
        }*/


        // New code just show data in local db
        prepareDis(isLoadMore);

        Log.e("TAG","________________"+"displayList is called");
    }


    private void loadData() {
        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", start_album + " ");
            client.post(Urls.BASE_URL + "index.php/api/album_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    /*if (progressBar.getVisibility() == View.VISIBLE)
                        progressBar.setVisibility(View.GONE);*/

                    Log.e("ALBUM_LIST_SKD_API", response.toString());
                    if (CommunicationLayer.parseAlbumListPost(response) == 1) {
                        //prepareDis(isLoadMore);

                    }

                }
            });

        }
        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", start_song + " ");
            client.post(Urls.BASE_URL + "index.php/api/show_all_songs", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    /*if (progressBar.getVisibility() == View.VISIBLE)
                        progressBar.setVisibility(View.GONE);*/
                    Log.e("SONG_LIST_SKD_API", response.toString());
                    if (CommunicationLayer.parseSongData(response) == 1) {
                        //prepareDis(isLoadMore);
                    }

                }
            });

        }

        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {

            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", start_artist + " ");
            client.post(Urls.BASE_URL + "index.php/api/artist_list_new", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    /*if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);*/

                    Log.e("ARTIST_LIST_SKD_API", response.toString());
                    if (CommunicationLayer.parseArtistListData(response) == 1) {
                        //prepareDis(isLoadMore);
                    }
                }
            });

        }
        if (InternetConnectivity.isConnectedToInternet(MyApp.getAppContext())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.add("sync_time", "2015-04-04");
            client.post(Urls.BASE_URL + "index.php/api/get_genre_list", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.e("GENRE_LIST_SKD", response.toString());

                    if (CommunicationLayer.parseGenreListData(response) == 1) {
                        //prepareDis(isLoadMore);
                        if (isLoadMore) {
                            prepareDis(isLoadMore);

                        }
                        //loadMoreData();
                    }
                }
            });

        } else {

        }
/*
        expandableListView.onLoadMoreComplete();

//        if (isLoadMore) {
//            prepareDis(isLoadMore);
//        } else {
//
//            loadMoreData();
//        }

        if (isLoadMore) {
            prepareDis(isLoadMore);
        }
        loadMoreData();
        expandableListView.onLoadMoreComplete();*/
    }


    private void prepareDis(boolean isFirst) {
        Log.e("TAG","________________"+"displayList is called");
        parentList.removeAll(parentList);

        ArrayList<Object> list = new ArrayList<>();
        DbManager dbManager = new DbManager(MyApp.getAppContext());


        albumList = dbManager.getAlbums(DbManager.SQL_ALBUMS_TOP);
        start_album = albumList.size();
        //previously code
       // songList = dbManager.getSearchSongs(DbManager.SQL_SEARCH_SONGS);

        //Newly added
        songList = dbManager.getSongs(DbManager.SQL_TABLE_SONG_FOR_SEARCH);

        Log.e("TAG","Song list size______________________"+songList.size());

        for(int i=0;i<songList.size();i++)
        {
            Log.e("TAG","Song Title_________"+songList.get(i).getTitle());
            Log.e("TAG","Song Artist Name_________"+songList.get(i).getArtist_name());
            Log.e("TAG","Song Image Url_________"+songList.get(i).getImgUrl());
            Log.e("TAG","Song File_________"+songList.get(i).getFileName());
        }

        start_song = songList.size();
        artistList = dbManager.getArtsts(DbManager.SQL_ARTISTS);
        start_artist = artistList.size();
        genreList = dbManager.getGenres(DbManager.SQL_GENRES);
        dbManager.close();

        if (albumList != null && albumList.size() > 0) {
            list = new ArrayList<>();
            for (MoAlbum info : albumList) {
                list.add(info);
                //expandableListView.onLoadMoreComplete();
            }

            HeaderContent headerContent = new HeaderContent("ALBUMS", list);
            parentList.add(headerContent);

            if (expandableListAdapter != null) {
                Log.e("Album_list", ":" + albumList.size());

                expandableListAdapter.notifyDataSetChanged();
            }
        }

        if (songList != null && songList.size() > 0) {
            list = new ArrayList<>();
            int cnt=0;
            for (MoSong info : songList) {

                list.add(info);
            }
            HeaderContent headerContent = new HeaderContent("SONGS", list);
            parentList.add(headerContent);


            if (expandableListAdapter != null) {
                Log.e("Song_list", ":" + songList.size());
                expandableListAdapter.notifyDataSetChanged();
            }
        }


        if (artistList != null && artistList.size() > 0) {
            list = new ArrayList<>();
            for (MoArtist info : artistList) {
                list.add(info);

            }
            HeaderContent headerContent = new HeaderContent("ARTISTS", list);
            parentList.add(headerContent);


            if (expandableListAdapter != null) {

                Log.e("Artist_list", ":" + artistList.size());

                expandableListAdapter.notifyDataSetChanged();
            }
        }

        if (genreList != null && genreList.size() > 0) {
            list = new ArrayList<>();
            for (MoGenres info : genreList) {
                list.add(info);
            }

            HeaderContent headerContent = new HeaderContent("GENRES", list);
            parentList.add(headerContent);


            if (expandableListAdapter != null) {

                Log.e("Genre_list", ":" + genreList.size());
                expandableListAdapter.notifyDataSetChanged();
            }
        }


        Log.e("Data is ", "al___________" + dbManager.getAlbums(DbManager.SQL_ALBUMS_TOP));

        Log.e("Data is ", "ar___________" + dbManager.getArtsts(DbManager.SQL_ARTISTS));

        Log.e("Data is ", "s___________" + dbManager.getSearchSongs(DbManager.SQL_SEARCH_SONGS));

        Log.e("Data is", "g__________" + dbManager.getGenres(DbManager.SQL_GENRES));


        expandableListAdapter = new ExpandableListAdapter(getContext(), parentList);

        //attach the adapter to the list
        expandableListView.setAdapter(expandableListAdapter);
        /*expandableListView.setOnLoadMoreListener(new LoadMoreExpandable.OnLoadMoreListener() {
            @Override
            public void onLoadMore() {
                isLoadMore = false;
                Log.e("Load More", "_____________________");
                // prevoius code
              //  loadData();
            }
        });*/
        originalList.addAll(parentList);
    }

    private void loadMoreData() {

        DbManager dbManager = new DbManager(MyApp.getAppContext());
        ArrayList<MoAlbum> listAlbum = dbManager.getAlbums(DbManager.SQL_ALBUMS_TOP);
        ArrayList<MoSong> listSong = dbManager.getSearchSongs(DbManager.SQL_SEARCH_SONGS);
        ArrayList<MoArtist> listArtist = dbManager.getArtsts(DbManager.SQL_ARTISTS);
        ArrayList<MoGenres> listGenre = dbManager.getGenres(DbManager.SQL_GENRES);

        Log.e("Load More", "________________" + listAlbum.size());

        if (parentList.size() < 1) return;
        if (parentList.get(0).getChildList().size() > 0)
            try {
                parentList.get(0).getChildList().clear();
                parentList.get(0).getChildList().addAll(listAlbum);
            } catch (Exception e) {
                Log.e("Album_search", ":" + e);
            }


        if (parentList.size() < 1) return;
        if (parentList.get(1).getChildList().size() > 0)
            try {
                parentList.get(1).getChildList().clear();
                parentList.get(1).getChildList().addAll(listSong);
            } catch (Exception e) {
                Log.e("Song_search", ":" + e);
            }


        //parentList.get(1).getChildList().addAll(listSong);
        if (parentList.size() < 1) return;
        try {
            if (parentList.get(2).getChildList().size() > 0)

                parentList.get(2).getChildList().clear();
            parentList.get(2).getChildList().addAll(listArtist);
        } catch (Exception e) {
            Log.e("Artist_search", ":" + e);
        }


        if (parentList.size() < 1) return;
        try {
            if (parentList.get(3).getChildList().size() > 0)

                parentList.get(3).getChildList().clear();
            parentList.get(3).getChildList().addAll(listGenre);
        } catch (Exception e) {
            Log.e("Genre_search", ":" + e);
        }

        if (expandableListAdapter != null) {
            Log.e("Load More", "________________");
            expandableListAdapter.notifyDataSetChanged();
        }

//        if(!isLoadMore) {
//            expandAll();
//        }
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        expandableListAdapter.filterData("");

        return false;

    }


    @Override
    public boolean onQueryTextChange(String query) {
        expandableListAdapter.filterData(query);
        //filterData(query);
        expandAll();
        return false;
    }

    @Override
    public boolean onClose() {
        expandableListAdapter.filterData("");
        //filterData("");
        expandAll();
        return false;
    }


    @Override
    public void onFocusChange(View v, boolean hasFocus) {

    }
}

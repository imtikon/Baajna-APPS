package baajna.scroll.owner.mobioapp.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v7.widget.GridLayoutManager;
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

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.SpacesItemDecoration;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.adapter.AdNewRelease;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.utils.Globals;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Jewel on 1/24/2016.
 */
public class FragNewRelease extends Fragment implements SearchView.OnQueryTextListener{
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    //private AdNewRelease adapter;
    public static AdNewRelease adapter;
    private View view;
    public ArrayList<MoAlbum> albums;
    private MusicService musicService;

    public static FragNewRelease getInstance() {
        FragNewRelease fragNewRelease = new FragNewRelease();
        return fragNewRelease;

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
        Utils.addScreenViewOnGoogleAnalytics(Globals.MENU_NEW_RELEASE);

        setHasOptionsMenu(true);
        initViews();
        //getOnlineData();
        if (InternetConnectivity.isConnectedToInternet(getContext())) {
            if (progressBar.getVisibility() != View.VISIBLE)
                progressBar.setVisibility(View.VISIBLE);
            getOnlineData();
        } else {
            prepareDis();
        }

    }


    private void initViews() {
        //albums = new ArrayList<>();

        musicService = ((MainActivity) getContext()).musicService;
        progressBar = (ProgressBar) view.findViewById(R.id.progressBar);
        recyclerView = (RecyclerView) view.findViewById(R.id.recycler_view);
        prepareDis();
        adapter = new AdNewRelease(FragNewRelease.this,getActivity(),albums);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        recyclerView.addItemDecoration(new SpacesItemDecoration(20));
        recyclerView.setAdapter(adapter);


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
                        //adapter.setFilter(albums);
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

    /*private ArrayList<MoAlbum> filter(ArrayList<MoAlbum> albums, String query) {
        query = query.toLowerCase();

        final ArrayList<MoAlbum> filteredModelList = new ArrayList<>();
        for (MoAlbum album : albums) {
            final String text = album.getTitle().toLowerCase();
            if (text.contains(query)) {
                filteredModelList.add(album);
            }
        }
        return filteredModelList;
    }*/


    public void getOnlineData() {
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("type", "NRA");
            params.put("limit", 30);
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "list_data", params,new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressBar.getVisibility() == View.VISIBLE)
                        progressBar.setVisibility(View.GONE);
                    Log.e("STAG NEW RLZ","__"+response);
                    //Globals.releaseDateLimit = CommunicationLayer.parseNewReleaseDate(response);
                    if (CommunicationLayer.parseNewRelease(response) == 1) {
                        prepareDis();
                    }
                }
            });
        } else {
            prepareDis();
        }

    }

    private void prepareDis() {
        DbManager db = new DbManager(getActivity());
        albums=db.getNewreleases(DbManager.SQL_NEW_RELEASE);

        db.close();
        if(adapter!=null){
            adapter.setData(albums);
        }
    }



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
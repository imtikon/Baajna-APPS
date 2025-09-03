package baajna.scroll.owner.mobioapp.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v7.widget.DefaultItemAnimator;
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

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.utils.EndlessRecyclerViewScrollListener;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdArtist;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;

import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Jewel on 1/24/2016.
 */
public class FragArtist extends Fragment implements SearchView.OnQueryTextListener {
    private EndlessRecyclerViewScrollListener listScrollListener;
    private RecyclerView recyclerView;
    private AdArtist adapter;
    private View view;
    private ProgressBar progressbar, progressbarButtom;
    private ArrayList<MoArtist> artists;
    private int startOffset = 0;


    public static FragArtist getInstance() {

        FragArtist fragArtist = new FragArtist();
        return fragArtist;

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
        Utils.addScreenViewOnGoogleAnalytics(Globals.MENU_ARTISTS);

        setHasOptionsMenu(true);
        initViews();

        //loadData();
        //prepareDis();
        if (InternetConnectivity.isConnectedToInternet(getContext())) {
          /*  if (progressbar.getVisibility() != View.VISIBLE)
                progressbar.setVisibility(View.VISIBLE);
            loadData(startOffset);*/
            if (progressbar.getVisibility() == View.VISIBLE)
                progressbar.setVisibility(View.GONE);
        } else {
            prepareDis();
        }

    }


    private void initViews() {

        recyclerView = (RecyclerView) view.findViewById(R.id.recycler_view);
        artists = new ArrayList<>();
        progressbar = (ProgressBar) view.findViewById(R.id.progressBar);
        progressbarButtom = (ProgressBar) view.findViewById(R.id.progressBarButtom);

        //recyclerView.addItemDecoration(new SpacesItemDecorationList(4));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        //recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);

        prepareDis();


        adapter = new AdArtist(getActivity(), artists);
        recyclerView.setAdapter(adapter);


        listScrollListener = new EndlessRecyclerViewScrollListener(layoutManager) {
            @Override
            public void onLoadMore(int nextPage, int totalItemsCount, RecyclerView view) {
                //Do your code

                if (InternetConnectivity.isConnectedToInternet(getContext())) {
                    if (progressbarButtom.getVisibility() != View.VISIBLE)
                        progressbarButtom.setVisibility(View.VISIBLE);

                    // In home page 10 artist has been loaded for this reason
                    //startOffset=artists.size();

                    Log.e("STAG Atrist size","________________"+artists.size());
                    if(artists.size()<=10)
                    {
                        loadData(0);
                    }
                    else {
                        loadData(artists.size());
                    }
                }

            }
        };

        recyclerView.addOnScrollListener(listScrollListener);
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
                        adapter.setFilter(artists);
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
        final ArrayList<MoArtist> filteredModelList = filter(artists, newText);
        adapter.setFilter(filteredModelList);
        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    private ArrayList<MoArtist> filter(ArrayList<MoArtist> artists, String query) {
        query = query.toLowerCase();

        final ArrayList<MoArtist> filteredModelList = new ArrayList<>();
        for (MoArtist artist : artists) {
            final String text = artist.getName().toLowerCase();
            if (text.contains(query)) {
                filteredModelList.add(artist);
            }
        }
        return filteredModelList;
    }


    private void loadData(int offset) {

        if (InternetConnectivity.isConnectedToInternet(getActivity())) {

            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("offset", offset);
            params.put("limit", 10);
            params.put("type", "AR");  // AR means Atrist
            client.post(Urls.BASE_URL_TEST + Urls.BASE_URL_TEST_EXTENSION + "list_data", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);

                    if (progressbarButtom.getVisibility() == View.VISIBLE)
                        progressbarButtom.setVisibility(View.GONE);

                    Log.e("artist_list_json","________"+response.toString());
                    if (CommunicationLayer.parseArtistListData(response) == 1) {
                        prepareDis();
                    } else {

                    }

                }

            });


        } else {
            prepareDis();
        }
    }

    private void prepareDis() {

        DbManager db = new DbManager(MyApp.getAppContext());
        artists = db.getArtsts(DbManager.SQL_ARTISTS);
        int i=1;

        Log.e("artist_name_size","____________________________ "+i+" -- "+artists.size());
       /* for (int i = 0; i < artists.size(); i++) {

            Log.e("artist_name",i+"________________-"+artists.get(i).getName());
        }
*/
        if (artists.size() > 0)
            view.findViewById(R.id.tv_empty).setVisibility(View.GONE);
        else
            view.findViewById(R.id.tv_empty).setVisibility(View.VISIBLE);
        db.close();

        //adapter.setData(artists);


        if (adapter != null) {
            adapter.setData(artists, startOffset);
           // startOffset=artists.size();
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


}
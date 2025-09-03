package baajna.scroll.owner.mobioapp.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.MenuItemCompat;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SearchView;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.adapter.AdPopupList;
import baajna.scroll.owner.mobioapp.adapter.AdSubGenres;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.datamodel.MoSubGenre;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.SpacesItemDecoration;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Jewel on 1/24/2016.
 */
public class FragSubGenres extends Fragment implements SearchView.OnQueryTextListener {
    private static final String TYPE = "type", GENRE = "genre_id";
    MoArtist artist;
    MoGenres genre;
    MoSubGenre subGenre;

    private ProgressBar progressbar;
    private RecyclerView recyclerView;
    private AdSubGenres adapter;
    private View view;
    private int lastExpandedPosition = -1, artistId, genreId, type;
    private ArrayList<MoAlbum> albums;
    private ArrayList<MoSubGenre> subGenres;
    Context context;
    private MusicService musicService;

    public static FragSubGenres getInstance(int genreId) {
        FragSubGenres fragSubGenres = new FragSubGenres();
        Bundle bundle = new Bundle();
        bundle.putInt(GENRE, genreId);
        //bundle.putInt(TYPE, type);
        fragSubGenres.setArguments(bundle);
        return fragSubGenres;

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
        Utils.addScreenViewOnGoogleAnalytics(Globals.ALL_SUB_GENRES);

        //setHasOptionsMenu(true);
        initViews();
        setListener();
        //loadData();
        getGenreListOnline();
    }


    private void initViews() {

        musicService=((MainActivity)getContext()).musicService;
        albums = new ArrayList<>();
        recyclerView = (RecyclerView) view.findViewById(R.id.recycler_view);
        adapter = new AdSubGenres(getActivity()) {
            @Override
            public void onAfterClick(View view, int position) {
                switch (view.getId()) {
                    case R.id.lay_new_release_options:
                        showPopup(view, position);
                        break;
                }
            }
        };
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        recyclerView.addItemDecoration(new SpacesItemDecoration(20));
        recyclerView.setAdapter(adapter);
        genreId = getArguments().getInt(GENRE);
        //type = getArguments().getInt(TYPE);


    }

    private void setListener() {


    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_main, menu);

        final MenuItem item = menu.findItem(R.id.menu_search);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        //searchView.setOnQueryTextListener(this);

        MenuItemCompat.setOnActionExpandListener(item,
                new MenuItemCompat.OnActionExpandListener() {
                    @Override
                    public boolean onMenuItemActionCollapse(MenuItem item) {
                        // Do something when collapsed
                        adapter.setFilter(subGenres);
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
        final ArrayList<MoSubGenre> filteredModelList = filter(subGenres, newText);
        adapter.setFilter(filteredModelList);
        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    private ArrayList<MoSubGenre> filter(ArrayList<MoSubGenre> albums, String query) {
        query = query.toLowerCase();

        final ArrayList<MoSubGenre> filteredModelList = new ArrayList<>();
        for (MoSubGenre album : albums)
        {
            final String text = album.getName().toLowerCase();
            if (text.contains(query)) {
                filteredModelList.add(album);
            }
        }
        return filteredModelList;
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
                    //progressbar.setVisibility(View.GONE);
                    Gson gson=new Gson();
                    try
                    {
                        MoSubGenre[] genres=gson.fromJson(response.getJSONArray("sub_genre_list").toString(), MoSubGenre[].class);
                        DbManager db=new DbManager(context);
                        db.addSubGenres(new ArrayList<MoSubGenre>(Arrays.asList(genres)));
                        db.close();
                        prepareDis();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        }
    }

    private void prepareDis() {
        DbManager myDb = new DbManager(getContext());
        genre=new MoGenres();
        subGenre = new MoSubGenre();

        genre = myDb.getGenre(genreId);
        subGenres = myDb.getSubGenres(genreId);
        myDb.close();
        adapter.setData(subGenres);
        //SparkleApp.getInstance().setAlbumList(albums);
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

    private void showPopup(View anchorView, final int position) {

        final int viewPos = position;
        View popupView = LayoutInflater.from(getContext()).inflate(R.layout.popup_layout, null);

        final PopupWindow popupWindow = new PopupWindow(popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);


        // If the PopupWindow should be focusable
        popupWindow.setFocusable(true);

        // If you need the PopupWindow to dismiss when when touched outside
        popupWindow.setBackgroundDrawable(new ColorDrawable());

        int location[] = new int[2];

        // Get the View's(the one that was clicked in the Fragment) location
        anchorView.getLocationOnScreen(location);

        // Using location, the PopupWindow will be displayed right under anchorView
        popupWindow.showAtLocation(anchorView, Gravity.NO_GRAVITY,
                location[0], location[1] + anchorView.getHeight());

        TextView tvPlayAll = (TextView) popupView.findViewById(R.id.tv_play_all);
        TextView tvAddQueue = (TextView) popupView.findViewById(R.id.tv_add_to_queue);
        TextView tvPlayList = (TextView) popupView.findViewById(R.id.tv_add_to_playlist);
        TextView tvDownload = (TextView) popupView.findViewById(R.id.tv_download);

        tvPlayAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int albumId = albums.get(viewPos).getId();

                DbManager db = new DbManager(getContext());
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

                    if (songs.get(0).getId() == MusicService.songs.get(i).getId()) {
                        MusicService.songPosn = i;
                        break;
                    }
                }
                //MainActivity.instance.initialLoadingImageOfsongbarPlayButton();
                if (musicService.isRunning) {
                    musicService.playSong(MusicService.songPosn);
                } else {

                    Intent startIntent = new Intent(getContext(), MusicService.class);
                    startIntent.setAction(MusicService.MAIN_ACTION);
                    getContext().startService(startIntent);
                }
                //Toast.makeText(MyApp.getAppContext(), "Added to music player", Toast.LENGTH_LONG).show();
                Context context= MyApp.getAppContext();
                LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot =inflater.inflate(R.layout.custom_toast_player, null);

                Toast customtoast=new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
                popupWindow.dismiss();
            }
        });
        tvAddQueue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int albumId = albums.get(viewPos).getId();

                DbManager db = new DbManager(getContext());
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
                db.close();
                //Toast.makeText(MyApp.getAppContext(), "Added player queue", Toast.LENGTH_LONG).show();
                Context context= MyApp.getAppContext();
                LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot =inflater.inflate(R.layout.custom_toast_album, null);

                Toast customtoast=new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
                //Toast.makeText(MyApp.getAppContext(), "Added player queue", Toast.LENGTH_LONG).show();
                popupWindow.dismiss();
                popupWindow.dismiss();
            }
        });

        tvPlayList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(getContext());
                dialog.setContentView(R.layout.popup_playlist);
                dialog.setTitle("Add to playlist");

                DbManager db = new DbManager(getContext());
                final ArrayList<MoPlayList> playList1 = db.getPlayListName();
                db.close();


                RecyclerView listView = (RecyclerView) dialog.findViewById(R.id.recycler_view);
                listView.setLayoutManager(new LinearLayoutManager(getContext()));
                AdPopupList adapter = new AdPopupList(getContext()) {
                    @Override
                    public void onAfterClick(int position) {
                        int playlistId = playList1.get(position).getId();
                        int albumId = albums.get(viewPos).getId();
                        DbManager db = new DbManager(getContext());
                        ArrayList<MoSong> songs = db.getSongsByAlbum(albumId);

                        ArrayList<MoPlayList> playLists = new ArrayList<MoPlayList>();
                        MoPlayList playList;
                        for (int i = 0; i < songs.size(); i++) {
                            playList = new MoPlayList();
                            playList.setId(playlistId);
                            playList.setSongId(songs.get(i).getId());

                            playLists.add(playList);
                        }
                        db.addPlayLists(playLists);
                        db.close();
                        Log.d("Jewel", "a " + playLists.size() + ": " + albumId);
                        dialog.dismiss();
                        Context context= MyApp.getAppContext();
                        LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                        View customToastroot =inflater.inflate(R.layout.custom_toast_album_playlist, null);

                        Toast customtoast=new Toast(context);

                        customtoast.setView(customToastroot);
                        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                        customtoast.setDuration(Toast.LENGTH_LONG);
                        customtoast.show();

                    }
                };
                adapter.setData(playList1);
                //listView.setAdapter(new ArrayAdapter<String>(getContext(),android.R.layout.simple_list_item_1,data ));
                listView.setAdapter(adapter);


                TextView tvCreate = (TextView) dialog.findViewById(R.id.tv_new_playlist);
                tvCreate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        final Dialog mDialog = new Dialog(getContext());
                        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        mDialog.setContentView(R.layout.popup_create_playlist);
                        Button btnSave = (Button) mDialog.findViewById(R.id.btn_save);

                        btnSave.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                EditText editText = (EditText) mDialog.findViewById(R.id.edt_album);
                                String name = editText.getText().toString().trim();
                                if (!name.isEmpty()) {
                                    DbManager db = new DbManager(MyApp.getAppContext());
                                    db.createPlaylist(name);
                                    db.close();
                                    mDialog.dismiss();
                                } else {
                                    Toast.makeText(getContext(), "Empty name !!", Toast.LENGTH_LONG).show();
                                }

                            }
                        });
                        mDialog.show();
                    }
                });
                dialog.show();
            }
        });

    }

}
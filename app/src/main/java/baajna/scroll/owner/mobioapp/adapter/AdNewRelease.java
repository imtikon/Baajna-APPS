package baajna.scroll.owner.mobioapp.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoPlayList;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableAlbumNew;
import baajna.scroll.owner.mobioapp.fragment.FragNewRelease;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.utils.Utils;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

/**
 * Created by Jewel on 1/4/2016.
 * updated by Sajal
 */
public class AdNewRelease extends RecyclerView.Adapter<AdNewRelease.MyViewHolder> {

    private ArrayList<MoAlbum> albumList;
    private ArrayList<MoAlbum> albumSearchList;
    private LayoutInflater inflater;
    private Context context;
    private View view = null;
    public static FragNewRelease fragNewRelease;
    private MusicService musicService;
    private String language;
    public AdNewRelease(FragNewRelease fragNewRelease, Context context, ArrayList<MoAlbum> albumList) {
        this.fragNewRelease = fragNewRelease;
        this.context = context;
        inflater = LayoutInflater.from(context);
        this.albumList = albumList;
        this.albumSearchList = new ArrayList<>(albumList);
        language=new LanguageStatusCheck().checkLanguage(context);
    }

    public void setData(ArrayList<MoAlbum> albumList) {
        this.albumList = albumList;
        notifyItemRangeChanged(0, albumList.size());
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        view = inflater.inflate(R.layout.row_new_releases, parent, false);
        MyViewHolder viewHolder = new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        MoAlbum album = new MoAlbum();
        album = albumList.get(position);

        String language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {
            holder.tvTitle.setText(album.getTitle_Bangla());
        }
        else
        {
            holder.tvTitle.setText(album.getTitle());
        }




        holder.tvArtist.setText(album.getArtistName());
        String imgUrl = album.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_ALBUM + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_ALBUM + album.getImgUrl();

        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.sync_icon)
                .into(holder.imgCover);

    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }

    /*public void setFilter(ArrayList<MoAlbum> albums) {
        albumList = new ArrayList<>();
        albumList.addAll(albums);
        notifyDataSetChanged();
    }*/

    class MyViewHolder extends RecyclerView.ViewHolder {

        public LinearLayout layoutOption;
        public ImageView imgCover, imgOption;
        public TextView tvTitle, tvArtist;

        public MyViewHolder(View itemView) {
            super(itemView);
            layoutOption = (LinearLayout) itemView.findViewById(R.id.lay_new_release_options);
            imgCover = (ImageView) itemView.findViewById(R.id.img_new_albums);
            imgOption = (ImageView) itemView.findViewById(R.id.img_new_release_options);

            tvTitle = (TextView) itemView.findViewById(R.id.tv_new_release_title);
            tvArtist = (TextView) itemView.findViewById(R.id.tv_new_release_artist);


            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            int width = (display.getWidth()) / 2 - 30;


            ViewGroup.LayoutParams params = imgCover.getLayoutParams();
            params.width = width;
            params.height = width;

            layoutOption.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPopup(v, getAdapterPosition());
                    Log.e("Adapter : " + getAdapterPosition(), "onClick: " + albumList.size());
                    Log.e("Adapter Frag : " + getAdapterPosition(), "onClick: " + fragNewRelease.albums.size());
                }
            });

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MoAlbum album = albumList.get(getAdapterPosition());

                    //for google analytics
                    Utils.setEventList(album.getTitle()+"-"+ Globals.ALBUM);

                    if(language.equals("BN")) {
                        ((MainActivity) context).replaceFrag(FragExpandableAlbumNew.getInstance(album.getId(), 1), album.getTitle_Bangla());
                        //context.startActivity(new Intent(context, ExpandableActivity.class).putExtra("album_id", album.getId()));
                    }
                    else
                    {
                        ((MainActivity) context).replaceFrag(FragExpandableAlbumNew.getInstance(album.getId(), 1), album.getTitle());
                    }
                }
            });

        }
    }


    public void filter(String str) {
        albumList.clear();
        if (str.trim().length() == 0) {
            albumList.addAll(albumSearchList);
        } else {
            for (MoAlbum info : albumSearchList) {
                if (info.getTitle().toLowerCase().contains(str.trim().toLowerCase())) {
                    albumList.add(info);
                }
            }
        }

        notifyDataSetChanged();
    }


    public void showPopup(View anchorView, final int position) {

        final int viewPos = position;
        Log.e("SajalPosition", ":" + viewPos);
        View popupView = LayoutInflater.from(context).inflate(R.layout.popup_layout, null);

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
                try {
                    musicService = ((MainActivity) context).musicService;
                    int albumId = albumList.get(viewPos).getId();
                    Log.e("Album_id_SKD " + albumList.size(), ":" + albumId);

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

                        try {
                            if (songs.get(0).getId() == MusicService.songs.get(i).getId()) {
                                //Log.d("SajalSong", ": " + songs.get(0).getId());
                                //Log.d("SajalSong",": "+songs.get(i).getId());
                                MusicService.songPosn = i;
                                break;
                            }
                        } catch (Exception e) {
                            Log.e("Exception_New", ":" + e);
                        }

                    }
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
                    popupWindow.dismiss();
                } catch (Exception e) {
                    Log.e("Exception", "New release:" +e);
                }

            }

        });
        tvAddQueue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                int albumId = albumList.get(viewPos).getId();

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
                db.close();
                Context context = MyApp.getAppContext();
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                View customToastroot = inflater.inflate(R.layout.custom_toast_album, null);

                Toast customtoast = new Toast(context);

                customtoast.setView(customToastroot);
                customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
                customtoast.setDuration(Toast.LENGTH_LONG);
                customtoast.show();
                //Toast.makeText(MyApp.getAppContext(), "Added player queue", Toast.LENGTH_LONG).show();
                popupWindow.dismiss();

            }
        });

        tvPlayList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.popup_playlist);
                dialog.setTitle(R.string.add_to_playlist);

                DbManager db = new DbManager(context);
                final ArrayList<MoPlayList> playList1 = db.getPlayListName();
                db.close();


                RecyclerView listView = (RecyclerView) dialog.findViewById(R.id.recycler_view);
                listView.setLayoutManager(new LinearLayoutManager(context));
                AdPopupList adapter = new AdPopupList(context) {
                    @Override
                    public void onAfterClick(int position) {
                        int playlistId = playList1.get(position).getId();
                        int albumId = albumList.get(viewPos).getId();
                        DbManager db = new DbManager(context);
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
                        Context context = MyApp.getAppContext();
                        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                        View customToastroot = inflater.inflate(R.layout.custom_toast_album_playlist, null);

                        Toast customtoast = new Toast(context);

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
                        final Dialog mDialog = new Dialog(context);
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
                                    Toast.makeText(context, "Empty name !!", Toast.LENGTH_LONG).show();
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
    //public abstract void onAfterClick(View view,int position);
}

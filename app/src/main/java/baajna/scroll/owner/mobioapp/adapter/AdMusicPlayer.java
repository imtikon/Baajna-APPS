package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.fragment.FragMusicPlayer;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.services.MusicService;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Jewel on 2/2/2016.
 */
public abstract class AdMusicPlayer extends RecyclerView.Adapter<AdMusicPlayer.MyViewHolder> {
    public static ArrayList<MoSong> songs;
    private LayoutInflater inflater;
    private Context context;
    private View view;
    private boolean isEditable = true;
    private int currSongID=0;
    private String lastId,lastSongPos;
    private MoSong runningSong;

    public AdMusicPlayer(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
        songs = new ArrayList<>();
    }

    public void setSongs(ArrayList<MoSong> songs, boolean isEditable) {

        if (songs != null) {
            this.songs = songs;
        }
        this.isEditable = isEditable;
        notifyDataSetChanged();
    }

    public void isEditable(boolean isEditable) {
        this.isEditable = isEditable;
        notifyDataSetChanged();
    }


    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        view = inflater.inflate(R.layout.row_song_list_music_player, parent, false);
        MyViewHolder viewHolder = new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, final int position) {

        getDBData();

        Log.e("MusicService Position", MusicService.songPosn + "");
        Log.e("___________", "__________________________________________-");
        MoSong currSong = songs.get(position);

        String language = new LanguageStatusCheck().checkLanguage(context);
        if (language.equals("BN")) {
            holder.tvTitle.setText(currSong.getTitle_bangla());
            holder.tvAlbum.setText(currSong.getArtist_name_Bangla());
        } else {
            holder.tvTitle.setText(currSong.getTitle());
            holder.tvAlbum.setText(currSong.getArtist_name());
        }


        // String imgUrl="";
        //holder.imgDownload.setImageResource(currSong.getIsDownloaded()==1);?:;
        holder.imgDownload.setVisibility(currSong.getIsDownloaded() == 1 ? View.INVISIBLE : View.VISIBLE);
        //String imgUrl = TextUtils.isEmpty(currSong.getImgUrl()) ? Urls.BASE_URL + Urls.IMG_SONG_THUMB + "6e83e5d5fee89ad93c147322a1314076.jpg" :Urls.BASE_URL + Urls.IMG_SONG_THUMB +currSong.getImgUrl();
        //Log.e("PIC2", imgUrl);
       /* Log.e("STAG currSongID ff", "__________" + currSongID + "");
        Log.e("STAG curr .getID() ff", "_______" +currSong.getId());
        //Log.e("STAG runningSong.get", "_______" +runningSong.getId());
        Log.e("_________________", "__________________________________________-");
*/

        if (currSong != null && currSongID != currSong.getId() && runningSong!=null) {

            Log.e("Music Player","_________- if");
            currSongID = currSong.getId();

            String imgUrl = currSong.getImgUrl();
            if (!TextUtils.isEmpty(imgUrl) && imgUrl.contains("/")) {
                //url = Urls.BASE_URL + Urls.IMG_SONG;
            } else {
                imgUrl = Urls.BASE_URL + Urls.IMG_SONG + imgUrl;
            }
            Log.e("PIC_MusicPlayer", imgUrl);


            if (MusicService.songPosn == position)
                holder.img.setImageResource(R.drawable.playing_icon);

           /* Log.e("monir curr","__________"+ currSong);
            Log.e("monir runn","__________"+ runningSong);
            Log.e("currSong.getId() inner", "__________======== " + currSong.getId());
            Log.e("runningSong.getId() inr", "__________====== " + runningSong.getId());

            Log.e("_____________", "__________________________________________-");*/
            if (runningSong.getId() == currSong.getId()) {
                holder.img.setImageResource(R.drawable.playing_icon);

            } else
                Picasso.with(context)
                        .load(imgUrl)
                        .placeholder(R.drawable.sync_icon)
                        .into(holder.img);

        }
        else if(currSong != null && currSongID == currSong.getId())
        {
            Log.e("Music Player","_________- else if");
           String  imgUrl = currSong.getImgUrl();
            if (!TextUtils.isEmpty(imgUrl) && imgUrl.contains("/")) {
                //url = Urls.BASE_URL + Urls.IMG_SONG;
            } else {
                imgUrl = Urls.BASE_URL + Urls.IMG_SONG + imgUrl;
            }

            if (runningSong.getId() == currSong.getId()) {
                holder.img.setImageResource(R.drawable.playing_icon);

            }
            else
                Picasso.with(context)
                        .load(imgUrl)
                        .placeholder(R.drawable.sync_icon)
                        .into(holder.img);

        }
        else
        {
            Log.e("Music Player","_________- else");
            String  imgUrl = currSong.getImgUrl();
            if (!TextUtils.isEmpty(imgUrl) && imgUrl.contains("/")) {
                //url = Urls.BASE_URL + Urls.IMG_SONG;
            } else {
                imgUrl = Urls.BASE_URL + Urls.IMG_SONG + imgUrl;
            }


            Picasso.with(context)
                    .load(imgUrl)
                    .placeholder(R.drawable.sync_icon)
                    .into(holder.img);
        }
        holder.lay_Song_Details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (isEditable) {
                        Log.e("Jewel", " s: " + songs.size());
                        int songId = songs.get(position).getId();
                        Log.e("SERVICE_running", ":" + songId);
                        if (songId != MusicService.runningSong.getId()) {
                            songs.remove(position);
                            notifyDataSetChanged();
                            Globals.deletedSongIds.add(songId);
                        }
                            /*else if(songId==MusicService.runningSong.getId() && !MusicService.player.isPlaying()){
                                songs.remove(getAdapterPosition());
                                notifyDataSetChanged();
                                Globals.deletedSongIds.add(songId);
                            }*/
                        else {
                            FragMusicPlayer.instance.customToast(context.getString(R.string.play_current));
                        }


                    } else {
                        MoSong song = songs.get(position);
                        context.startActivity(new Intent(context, SingleSongActivity.class).putExtra("song_id", song.getId()));
                        ((MainActivity) context).mLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
                        Utils.setEventList(Globals.SINGLE_SONG_ACTIVITY);

                    }

                } catch (Exception e) {

                    FragMusicPlayer.instance.customToast(context.getString(R.string.play_first));
                }


            }
        });

    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    public abstract void onClickItem(View view, int position);



    class MyViewHolder extends RecyclerView.ViewHolder {
        public LinearLayout lay_Song_Details, lay_Song_Delete;
        public ImageView img, imgDownload, imgDetails, imgDelete;

        public TextView tvTitle, tvAlbum;

        public MyViewHolder(View itemView) {
            super(itemView);
            lay_Song_Details = (LinearLayout) itemView.findViewById(R.id.lay_song_details_option);
            //lay_Song_Delete= (LinearLayout) itemView.findViewById(R.id.lay_song_delete);
            img = (ImageView) itemView.findViewById(R.id.img_song_album_cover);
            imgDetails = (ImageView) itemView.findViewById(R.id.img_song_detail_view_icon);
            //imgDelete = (ImageView) itemView.findViewById(R.id.img_song_delete);
            imgDownload = (ImageView) itemView.findViewById(R.id.img_song_download_icon);
            tvTitle = (TextView) itemView.findViewById(R.id.tv_song_title);
            tvAlbum = (TextView) itemView.findViewById(R.id.tv_song_album);


            imgDownload.setVisibility(isEditable ? View.GONE : View.VISIBLE);


            imgDetails.setImageResource(isEditable ? R.drawable.ico_delete : R.drawable.next_512);
            Log.e("MusicPlayerExpanded ", "________________" + isEditable);


            //imgDetails.setImageResource(isEditable ? R.drawable.next_512 : R.drawable.ico_delete);


            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    onClickItem(v, getAdapterPosition());

                }
            });
        }
    }


    private void getDBData() {
        lastId = CommonFunc.getPref(context, "lastId");
        DbManager db = new DbManager(context);
        if (!lastId.equals("na"))
            runningSong = db.getSong(Integer.valueOf(lastId));
        db.close();

        lastSongPos = CommonFunc.getPref(context, "lastPos");
        //  Log.e("MA", lastSongPos);
        if (!lastSongPos.equals("na"))
            MusicService.songPosn = Integer.valueOf(lastSongPos);

    }
}

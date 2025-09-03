package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Jewel on 1/18/2016.
 */
public abstract class AdDownload extends RecyclerView.Adapter<AdDownload.MyViewHolder> {

    private ArrayList<MoSong> songs;
    private LayoutInflater inflater;
    private Context context;
    private boolean isEditable;
    private String language;

    public AdDownload(Context context) {
        songs = new ArrayList<>();
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setData(ArrayList<MoSong> albumList, boolean isEditable) {
        Log.e("AD",""+isEditable);
        this.songs = albumList;
        this.isEditable = isEditable;
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.row_song_list_download, parent, false);
        MyViewHolder viewHolder = new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position)
    {
        MoSong song = new MoSong();
        song = songs.get(position);

        language=new LanguageStatusCheck().checkLanguage(context);

        if(language.equals("BN"))
        {
            holder.tvTitle.setText(song.getTitle_bangla());
        }
        else
        {
            holder.tvTitle.setText(song.getTitle());
        }


        String imgUrl = song.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_SONG + song.getImgUrl();

        Log.d("Sajal", "foundUrl" + imgUrl);
        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.sync_icon)
                .into(holder.imgAlbum);

    }

    @Override
    public int getItemCount() {
        return songs.size();
    }


    class MyViewHolder extends RecyclerView.ViewHolder {

        public LinearLayout laySongDetails;
        public ImageView imgAlbum, imgSongDetails;
        public TextView tvTitle;

        public MyViewHolder(View itemView) {
            super(itemView);
            imgAlbum = (ImageView) itemView.findViewById(R.id.img_song_album_cover);
            tvTitle = (TextView) itemView.findViewById(R.id.tv_song_title);
            imgSongDetails = (ImageView) itemView.findViewById(R.id.img_song_detail_view_icon);
            laySongDetails= (LinearLayout) itemView.findViewById(R.id.lay_song_detail_view_icon);

            itemView.findViewById(R.id.img_song_download_icon).setVisibility(View.GONE);


            imgSongDetails.setImageResource(isEditable?R.drawable.ico_delete:R.drawable.more_icon);


            laySongDetails.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(isEditable) {

                        //for google analytics
                        MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, songs.get(getAdapterPosition()).getTitle() ,Globals.DELETE);

                        int songId = songs.get(getAdapterPosition()).getId();
                        if (Globals.deletedSongIds != null)
                            Globals.deletedSongIds = new ArrayList<Integer>();
                        Globals.deletedSongIds.add(songId);
                        songs.remove(getAdapterPosition());
                        notifyDataSetChanged();


                    }else {
                        MoSong song = songs.get(getAdapterPosition());
                        context.startActivity(new Intent(context, SingleSongActivity.class).putExtra("song_id", song.getId()));
                        // for google analytics
                        Utils.setEventList(Globals.SINGLE_SONG_ACTIVITY);
                    }
                }
            });
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onClickItem(v,getAdapterPosition());



                }
            });




        }
    }
    public abstract void onClickItem(View view,int position);
}

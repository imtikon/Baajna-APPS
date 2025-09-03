package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.ExpandableActivity;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.fragment.FragExpandable;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableAlbum;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Jewel on 1/4/2016.
 */
public abstract class AdAlbumArtists extends RecyclerView.Adapter<AdAlbumArtists.MyViewHolder> {

    private ArrayList<MoAlbum> albumList;
    private LayoutInflater inflater;
    private Context context;
    private  View view=null;
    private String language;

    public AdAlbumArtists(Context context){
        albumList=new ArrayList<>();
        this.context=context;
        inflater=LayoutInflater.from(context);
    }

    public void setData(ArrayList<MoAlbum> albumList){
        this.albumList=albumList;
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        view=inflater.inflate(R.layout.row_albums,parent,false);
        MyViewHolder viewHolder=new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        MoAlbum album= new MoAlbum();
        album=albumList.get(position);

       language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {

            holder.tvTitle.setText(album.getTitle_Bangla());
            holder.tvArtist.setText(album.getArtistName());
        }
        else
        {
            holder.tvTitle.setText(album.getTitle());
            holder.tvArtist.setText(album.getArtistName());
        }

        String imgUrl= album.getImgUrl().isEmpty()? Urls.BASE_URL+Urls.IMG_ALBUM +"6e83e5d5fee89ad93c147322a1314076.jpg":Urls.BASE_URL+Urls.IMG_ALBUM +album.getImgUrl();

        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.sync_icon)
                .into(holder.imgCover);

    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    public void setFilter(ArrayList<MoAlbum> albums) {
        albumList = new ArrayList<>();
        albumList.addAll(albums);
        notifyDataSetChanged();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{

        public LinearLayout layoutOption;
        public ImageView imgCover,imgOption;
        public TextView tvTitle,tvArtist;

        public MyViewHolder(View itemView) {
            super(itemView);
            //layoutOption= (LinearLayout) itemView.findViewById(R.id.lay_new_release_options);
            imgCover=(ImageView)itemView.findViewById(R.id.img_new_albums);
            imgOption=(ImageView)itemView.findViewById(R.id.img_new_release_options);

            tvTitle=(TextView)itemView.findViewById(R.id.tv_new_release_title);
            tvArtist=(TextView)itemView.findViewById(R.id.tv_new_release_artist);

            itemView.findViewById(R.id.img_new_release_options).setVisibility(View.GONE);

            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            int width=(display.getWidth())/2-20;


            ViewGroup.LayoutParams params=imgCover.getLayoutParams();
            params.width= width;
            params.height=width;

            /*layoutOption.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //new Utils().showPopup(v,context);
                    onAfterClick(v,getAdapterPosition());
                }
            });*/

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MoAlbum album=albumList.get(getAdapterPosition());

                    //for google analytics
                    Utils.setEventList(album.getTitle());

                    if(language.equals("BN")) {
                        ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(album.getId(), 1), album.getTitle_Bangla());
                        //context.startActivity(new Intent(context, ExpandableActivity.class).putExtra("album_id", album.getId()));
                    }
                    else
                    {
                        ((MainActivity) context).replaceFrag(FragExpandableAlbum.getInstance(album.getId(), 1), album.getTitle());
                    }

                }
            });

        }
    }
    public abstract void onAfterClick(View view,int position);
}

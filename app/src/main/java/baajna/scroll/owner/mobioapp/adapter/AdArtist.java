package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.fragment.FragArtistSingleView;
import baajna.scroll.owner.mobioapp.utils.AnimationUtils;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

/**
 * Created by Jewel on 1/4/2016.
 */
public class AdArtist extends RecyclerView.Adapter<AdArtist.MyViewHolder> {

    private ArrayList<MoArtist> albumList;
    private LayoutInflater inflater;
    private Context context;

    private String language;

    public AdArtist(Context context){
        albumList=new ArrayList<>();
        this.context=context;
        inflater=LayoutInflater.from(context);
        Log.e("Size","_____________________"+albumList.size());
    }

    public AdArtist(Context context,ArrayList<MoArtist> albumList){
        this.albumList=albumList;
        this.context=context;
        inflater=LayoutInflater.from(context);
        Log.e("Size","_____________________"+albumList.size());
    }



    public void setData(ArrayList<MoArtist> albumList){
        this.albumList=albumList;
         notifyDataSetChanged();
        //notifyItemRangeChanged(albumSize,albumSize+10);
    }
    public void setData(ArrayList<MoArtist> albumList,int offset){
        this.albumList=albumList;
       // notifyDataSetChanged();
        //notifyItemRangeChanged(offset,albumList.size());
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view=inflater.inflate(R.layout.row_artist_view,parent,false);
        MyViewHolder viewHolder=new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        MoArtist artist=new MoArtist();
        artist=albumList.get(position);

       language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {
            holder.tvTitle.setText(artist.getArtistName_Bangla());
        }
        else
        {
            holder.tvTitle.setText(artist.getName());
        }



        //holder.tvAlbum.setText(artist.getName());
        String imgUrl= artist.getImge().isEmpty()? Urls.BASE_URL+Urls.IMG_ARTIST_CUSTOM +"6e83e5d5fee89ad93c147322a1314076.jpg":Urls.BASE_URL+Urls.IMG_ARTIST_CUSTOM +artist.getImge();
        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.sync_icon)
                .into(holder.imgCover);

        AnimationUtils.gridAnimate(holder);

    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    public void setFilter(ArrayList<MoArtist> artists) {
        albumList = new ArrayList<>();
        albumList.addAll(artists);
        notifyDataSetChanged();
    }


    class MyViewHolder extends RecyclerView.ViewHolder{

        public ImageView imgCover,imgOption;
        public TextView tvTitle,tvArtist;
        public MyViewHolder(View itemView) {
            super(itemView);
            imgCover=(ImageView)itemView.findViewById(R.id.img_new_albums);
            imgOption=(ImageView)itemView.findViewById(R.id.img_new_release_options);

            tvTitle=(TextView)itemView.findViewById(R.id.tv_new_release_title);
            tvArtist=(TextView)itemView.findViewById(R.id.tv_new_release_artist);


            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            int width=(display.getWidth())/2-10;


            ViewGroup.LayoutParams params=imgCover.getLayoutParams();
            params.width= width;
            params.height=width;


            language=new LanguageStatusCheck().checkLanguage(context);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MoArtist artist=albumList.get(getAdapterPosition());

                    //for google analytics
                    Utils.setEventList(Globals.ARTIST+" - "+artist.getName());

                    if(language.equals("BN"))
                    {
                        ((MainActivity)context).replaceFrag(FragArtistSingleView.getInstance(artist.getId(), 1),((artist.getArtistName_Bangla())));
                    }
                    else
                    {
                        ((MainActivity)context).replaceFrag(FragArtistSingleView.getInstance(artist.getId(), 1),((artist.getName())));
                    }
                    
                }
            });

        }
    }
}

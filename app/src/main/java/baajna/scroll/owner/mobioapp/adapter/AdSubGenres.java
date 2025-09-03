package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mobioapp.baajna.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoSubGenre;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableAlbum;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableSubGenre;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;

/**
 * Created by Jewel on 1/4/2016.
 */
public abstract class AdSubGenres extends RecyclerView.Adapter<AdSubGenres.MyViewHolder> {

    private ArrayList<MoSubGenre> subGenreList;
    private LayoutInflater inflater;
    private Context context;
    private  View view=null;
    private String language;

    public AdSubGenres(Context context){
        subGenreList=new ArrayList<>();
        this.context=context;
        inflater=LayoutInflater.from(context);
        language=new LanguageStatusCheck().checkLanguage(this.context);
    }

    public void setData(ArrayList<MoSubGenre> subGenreList){
        this.subGenreList=subGenreList;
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
        MoSubGenre album= new MoSubGenre();
        album=subGenreList.get(position);


        if(language.equals("BN")){
            holder.tvTitle.setText(album.getName_bn());
        }
        else
        {
            holder.tvTitle.setText(album.getName());
        }

        holder.tvArtist.setText("");

        String imgUrl= album.getImage().isEmpty()? Urls.BASE_URL+Urls.IMG_GENRE_CUSTOM +"6e83e5d5fee89ad93c147322a1314076.jpg":Urls.BASE_URL+Urls.IMG_GENRE +album.getImage();

        Picasso.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.sync_icon)
                .into(holder.imgCover);

    }

    @Override
    public int getItemCount() {
        return subGenreList.size();
    }

    public void setFilter(ArrayList<MoSubGenre> subGenres) {
        subGenreList = new ArrayList<>();
        subGenreList.addAll(subGenres);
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
                    MoSubGenre subGenre = subGenreList.get(getAdapterPosition());

                    //for google analytics
                    Utils.setEventList(subGenre.getName());

                    if(language.equals("BN")) {
                        ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(subGenre.getId(), 1), subGenre.getName_bn());
                        //context.startActivity(new Intent(context, ExpandableActivity.class).putExtra("album_id", album.getId()));
                    }
                    else
                    {
                        ((MainActivity) context).replaceFrag(FragExpandableSubGenre.getInstance(subGenre.getId(), 1), subGenre.getName());
                    }

                }
            });

        }
    }
    public abstract void onAfterClick(View view,int position);
}

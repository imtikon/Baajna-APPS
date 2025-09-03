package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.LanguageStatusCheck;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;


import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.EmptyStackException;

import static android.R.attr.negativeButtonText;
import static android.R.attr.width;

/**
 * Created by Sajal on 1/26/2016.
 */
public class HAdSongs extends ArrayAdapter<MoSong> {
    int resource;
    private Context context;
    private LayoutInflater inflater = null;
    private ArrayList<MoSong> songs;
    //private MoSong song;
    //private MoAlbum albums;


    public HAdSongs(Context context, int resource, ArrayList<MoSong> songs) {

        super(context, resource, songs);
        this.context = context;
        this.songs = songs;
        inflater = LayoutInflater.from(this.context);

    }

    public void setData(ArrayList<MoSong> songList) {
        this.songs = songList;
        notifyDataSetChanged();
    }

    public void setFilter(ArrayList<MoSong> songList) {
        songs = new ArrayList<>();
        songs.addAll(songList);
        notifyDataSetChanged();
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        View view = convertView;
        final ViewHolder holder;

        if (view == null) {

            inflater = (LayoutInflater) context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            view = inflater.inflate(R.layout.row_artist_top, null);
            holder = new ViewHolder();
            holder.tv_album_title = (TextView) view.findViewById(R.id.tv_new_release_title);
            holder.tv_album_artist = (TextView) view.findViewById(R.id.tv_new_release_artist);

            holder.img_album_cover = (ImageView) view.findViewById(R.id.img_new_albums);
            holder.lay_artists = (LinearLayout) view.findViewById(R.id.lay_artist_home);
            //convertView=inflater.inflate(R.layout.row_home,parent,false);

            view.setTag(holder);
        } else
            holder = (ViewHolder) view.getTag();

        /*WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width = display.getWidth() * songs.size();

        ViewGroup.LayoutParams params = holder.img_album_cover.getLayoutParams();
        params.width = width;
        params.height = width;*/

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //for google analytics
                Utils.setEventList(Globals.SINGLE_SONG_ACTIVITY);

                MoSong song = songs.get(position);
                Log.e("SONG____", "position" + song.getId());
                Log.e("SONG____", "position" + song.getTitle() + ":" + context);
                context.startActivity(new Intent(context, SingleSongActivity.class).putExtra("song_id", song.getId()));
                //((MainActivity) getContext()).replaceFrag(FragArtistSingleView.getInstance(song.getId(), 1), ((song.getTitle())));

            }
        });


        String language=new LanguageStatusCheck().checkLanguage(context);

        Log.e("LANGUAGE","_____________________________"+language);

        if(language.equals("BN"))
        {
            Log.e("LANGUAGE_IMG","_____________________________"+songs.get(position).getTitle_bangla());

            holder.tv_album_title.setText(songs.get(position).getTitle_bangla());
        }
        else
        {
            holder.tv_album_title.setText(songs.get(position).getTitle());
        }

        holder.tv_album_title.setSingleLine();
        MoSong song = new MoSong();
        song = songs.get(position);
        try {
            String imgUrl=Urls.IMG_COVER_SONG+song.getImgUrl();
           // String imgUrl = song.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG_CUSTOM + "6e83e5d5fee89ad93c147322a1314076.jpg" : /*Urls.BASE_URL + Urls.IMG_SONG+*/ song.getImgUrl();
            //String imgUrl = song.getImgUrl().isEmpty() ? Urls.BASE_URL + Urls.IMG_SONG + "6e83e5d5fee89ad93c147322a1314076.jpg" : Urls.BASE_URL + Urls.IMG_SONG + song.getImgUrl();
            //Log.e("SONG_IMAGE", ":" + imgUrl);

            Picasso.with(context)
                    .load(imgUrl)
                    .placeholder(R.drawable.sync_icon)
                    .into(holder.img_album_cover);
            //}


        } catch (Exception e) {

        }
        return view;
    }


    /*********
     * Create a holder Class to contain inflated xml file elements
     *********/
    public class ViewHolder {

        public LinearLayout lay_artists;
        public TextView tv_album_title;
        public TextView tv_album_artist;
        public ImageView img_album_cover;


    }
}

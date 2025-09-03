package baajna.scroll.owner.mobioapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseExpandableListAdapter;
import android.widget.TextView;

import com.mobioapp.baajna.R;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.activity.ExpandableActivity;
import baajna.scroll.owner.mobioapp.activity.ExpandableActivityGenres;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivity;
import baajna.scroll.owner.mobioapp.activity.SingleSongActivityView;
import baajna.scroll.owner.mobioapp.datamodel.HeaderContent;
import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoArtist;
import baajna.scroll.owner.mobioapp.datamodel.MoGenres;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;
import baajna.scroll.owner.mobioapp.fragment.FragArtistSingleView;
import baajna.scroll.owner.mobioapp.fragment.FragExpandable;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableAlbum;
import baajna.scroll.owner.mobioapp.fragment.FragExpandableGenre;

/**
 * Created by Sajal on 7/13/2016.
 */
public class ExpandableListAdapter extends BaseExpandableListAdapter {

    private Context context;
    private ArrayList<HeaderContent> parentList;
    private ArrayList<HeaderContent> originalList;

    public ExpandableListAdapter(Context context, ArrayList<HeaderContent> parentList) {
        this.context = context;
        this.parentList = parentList;
        this.originalList = new ArrayList<>();
        this.originalList.addAll(parentList) ;
    }


    @Override
    public Object getChild(int groupPosition, int childPosition) {
        ArrayList<Object> childList = parentList.get(groupPosition).getChildList();
        return childList.get(childPosition);
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {

        if (convertView == null) {
            LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(context.LAYOUT_INFLATER_SERVICE);
            convertView = layoutInflater.inflate(R.layout.lay_child_row, null);
        }

        Animation fadeAnimation = AnimationUtils.loadAnimation(context, R.anim.slide_fade_in);
        convertView.startAnimation(fadeAnimation);

        TextView name = (TextView) convertView.findViewById(R.id.name);
        ((TextView) convertView.findViewById(R.id.serial)).setText(childPosition + 1 + "");


        if (parentList.get(groupPosition).getChildList().get(childPosition).getClass() == MoAlbum.class) {
            final MoAlbum info = (MoAlbum) parentList.get(groupPosition).getChildList().get(childPosition);
            name.setText(info.getTitle().trim());
            name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //context.startActivity(new Intent(context, ExpandableActivity.class).putExtra("album_id", info.getId()));
                    ((MainActivity)context).replaceFrag(FragExpandableAlbum.getInstance(info.getId(), 1), ((info.getTitle())));
                }
            });
            //Log.e("Album data", "" + info.getTitle());

        }
        else if (parentList.get(groupPosition).getChildList().get(childPosition).getClass() == MoArtist.class) {
            final MoArtist info = (MoArtist) parentList.get(groupPosition).getChildList().get(childPosition);
            name.setText(info.getName().trim());
            //Log.e("Artist data", "" + info.getName());
            name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ((MainActivity)context).replaceFrag(FragArtistSingleView.getInstance(info.getId(), 1), ((info.getName())));
                }
            });
        }
        else if (parentList.get(groupPosition).getChildList().get(childPosition).getClass() == MoSong.class) {
            final MoSong info = (MoSong) parentList.get(groupPosition).getChildList().get(childPosition);
            name.setText(info.getTitle());
            //Log.e("Song data", "" + info.getTitle());
            name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, SingleSongActivity.class).putExtra("song_id", info.getId()));
                }
            });
        }
        else if (parentList.get(groupPosition).getChildList().get(childPosition).getClass() == MoGenres.class) {
            final MoGenres info = (MoGenres) parentList.get(groupPosition).getChildList().get(childPosition);
            name.setText(info.getTitle().trim());
            name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //context.startActivity(new Intent(context, ExpandableActivityGenres.class).putExtra("genre_id", info.getId()));
                    ((MainActivity)context).replaceFrag(FragExpandableGenre.getInstance(info.getId(), 1), ((info.getTitle())));
                }
            });
            //Log.e("Genre data", "" + info.getTitle());
        } else {

        }
        return convertView;
    }


    @Override
    public int getChildrenCount(int groupPosition) {

        if (parentList.get(groupPosition).getChildList() != null && parentList.get(groupPosition).getChildList().size() > 0) {
            return parentList.get(groupPosition).getChildList().size();
        } else {
            return 0;
        }
    }


    @Override
    public Object getGroup(int groupPosition) {
        return parentList.get(groupPosition);
    }


    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {

        HeaderContent headerContent = (HeaderContent) getGroup(groupPosition);
        if (convertView == null) {
            LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = layoutInflater.inflate(R.layout.lay_header_row, null);
        }

        TextView heading = (TextView) convertView.findViewById(R.id.heading);
        heading.setText(headerContent.getName().trim());

        return convertView;

    }

    @Override
    public int getGroupCount() {
        return parentList.size();
    }


    @Override
    public boolean hasStableIds() {
        return true;
    }


    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    public void filterData(String query) {
        query = query.toLowerCase();
        parentList.clear();

        if (query.isEmpty()) {
            parentList.addAll(originalList);
        } else {
            for (HeaderContent headerContent : originalList) {
                ArrayList<Object> childList = headerContent.getChildList();
                ArrayList<Object> newList = new ArrayList<>();

                for (int i = 0; i < childList.size(); i++)
                {
                    if (childList.get(i).getClass() == MoAlbum.class) {
                        MoAlbum info = (MoAlbum) childList.get(i);
                        if (info.getTitle().trim().toLowerCase().contains(query.trim())) {
                            String title = info.getTitle();
                            Log.e("Album", "_________"+title);
                            newList.add(info);
                        }
                    }
                    else if (childList.get(i).getClass() == MoArtist.class) {
                        MoArtist info = (MoArtist) childList.get(i);
                        if (info.getName().trim().toLowerCase().contains(query.trim())) {
                            newList.add(info);
                            Log.e("Artist", "_________" + info.getName());
                        }
                    }
                    else if(childList.get(i).getClass()==MoSong.class){
                        MoSong info= (MoSong) childList.get(i);
                        if(info.getTitle().trim().toLowerCase().contains(query.trim())){
                            newList.add(info);
                            Log.e("Song","_________"+info.getTitle());
                        }

                    }
                    else if (childList.get(i).getClass() == MoGenres.class) {
                        MoGenres info = (MoGenres) childList.get(i);
                        if (info.getTitle().trim().toLowerCase().contains(query.trim())) {
                            newList.add(info);
                            Log.e("Genre", "_________" + info.getTitle());
                        }
                    }
                }

                Log.e("ChildList : " + query, "___________" + newList.size());
                if (newList.size() > 0) {
                    HeaderContent nHeaderContent = new HeaderContent(headerContent.getName(), newList);
                    parentList.add(nHeaderContent);
                    //ExpandableListAdapter.this.notifyDataSetChanged();
                }
            }
        }
        notifyDataSetChanged();


        Log.e("Final", "_____________________");
    }

}


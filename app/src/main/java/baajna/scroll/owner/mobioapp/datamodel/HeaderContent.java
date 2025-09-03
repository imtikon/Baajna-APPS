package baajna.scroll.owner.mobioapp.datamodel;

import java.util.ArrayList;

/**
 * Created by Sajal on 7/12/2016.
 */
public class HeaderContent {

    private String name;

    public ArrayList<Object> getChildList() {
        return childList;
    }

    public void setChildList(ArrayList<Object> childList) {
        this.childList = childList;
    }

    private ArrayList<Object> childList;


    public HeaderContent(String name, ArrayList<Object> childList) {
        super();
        this.name = name;
        this.childList = childList;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}

package baajna.scroll.owner.mobioapp.datamodel;

import java.io.Serializable;

/**
 * Created by Sajal on 7/12/2016.
 */

public class ChildContent implements Serializable {

    private String code = "";
    private String name = "";

    public ChildContent(String code, String name) {
        super();
        this.code = code;
        this.name = name;
    }

    public ChildContent() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

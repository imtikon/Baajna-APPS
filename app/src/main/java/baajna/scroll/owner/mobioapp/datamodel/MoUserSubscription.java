package baajna.scroll.owner.mobioapp.datamodel;

/**
 * Created by Sajal on 10/3/2016.
 */
public class MoUserSubscription {

    private int device_id, subscription_type;
    private String email,date;

    public MoUserSubscription() {
        this.device_id = device_id;
        this.subscription_type = subscription_type;
        this.email = email;
        this.date = date;
    }

    public int getDevice_id() {
        return device_id;
    }

    public void setDevice_id(int device_id) {
        this.device_id = device_id;
    }

    public int getSubscription_type() {
        return subscription_type;
    }

    public void setSubscription_type(int subscription_type) {
        this.subscription_type = subscription_type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}

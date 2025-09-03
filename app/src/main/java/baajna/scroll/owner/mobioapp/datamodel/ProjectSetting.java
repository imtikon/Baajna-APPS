package baajna.scroll.owner.mobioapp.datamodel;

/**
 * Created by Sajal on 7/24/2016.
 */
public class ProjectSetting {
    private int id;
    private int copyImage;
    private int notification;
    private int time_setup;
    private int alart_type;
    private int reminder=10;
    private String status;
    private int language=1;
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getCopyImage() {
        return copyImage;
    }
    public void setCopyImage(int copyImage) {
        this.copyImage = copyImage;
    }
    public int getNotification() {
        return notification;
    }
    public void setNotification(int notification) {
        this.notification = notification;
    }
    public int getTime_setup() {
        return time_setup;
    }
    public void setTime_setup(int time_setup) {
        this.time_setup = time_setup;
    }
    public int getAlart_type() {
        return alart_type;
    }
    public void setAlart_type(int alart_type) {
        this.alart_type = alart_type;
    }
    public int getReminder() {
        return reminder;
    }
    public void setReminder(int reminder) {
        this.reminder = reminder;
    }
    public int getLanguage() {
        return language;
    }
    public void setLanguage(int language) {
        this.language = language;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }







}

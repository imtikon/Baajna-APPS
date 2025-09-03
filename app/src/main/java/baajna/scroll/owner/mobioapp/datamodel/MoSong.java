package baajna.scroll.owner.mobioapp.datamodel;

/**
 * Created by anuradha on 8/11/15.
 * Updated by Jewel on 1/1/16
 */
public class MoSong {
    private int id,isDownloaded,songCount;
    private boolean isDownloadedActive=false;

    public boolean isDownloadedActive() {
        return isDownloadedActive;
    }

    public void setIsDownloadedActive(boolean isDownloadedActive) {
        this.isDownloadedActive = isDownloadedActive;
    }

    private String index="";
    private String appId="";
    private String duration="";
    private String imgUrl;
    private String genreId="";
    private String subGenreId="";
    private String albumId="";
    private String artistId="";
    private String lastModTime="";
    private String fileName="";
    private String songDetails="";

    private String songDetails_Bangla="";
    private String title="";

    private String title_bangla;
    private String album_name="";

    private String album_name_Bangla="";
    private String artist_name="";
    private String artist_name_Bangla="";

    public String getArtist_name_Bangla() {
        return artist_name_Bangla;
    }

    public void setArtist_name_Bangla(String artist_name_Bangla) {
        this.artist_name_Bangla = artist_name_Bangla;
    }

    public String getAlbum_name_Bangla() {
        return album_name_Bangla;
    }

    public void setAlbum_name_Bangla(String album_name_Bangla) {
        this.album_name_Bangla = album_name_Bangla;
    }

    public String getSongDetails_Bangla() {
        return songDetails_Bangla;
    }

    public void setSongDetails_Bangla(String songDetails_Bangla) {
        this.songDetails_Bangla = songDetails_Bangla;
    }


    public String getSubGenreId() {
        return subGenreId;
    }

    public void setSubGenreId(String subGenreId) {
        this.subGenreId = subGenreId;
    }

    public String getIndex() {
        return index;
    }

    public void setIndex(String index) {
        this.index = index;
    }

    public int getSongCount() {
        return songCount;
    }

    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAlbum_name() {
        return album_name;
    }

    public void setAlbum_name(String album_name) {
        this.album_name = album_name;
    }

    public int getIsDownloaded() {
        return isDownloaded;
    }

    public void setIsDownloaded(int isDownloaded) {
        this.isDownloaded = isDownloaded;
    }

    public String getFileName() {
        return fileName;
    }

    public String getArtist_name() {
        return artist_name;
    }

    public void setArtist_name(String artist_name) {
        this.artist_name = artist_name;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getLastModTime() {
        return lastModTime;
    }

    public void setLastModTime(String lastModTime) {
        this.lastModTime = lastModTime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle_bangla() {
        return title_bangla;
    }

    public void setTitle_bangla(String title_bangla) {
        this.title_bangla = title_bangla;
    }

    public String getSongDetails() {
        return songDetails;
    }

    public void setSongDetails(String songDetails) {
        this.songDetails = songDetails;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getAlbumId() {
        return albumId;
    }

    public void setAlbumId(String albumId) {
        this.albumId = albumId;
    }

    public String getArtistId() {
        return artistId;
    }

    public void setArtistId(String artistId) {
        this.artistId = artistId;
    }

    public String getGenreId() {
        return genreId;
    }

    public void setGenreId(String genreId) {
        this.genreId = genreId;
    }
}

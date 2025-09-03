package baajna.scroll.owner.mobioapp.utils;

import android.net.Uri;

import baajna.scroll.owner.mobioapp.datamodel.MoAlbum;
import baajna.scroll.owner.mobioapp.datamodel.MoSong;

import java.util.ArrayList;

/**
 * Created by Lee on 2015-03-08.
 */
public class Globals {
    public static ArrayList<MoSong> playlist = new ArrayList<MoSong>();
    public static ArrayList<MoSong> titlelist = new ArrayList<MoSong>();
    public static ArrayList<Album> albumlist = new ArrayList<Album>();
    public static ArrayList<Artist> artistlist = new ArrayList<Artist>();
    public static ArrayList<MoSong> playlistSong = new ArrayList<MoSong>();
    public static ArrayList<MoAlbum> albumslist=new ArrayList<MoAlbum>();
    public static ArrayList<MoAlbum> topalbumlist=new ArrayList<MoAlbum>();

    public static ArrayList<Integer>deletedSongIds=new ArrayList<>();
    //public static int songNumber;
    public static final String DOWNLOAD_FOLDER="/Baajna/";
    public static String playlistSubtitle;
    public static Uri songUri;
    public static int backToTitleFragmentDirect = 1;
    public static final String ACTION_PLAYER_PLAY = "com.example.app.ACTION_PLAYER_PLAY";
    public static final String ACTION_PLAYER_EXIT = "com.example.app.ACTION_PLAYER_EXIT";
    public static final String ACTION_PLAYER_NEXT = "com.example.app.ACTION_PLAYER_NEXT";
    public static final String ACTION_PLAYER_PREV = "com.example.app.ACTION_PLAYER_PREV";

    public static final String APP_NAME = "Baajna";
    public static final String LAST_SONG_ID="last_song_id";
    public static final String USER_LOGIN="user_login";
    public static final String GET_START="get_start";
    public static final String USER_ID="user_id";



    public static final int VIEW_ID_ARTST = 1;
    public static final int VIEW_ID_ALBUM = 2;
    public static final int VIEW_ID_NEWRELEASE = 3;

    public static final int TYPE_EXP_ALBUM=1;
    public static final int TYPE_EXP_PLAYLIST=2;



    public static int releaseDateLimit = 7*365;

    public static boolean isStoragePerGranted;
    public static boolean isUpdateMandatory = false;
    public static boolean isDownloaded;


    public static boolean isLogged;

    // for google analytics
    public static final String HOME_PAGE = "Home Page";
    public static final String HOME = "Home";
    public static final String SINGLE_SONG_ACTIVITY = "Single Song Activity";
    public static final String SINGLE_ARTIST_PAGE = "Single Artist Page";
    public static final String EXPANDABLE_ALBUM_SONGS = "Expan";
    public static boolean isBackPress=false;
    public static String PLAY="Play";
    public static String PLAY_ALL="Play All";
    public static String ADD_TO_QUEUE="Add to Queue";
    public static String ADD_TO_PLAYLIST="Add to Playlist";
    public static String DOWNLOAD="Download";
    public static String TOP_ARTIST="Top Artist";
    public static String ARTIST="Artist";
    public static String ALL_ARTIST="All Artist";
    public static String SEE_ALL_ARTIST="See All Artist";
    public static String SEE_ALL_NEW_RELEASE="See All New Release";
    public static String NEW_RELEASE="New Release";
    public static String GENRE="Genre";
    public static String SUB_GENRE="Sub Genre";
    public static String ALL_SUB_GENRES="All Sub Genres";
    public static String SUB_GENRES_WITH_SONGS="All Sub Genres";
    public static String SUB_GENRE_ALBUM="Sub Genre Album";

    public static String TOP_ALBUM_WITH_SONGS="Top Album with Songs";
    public static String ALL_ALBUM="All Album";
    public static String ALBUM="Album";
    public static String ALBUM_WITH_SONGS="Album with Songs";
    public static String ALL_SONGS="All Songs";
    public static String SONGS="Songs";
    public static String MENU="Menu";
    public static String MENU_MY_PLAYLIST="Menu My Playlist";
    public static String MENU_ARTISTS="Menu Artists";
    public static String MENU_ALBUMS="Menu Albums";
    public static String MENU_NEW_RELEASE="Menu New Release";
    public static String MENU_MY_DOWNLOADS="Menu Downloads";
    public static String MENU_SEARCH="Menu Search";
    public static String MENU_SETTINNGS="Menu Settings";
    public static String MENU_LOGIN="Menu Login";
    public static String MENU_LOGOUT="Menu Logout";
    public static String DELETE="Delete";
    public static String LANGUAGE="Language";
    public static String BANGLA="Bangla";
    public static String ENGLISH="English";
    public static String ACTION="Action";
    public static String CREDITS="Credits";
    public static String CONTACT_US="Contact Us";
    public static String RATE_ON_GOOGLE="Rate on Google";
    public static String MUSIC_PLAYER="Music Player";
    public static String SIGNIN_ACTIVITY="SignIn Activity";
    public static String SIGNUP_ACTIVITY="SignUp Activity";
    public static String SIGNUP_BUTTON="SignUp Button";
    public static String SIGNIN_BUTTON="SignIn Button";
    public static String SKIP_BUTTON="Skip Button";
    public static String EXIT_BUTTON="Skip Button";



}

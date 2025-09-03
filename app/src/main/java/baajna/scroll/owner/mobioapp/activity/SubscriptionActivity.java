package baajna.scroll.owner.mobioapp.activity;

import android.content.Context;
import android.content.Intent;

import android.os.Bundle;

import android.support.v7.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;


import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.datamodel.MoUserSubscription;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.parser.CommunicationLayer;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.Urls;
import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

/**
 * Created by Sajal on 10/3/2016.
 */
public class SubscriptionActivity extends AppCompatActivity {
    public static int device_id;
    public static int subscription_type;
    public static String email;
    public static String date;
    Context context;
    public static Button btnSubscribe;
    public static Button btnTrial;
    private ArrayList<MoUserSubscription> subscribedData;
    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    private final long ONE_DAY = 24 * 60 * 60 * 1000;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lay_subscription);
        init();
        //getDataOnline();


    }


    private void init() {
        context = this;
        Bundle bundle = getIntent().getExtras();
        if (bundle != null && bundle.containsKey("device_id") && bundle.containsKey("app_user_id")) {
            device_id = bundle.getInt("device_id");

            email = bundle.getString("app_user_id");

        }
        //btnSubscribe = (Button) findViewById(R.id.btn_subscribe);
        btnTrial = (Button) findViewById(R.id.btn_trialBtn);


    }

    public void trialButton(View btnTrial) {
        //getDataOnline();

        // added new code
        getDatafromOnlineNew();
        Toast.makeText(getApplicationContext(), "You are getting trial for 30 days", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(this, SplashActivity.class);
        startActivity(i);
    }

    private void getDBData() {
        DbManager db = new DbManager(context);
        subscribedData= db.getSubscription();
        db.close();
    }


    public void getDataOnline() {
        if (InternetConnectivity.isConnectedToInternet(context)) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("app_user_id", Utils.getPhoneGmailAcc());
            params.put("device_id", Utils.getDeviceId(context));

            client.post(Urls.BASE_URL + "index.php/api/top_artist_new", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    /*if (progressbar.getVisibility() == View.VISIBLE)
                        progressbar.setVisibility(View.GONE);*/
                    if (CommunicationLayer.parseSubscriptionData(response) == 1) {
                        getDBData();
                    }
                }


            });

        }

    }

    private void getDatafromOnlineNew()
    {
        String userID= new Utils().getSharedPref(Globals.USER_ID);

        if (InternetConnectivity.isConnectedToInternet(context)) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("user_id", Integer.parseInt(userID));
            params.put("amount", 0);
            params.put("subscription_plan", 1);

            client.post("http://54.218.116.9/index.php/api/subscription", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try {
                        int status = response.getInt("status");
                        if(status==1)
                        {
                            Toast.makeText(SubscriptionActivity.this, "Successfully Subscribed", Toast.LENGTH_SHORT).show();
                        }
                        else
                        {
                            Toast.makeText(SubscriptionActivity.this, "Error,Please try again", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }


            });

        }
    }


}


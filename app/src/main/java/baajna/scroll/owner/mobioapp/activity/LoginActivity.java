package baajna.scroll.owner.mobioapp.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.SparkleApp;
import baajna.scroll.owner.mobioapp.utils.Urls;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import baajna.scroll.owner.mobioapp.utils.Utils;
import cz.msebera.android.httpclient.Header;

public class LoginActivity extends Activity implements View.OnClickListener {

    public static Button btnLogin;
    public static Button btnSignUp;
    private EditText editText_password;
    private EditText editText_email;
    private boolean isMenu = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.lay_account_login);

        if (getIntent().getExtras() != null) {
            isMenu = getIntent().getExtras().getBoolean("isMenu");
        }

        //for google analytics
        Utils.addScreenViewOnGoogleAnalytics(Globals.SIGNIN_ACTIVITY);

        initViews();
        setListener();
        loadData();
    }

    private void initViews() {

        editText_email = (EditText) findViewById(R.id.edittext_loginEmail);
        editText_password = (EditText) findViewById(R.id.edittext_loginPassword);

        btnLogin = (Button) findViewById(R.id.btn_loginBtn);
        btnSignUp = (Button) findViewById(R.id.btn_signupRequest);
    }

    private void setListener() {
        btnLogin.setOnClickListener(this);
        btnSignUp.setOnClickListener(this);
    }

    private void loadData() {

    }

    public void btnSkip(View view) {
        Intent intent = new Intent(LoginActivity.this, SplashActivity.class);
        startActivity(intent);
        setResult(AccountActivity.EXIT);
        finish();

       /* //for google analytics
        MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList,Globals.SKIP_BUTTON , Globals.ACTION);*/
    }

    public void loginAccount(View view) {
        Intent intent = new Intent(LoginActivity.this, LoginActivity.class);
        startActivity(intent);
        setResult(AccountActivity.STAY);
        finish();
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        /*if(Utils.screenNameList.size()>0) {
            Utils.screenNameList.remove(Utils.screenNameList.size() - 1);
        }
        if(Utils.eventList.size()>0) {
            Utils.eventList.remove(Utils.eventList.size() - 1);
            Log.e("STAG","______ in if con "+Utils.eventList);

        }
        Log.e("STAG","_______________"+"onBackPressed is called");*/
        setResult(AccountActivity.STAY);
        finish();

    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_loginBtn:
                if (!editText_email.getText().toString().trim().equalsIgnoreCase("") && !editText_password.getText().toString().trim().equalsIgnoreCase("")) {
                    if (SparkleApp.getInstance().isEmailValid(editText_email.getText().toString().trim())) {
                        loginData(editText_email.getText().toString().trim(), editText_password.getText().toString().trim());

                    } else {
                        Toast.makeText(getApplicationContext(), "Invalid e-mail address", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getApplicationContext(), "E-mail and Password fields are required", Toast.LENGTH_SHORT).show();
                }

                break;
            case R.id.btn_signupRequest:
                Intent singupIntent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(singupIntent);

            default:
                break;
        }
    }

    private void loginData(final String email, final String password) {
        if (InternetConnectivity.isConnectedToInternet(LoginActivity.this)) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("user_email", email);
            params.put("password", password);
            params.put("device_id", CommonFunc.getDeviceId(getApplicationContext()));
            Log.e("Device_ID",CommonFunc.getDeviceId(getApplicationContext()));
            client.post(Urls.BASE_URL + "index.php/api/logins", params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.d("Sajal", response.toString());
                    try {
                        parseLoginData(response);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.e("Jewel", responseString);
                    new PreferenceUtil(getApplicationContext()).setLoginStatus(false);
                }
            });
        } else {
            SparkleApp.getInstance().openAlert("Test", LoginActivity.this);
        }
    }

    private void parseLoginData(JSONObject jData) throws JSONException {
        int logindata = 0;
        String user_id="";
        JSONObject jDataObj = new JSONObject(jData.toString());
        logindata = jDataObj.getInt("message");

        if (logindata == 1) {

            try {
                JSONObject user_data = jDataObj.getJSONObject("user_data");
                user_id = user_data.getString("id");

            }catch (Exception e)
            {
                Log.e("Execption",""+e);
            }

           /* //for google analytics
            MyApp.getInstance().trackEvent((ArrayList<String>) Utils.eventList, Globals.SIGNIN_BUTTON, Globals.ACTION);*/

            //startActivity(new Intent(LoginActivity.this, MainActivity.class));
            Toast.makeText(getApplicationContext(), "You are successfully logged in. Welcome to Baajna", Toast.LENGTH_SHORT).show();

            new Utils().saveSharedPref(Globals.USER_ID, user_id);
            new PreferenceUtil(getApplicationContext()).setLoginStatus(true);

            if (isMenu) {
                finish();
            } else {
                startActivity(new Intent(LoginActivity.this, SplashActivity.class));
            }

            Log.e("Login", "status" + isRegistered());

        } else {
            Toast.makeText(getApplicationContext(), "Wrong username/Password", Toast.LENGTH_SHORT).show();
            new PreferenceUtil(getApplicationContext()).setLoginStatus(false);
            //SparkleApp.getInstance().setMoUser(null);
        }

    }

    private boolean isRegistered() {
        String myToken = CommonFunc.getPref(this, Globals.USER_LOGIN);
        if (!myToken.equals("na")) {
            return true;
        }

        return false;
    }

}


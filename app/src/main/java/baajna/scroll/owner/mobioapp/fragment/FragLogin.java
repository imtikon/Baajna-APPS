package baajna.scroll.owner.mobioapp.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.mobioapp.baajna.R;

import org.json.JSONException;
import org.json.JSONObject;

import baajna.scroll.owner.mobioapp.activity.AccountActivity;
import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.activity.SignupActivity;
import baajna.scroll.owner.mobioapp.activity.SplashActivity;
import baajna.scroll.owner.mobioapp.connection.InternetConnectivity;
import baajna.scroll.owner.mobioapp.localDatabase.PreferenceUtil;
import baajna.scroll.owner.mobioapp.utils.CommonFunc;
import baajna.scroll.owner.mobioapp.utils.Globals;
import baajna.scroll.owner.mobioapp.utils.SparkleApp;
import baajna.scroll.owner.mobioapp.utils.Urls;
import cz.msebera.android.httpclient.Header;

public class FragLogin extends Fragment implements View.OnClickListener {

    private EditText editText_password;
    private EditText editText_email;

    public static Button btnLogin;
    public static Button btnSignUp;

    private boolean isMenu = false;
    Context context;
    private View view;

    public static FragLogin getInstance() {
        FragLogin fragLogin = new FragLogin();
        return fragLogin;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        //getActivity().requestWindowFeature(Window.FEATURE_NO_TITLE);
        //getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        view = inflater.inflate(R.layout.lay_account_login, container, false);
        context = getActivity();
        if (getActivity().getIntent().getExtras() != null)
        {
            isMenu = getActivity().getIntent().getExtras().getBoolean("isMenu");
        }

        initViews();
        setListener();
        loadData();

        return view;
    }


    private void initViews() {

        editText_email = (EditText) view.findViewById(R.id.edittext_loginEmail);
        editText_password = (EditText) view.findViewById(R.id.edittext_loginPassword);

        btnLogin = (Button) view.findViewById(R.id.btn_loginBtn);
        btnSignUp = (Button) view.findViewById(R.id.btn_signupRequest);
    }

    private void setListener() {
        btnLogin.setOnClickListener(this);
        btnSignUp.setOnClickListener(this);
    }

    private void loadData() {

    }

    public void goToMain(View view) {
        Intent intent = new Intent(getActivity().getApplication(), MainActivity.class);
        startActivity(intent);
        getActivity().setResult(AccountActivity.EXIT);
        getActivity().finish();
    }

    public void loginAccount(View view) {
        Intent intent = new Intent(getActivity().getApplication(), FragLogin.class);
        startActivity(intent);
        getActivity().setResult(AccountActivity.STAY);
        getActivity().finish();
    }

    public void onBackPressed() {
        getActivity().setResult(AccountActivity.STAY);
        getActivity().finish();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_loginBtn:
                if (!editText_email.getText().toString().trim().equalsIgnoreCase("")
                        && !editText_password.getText().toString().trim().equalsIgnoreCase("")) {
                    if (SparkleApp.getInstance().isEmailValid(editText_email.getText().toString().trim())) {
                        loginData(editText_email.getText().toString().trim(),
                                editText_password.getText().toString().trim());
                    } else {
                        Toast.makeText(getActivity().getApplicationContext(), "Invalid e-mail address", Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    Toast.makeText(getActivity().getApplicationContext(), "E-mail and Password fields are required", Toast.LENGTH_SHORT).show();
                }

                break;
            case R.id.btn_signupRequest:
                Intent singupIntent = new Intent(getActivity().getApplication(), SignupActivity.class);
                startActivity(singupIntent);

            default:
                break;
        }
    }

    private void loginData(final String email, final String password) {
        if (InternetConnectivity.isConnectedToInternet(getActivity())) {
            AsyncHttpClient client = new AsyncHttpClient();
            RequestParams params = new RequestParams();
            params.put("user_email", email);
            params.put("password", password);
            params.put("device_id",1);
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
                    new PreferenceUtil(getActivity().getApplicationContext()).setLoginStatus(false);
                }
            });
        } else {
            SparkleApp.getInstance().openAlert("Test", getActivity());
        }
    }

    private void parseLoginData(JSONObject jData) throws JSONException {
        int logindata = 0;
        JSONObject jDataObj = new JSONObject(jData.toString());
        logindata = jDataObj.getInt("message");

        if (logindata == 1) {
            //startActivity(new Intent(LoginActivity.this, MainActivity.class));
            Toast.makeText(getActivity().getApplicationContext(), "You are successfully logged in. Welcome to Baajna", Toast.LENGTH_SHORT).show();

            new PreferenceUtil(getActivity().getApplicationContext()).setLoginStatus(true);

            if (isMenu) {
                getActivity().finish();
            } else {
                startActivity(new Intent(getActivity().getApplication(), SplashActivity.class));
            }

            Log.e("Login", "status" + isRegistered());

        } else {
            Toast.makeText(getActivity().getApplicationContext(), "Wrong username/Password", Toast.LENGTH_SHORT).show();
            new PreferenceUtil(getActivity().getApplicationContext()).setLoginStatus(false);
            //SparkleApp.getInstance().setMoUser(null);
        }

    }

    private boolean isRegistered() {
        String myToken = CommonFunc.getPref(getActivity(), Globals.USER_LOGIN);
        if (!myToken.equals("na")) {
            return true;
        }

        return false;
    }

}


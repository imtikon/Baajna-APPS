package baajna.scroll.owner.mobioapp.utils;

import android.os.AsyncTask;



import java.io.IOException;
import java.util.ArrayList;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.NameValuePair;
import cz.msebera.android.httpclient.client.ClientProtocolException;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.entity.UrlEncodedFormEntity;
import cz.msebera.android.httpclient.client.methods.HttpPost;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;


public class MyOnlineTask extends AsyncTask<String, Integer, Boolean> {


    private String all_json_data = "";

    private ArrayList<NameValuePair> params;
    private OnLoadingOnline onLoadingOnline;

    public MyOnlineTask(ArrayList<NameValuePair> params) {
        this.params = params;
    }

    public void setOnLoading(OnLoadingOnline onLoadingOnline){
        this.onLoadingOnline=onLoadingOnline;
    }

    @Override
    protected void onPreExecute() {

    }

    @Override
    protected Boolean doInBackground(String... urls) {
        try {
            HttpClient client = new DefaultHttpClient();
            HttpPost post = new HttpPost(urls[0]);
            if(params!=null)
                post.setEntity(new UrlEncodedFormEntity(params,"UTF-8"));
            HttpResponse response = client.execute(post);

            int status = response.getStatusLine().getStatusCode();
            if (status == 200) {
                HttpEntity entity = response.getEntity();
                all_json_data = EntityUtils.toString(entity);

                return true;
            }
        } catch (ClientProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    protected void onPostExecute(Boolean result) {
        if(onLoadingOnline!=null)
            onLoadingOnline.afterLoadingOnlineData(result,all_json_data);
    }

    public interface OnLoadingOnline{
         public void afterLoadingOnlineData(boolean result, String json_data);
     }

}

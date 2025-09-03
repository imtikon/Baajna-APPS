package baajna.scroll.owner.mobioapp.asynctask;

import android.app.NotificationManager;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Environment;
import android.support.v4.app.NotificationCompat.Builder;
import android.support.v7.app.NotificationCompat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.mobioapp.baajna.R;

import baajna.scroll.owner.mobioapp.app.MyApp;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.utils.Globals;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;

/**
 * Created by Jewel on 12/21/2015.
 */
public class DownloadAsyncTask extends AsyncTask<String, Integer, Boolean> {

    String contentId = "0";
    String fileLocation = null, fileName = "";
    private Builder builder;
    private NotificationManager notifyMan;


    public DownloadAsyncTask(String contentId, String fileName) {
        this.contentId = contentId;
        this.fileName = fileName;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        customToastStart();
        //PendingIntent pIntent=PendingIntent.getActivity(MyApp.getAppContext(),1,new Intent(MyApp.getAppContext(), MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT);
        notifyMan = (NotificationManager) MyApp.getAppContext().getSystemService(Context.NOTIFICATION_SERVICE);
        builder = new NotificationCompat.Builder(MyApp.getAppContext());
        builder.setContentTitle("Download started").setContentText("Download in progress");
        builder.setSmallIcon(R.drawable.download_512);
        builder.setProgress(100, 0, false);
        //builder.setDeleteIntent(pIntent);
        notifyMan.notify(2, builder.build());

    }

    @Override
    protected Boolean doInBackground(String... params) {

        int count;
        Log.d("Jewel", params[0]);
        try {
            URL url = new URL(params[0]);

            URLConnection conn = url.openConnection();
            conn.connect();
            // this will be useful so that you can show a tipical 0-100% progress bar
            int lenghtOfFile = conn.getContentLength();

            // downlod the file
            InputStream input = new BufferedInputStream(url.openStream());
            String dir = Environment.getExternalStorageDirectory().getAbsolutePath();
            File fDir = new File(dir + Globals.DOWNLOAD_FOLDER);
            if (!fDir.isDirectory()) {
                fDir.mkdirs();
            }
            //Log.d("Jewel","dir: "+dir);
            fileLocation = fDir + "/" + fileName;


            OutputStream output = new FileOutputStream(fileLocation);

            byte data[] = new byte[1024*32];

            long total = 0;
            //output.write(data1.getBytes());

            while ((count = input.read(data)) != -1) {
                total += count;
                // publishing the progress....
                int progressPercent=(int) (total * 100 / lenghtOfFile);
                if(progressPercent % 1 == 0){  //publish progress on completion of every 20%
                    publishProgress(progressPercent);
                }
                output.write(data, 0, count);

            }

            output.flush();
            output.close();
            input.close();
            return true;
        } catch (Exception e) {
            Log.d("Jewel", e.toString());
        }
        return false;
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        Log.d("Jewel", values[0] + " d");
        builder.setProgress(100, values[0], false);
        builder.setContentText("Download in progress (" + values[0] + "%)");
        notifyMan.notify(2, builder.build());
        super.onProgressUpdate(values);
    }

    @Override
    protected void onPostExecute(Boolean result) {
        super.onPostExecute(result);
        if (result) {
            customToastStop();
            builder.setContentTitle("Download completed");
            builder.setContentText("");
            builder.setProgress(100, 0, false);

            notifyMan.notify(2, builder.build());
            //notifyMan.cancel(2);

            DbManager db = new DbManager(MyApp.getAppContext());
            db.addDownloadSong(Integer.valueOf(contentId), fileLocation);
            db.close();

            notifyMan.cancel(2);
        }


    }

    private void customToastStart()
    {
        Context context= MyApp.getAppContext();
        LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View customToastroot =inflater.inflate(R.layout.custom_toast_download, null);
        TextView textView =(TextView) customToastroot.findViewById(R.id.text1);
        textView.setText("Download started");
        Toast customtoast=new Toast(context);

        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_LONG);
        customtoast.show();
    }

    private void customToastStop()
    {
        Context context= MyApp.getAppContext();
        LayoutInflater inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View customToastroot =inflater.inflate(R.layout.custom_toast_download, null);
        TextView textView =(TextView) customToastroot.findViewById(R.id.text1);
        textView.setText("Download completed");
        Toast customtoast=new Toast(context);


        customtoast.setView(customToastroot);
        customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
        customtoast.setDuration(Toast.LENGTH_LONG);
        customtoast.show();
    }


}
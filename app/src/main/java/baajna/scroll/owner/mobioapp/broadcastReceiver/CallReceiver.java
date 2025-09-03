package baajna.scroll.owner.mobioapp.broadcastReceiver;

/**
 * Created by anuradha on 8/26/15.
 */

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;

import baajna.scroll.owner.mobioapp.activity.MainActivity;
import baajna.scroll.owner.mobioapp.localDatabase.DbManager;
import baajna.scroll.owner.mobioapp.services.MusicService;

public class CallReceiver extends BroadcastReceiver {
    TelephonyManager telManager;
    Context context;


    @Override
    public void onReceive(Context context, Intent intent) {


        this.context = context;
        telManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        telManager.listen(phoneListener, PhoneStateListener.LISTEN_CALL_STATE);

    }

    private final PhoneStateListener phoneListener = new PhoneStateListener() {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            try {
                switch (state) {
                    case TelephonyManager.CALL_STATE_RINGING: {
                        //PAUSE
                        MusicService.playerState=MusicService.STATE_PAUSE;
                        break;
                    }
                    case TelephonyManager.CALL_STATE_OFFHOOK: {

                        break;
                    }
                    case TelephonyManager.CALL_STATE_IDLE: {
                        //PLAY
                        MusicService.playerState=MusicService.STATE_PLAYING;
                        break;
                    }
                    default: {
                    }
                }
            } catch (Exception ex) {

            }
        }
    };

}
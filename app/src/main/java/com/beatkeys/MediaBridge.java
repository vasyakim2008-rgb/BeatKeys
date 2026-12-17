package com.beatkeys;
import android.service.notification.NotificationListenerService;
import android.media.session.*;
import android.content.*;
import java.util.*;
public class MediaBridge extends NotificationListenerService {
 public static MediaController current(Context c){
  try{MediaSessionManager m=(MediaSessionManager)c.getSystemService(Context.MEDIA_SESSION_SERVICE);
   List<MediaController> list=m.getActiveSessions(new ComponentName(c,MediaBridge.class));
   for(MediaController x:list){PlaybackState s=x.getPlaybackState();if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING)return x;}
   return list.isEmpty()?null:list.get(0);
  }catch(SecurityException e){return null;}
 }
}

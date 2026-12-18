package com.beatkeys;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.util.Rational;
import android.widget.*;
public class VideoActivity extends Activity {
 VideoView video; MediaController controls;
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff10131a);video=new VideoView(this);root.addView(video,new LinearLayout.LayoutParams(-1,0,1));controls=new MediaController(this);video.setMediaController(controls);Button pick=new Button(this);pick.setText("Открыть видео");root.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("video/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});Button pip=new Button(this);pip.setText("Картинка в картинке");root.addView(pip);pip.setOnClickListener(v->{if(android.os.Build.VERSION.SDK_INT>=26&&getPackageManager().hasSystemFeature("android.software.picture_in_picture"))enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(16,9)).build());});EditText url=new EditText(this);url.setHint("https://…/video.mp4");root.addView(url);Button link=new Button(this);link.setText("Открыть ссылку");root.addView(link);link.setOnClickListener(v->{String value=url.getText().toString().trim();if(value.startsWith("https://")){getSharedPreferences("glass",0).edit().putString("videoUri",value).apply();open(Uri.parse(value));}});setContentView(root);if(getIntent().getData()!=null)open(getIntent().getData());}
 void open(Uri uri){video.setVideoURI(uri);video.setOnPreparedListener(m->{video.seekTo(getIntent().getIntExtra("position",0));video.start();if(getIntent().getBooleanExtra("pip",false)&&getPackageManager().hasSystemFeature("android.software.picture_in_picture"))enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(16,9)).build());});}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==1&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}getSharedPreferences("glass",0).edit().putString("videoUri",uri.toString()).apply();open(uri);}}
 @Override public void onPictureInPictureModeChanged(boolean inPip,android.content.res.Configuration config){super.onPictureInPictureModeChanged(inPip,config);LinearLayout root=(LinearLayout)video.getParent();for(int i=1;i<root.getChildCount();i++)root.getChildAt(i).setVisibility(inPip?android.view.View.GONE:android.view.View.VISIBLE);if(inPip)controls.hide();}
}

package com.beatkeys;
import android.graphics.*;
import android.graphics.drawable.Drawable;
public final class GlassDrawable extends Drawable {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF r=new RectF();
 private final float radius;
 private final boolean borders;
 private int alpha=255;
 public GlassDrawable(float radius,boolean borders){this.radius=radius;this.borders=borders;}
 @Override public boolean isStateful(){return true;}
 @Override protected boolean onStateChange(int[] state){invalidateSelf();return true;}
 private boolean pressed(){for(int s:getState())if(s==android.R.attr.state_pressed)return true;return false;}
 @Override public void draw(Canvas c){
 r.set(getBounds());r.inset(0.7f,0.7f);if(r.width()<=0||r.height()<=0)return;
 float rad=Math.min(radius,Math.min(r.width(),r.height())/2);
 p.setStyle(Paint.Style.FILL);p.setAlpha(alpha);
 p.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,pressed()?new int[]{0x88d9efff,0x446a91ba,0x77c5e1ff}:new int[]{0x44d9efff,0x187d9bc4,0x30b4cfff},null,Shader.TileMode.CLAMP));
 c.drawRoundRect(r,rad,rad,p);
 if(borders){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);p.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,new int[]{0xaaffffff,0x20ffffff,0x10ffffff,0x66b8d9ff},new float[]{0,.32f,.65f,1},Shader.TileMode.CLAMP));c.drawRoundRect(r,rad,rad,p);}
 p.setShader(null);p.setStyle(Paint.Style.FILL);
 }
 @Override public void setAlpha(int a){alpha=a;invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
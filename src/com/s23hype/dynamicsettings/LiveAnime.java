package com.s23hype.dynamicsettings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.SystemClock;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

/** Local, muted video loop. No network, storage permission or background service. */
final class LiveAnime extends FrameLayout implements TextureView.SurfaceTextureListener {
 private final TextureView texture;
 private MediaPlayer player;
 private Surface surface;
 private ImageView glass;
 private boolean prepared, visible=true;
 private long lastSample;
 private int vw=144,vh=256;
 LiveAnime(Context context){
  super(context);
  setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff090c1c,0xff142c55,0xff050710}));
  texture=new TextureView(context);texture.setOpaque(false);
  texture.setSurfaceTextureListener(this);
  texture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  addView(texture,new FrameLayout.LayoutParams(-1,-1));
 }
 void bindGlass(ImageView image){
  glass=image;
  if(Build.VERSION.SDK_INT>=31)try{
   float r=11*getResources().getDisplayMetrics().density;
   image.setRenderEffect(RenderEffect.createBlurEffect(r,r,Shader.TileMode.CLAMP));
  }catch(Throwable ignored){}
 }
 @Override public void onSurfaceTextureAvailable(SurfaceTexture t,int w,int h){
  release();
  surface=new Surface(t);
  try{
   Context module=getContext().getPackageName().equals("com.s23hype.dynamicsettings")?getContext():getContext().createPackageContext("com.s23hype.dynamicsettings",0);
   player=new MediaPlayer();final MediaPlayer local=player;
   try(AssetFileDescriptor fd=module.getAssets().openFd("anime_loop.mp4")){
    local.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
   }
   local.setSurface(surface);local.setLooping(true);local.setVolume(0f,0f);
   local.setOnVideoSizeChangedListener((m,x,y)->{if(m==player&&x>0&&y>0){vw=x;vh=y;crop();}});
   local.setOnPreparedListener(m->{if(m!=player)return;prepared=true;crop();if(visible&&getWindowVisibility()==VISIBLE&&isShown()){try{m.start();if(!ValueAnimator.areAnimatorsEnabled())postDelayed(()->{if(m==player)try{m.pause();}catch(Exception ignored){}},140);}catch(Exception ignored){}}});
   local.setOnErrorListener((m,what,extra)->{if(m==player)release();return true;});
   local.prepareAsync();
  }catch(Throwable ignored){release();}
  crop();
 }
 private void crop(){
  int w=texture.getWidth(),h=texture.getHeight();
  if(w<=0||h<=0||vw<=0||vh<=0)return;
  float source=(float)vw/vh,target=(float)w/h;
  float sx=source>target?source/target:1f;
  float sy=source<target?target/source:1f;
  Matrix matrix=new Matrix();
  // Keep the upper portrait (eyes) visible in the wide hero.
  matrix.setScale(sx,sy,w*.5f,h*.37f);texture.setTransform(matrix);
 }
 @Override public void onSurfaceTextureSizeChanged(SurfaceTexture t,int w,int h){crop();}
 @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture t){release();return true;}
 @Override public void onSurfaceTextureUpdated(SurfaceTexture t){
  long now=SystemClock.uptimeMillis();
  if(glass==null||!visible||now-lastSample<220||!isShown())return;
  lastSample=now;
  try{
   // Low-resolution local video sample for the frosted glass only.
   Bitmap full=texture.getBitmap(96,96);
   if(full!=null){
    Bitmap band=Bitmap.createBitmap(full,0,72,96,24);
    glass.setImageBitmap(band);
    if(band!=full)full.recycle();
   }
  }catch(Throwable ignored){}
 }
 @Override public void onVisibilityAggregated(boolean isVisible){
  super.onVisibilityAggregated(isVisible);visible=isVisible;
  updatePlayback();
 }
 @Override protected void onWindowVisibilityChanged(int visibility){
  super.onWindowVisibilityChanged(visibility);updatePlayback();
 }
 private void updatePlayback(){
  if(player==null||!prepared)return;
  try{
   boolean play=visible&&getWindowVisibility()==VISIBLE&&isShown()&&ValueAnimator.areAnimatorsEnabled();
   if(play&&!player.isPlaying())player.start();
   else if(!play&&player.isPlaying())player.pause();
  }catch(Throwable ignored){}
 }
 @Override protected void onDetachedFromWindow(){release();if(glass!=null){glass.setImageDrawable(null);glass=null;}super.onDetachedFromWindow();}
 private void release(){
  prepared=false;
  if(player!=null){try{player.release();}catch(Throwable ignored){}player=null;}
  if(surface!=null){try{surface.release();}catch(Throwable ignored){}surface=null;}
 }
}

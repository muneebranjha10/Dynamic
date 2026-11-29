package com.s23hype.dynamicsettings;
import android.animation.ValueAnimator;import android.content.Context;import android.content.res.AssetFileDescriptor;
import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.media.MediaPlayer;import android.net.Uri;import android.os.Build;import android.os.SystemClock;
import android.view.*;import android.widget.*;

final class LiveAnime extends FrameLayout implements TextureView.SurfaceTextureListener {
 private final TextureView texture;private final ImageView photo;
 private MediaPlayer player;private Surface surface;private final java.util.ArrayList<ImageView> glasses=new java.util.ArrayList<>();
 private boolean prepared,visible=true;private long lastSample;private int vw=144,vh=256,generation;private Uri uri;private String kind="";
 LiveAnime(Context c){super(c);setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff090c1c,0xff142c55,0xff050710}));
 photo=new ImageView(c);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);addView(photo,new FrameLayout.LayoutParams(-1,-1));
 texture=new TextureView(c);texture.setOpaque(false);texture.setSurfaceTextureListener(this);addView(texture,new FrameLayout.LayoutParams(-1,-1));
 setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
 void bindGlass(ImageView image){glasses.add(image);image.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)scheduleGlass();});if(Build.VERSION.SDK_INT>=31)try{float r=13*getResources().getDisplayMetrics().density;image.setRenderEffect(RenderEffect.createBlurEffect(r,r,Shader.TileMode.CLAMP));}catch(Throwable ignored){}}
 private final Runnable resample=()->refreshGlass();
 private void scheduleGlass(){removeCallbacks(resample);post(resample);}
 void refreshGlass(){if(!isAttachedToWindow())return;if("photo".equals(kind))samplePhoto();else if(texture.isAvailable())try{Bitmap b=texture.getBitmap(144,144);if(b!=null)sample(b);}catch(Exception ignored){}}
 void setTheme(Uri newUri,String type){uri=newUri;kind=type;int g=++generation;release();photo.setImageDrawable(null);for(ImageView v:glasses)v.setImageDrawable(null);
 if(uri!=null&&"photo".equals(kind)){
 texture.setVisibility(GONE);photo.setVisibility(VISIBLE);
 new Thread(()->{try{Bitmap b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContext().getContentResolver(),newUri),(d,i,s)->{
 int w=i.getSize().getWidth(),h=i.getSize().getHeight();float f=Math.min(1f,2200f/Math.max(w,h));d.setTargetSize(Math.max(1,(int)(w*f)),Math.max(1,(int)(h*f)));d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});
 post(()->{if(g==generation&&isAttachedToWindow()){photo.setImageBitmap(b);scheduleGlass();}});}catch(Exception ignored){} },"DynamicPhoto").start();
 }else{photo.setVisibility(GONE);texture.setVisibility(VISIBLE);if(texture.isAvailable())open(texture.getSurfaceTexture());}}
 @Override public void onSurfaceTextureAvailable(SurfaceTexture t,int w,int h){if(!"photo".equals(kind))open(t);}
 private void open(SurfaceTexture t){if(t==null)return;release();surface=new Surface(t);
 try{player=new MediaPlayer();final MediaPlayer local=player;
 if(uri!=null&&"video".equals(kind))local.setDataSource(getContext(),uri);
 else{Context module=getContext().getPackageName().equals("com.s23hype.dynamicsettings")?getContext():getContext().createPackageContext("com.s23hype.dynamicsettings",0);
 try(AssetFileDescriptor fd=module.getAssets().openFd("anime_loop.mp4")){local.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());}}
 local.setSurface(surface);local.setLooping(true);local.setVolume(0,0);
 local.setOnVideoSizeChangedListener((m,x,y)->{if(m==player&&x>0&&y>0){vw=x;vh=y;crop();}});
 local.setOnPreparedListener(m->{if(m!=player)return;if(uri!=null&&(m.getDuration()<=0||m.getDuration()>600000)){release();return;}prepared=true;crop();updatePlayback();});
 local.setOnErrorListener((m,w,e)->{if(m==player)release();return true;});local.prepareAsync();
 }catch(Exception ignored){release();}}
 private void crop(){int w=texture.getWidth(),h=texture.getHeight();if(w<=0||h<=0||vw<=0||vh<=0)return;float src=(float)vw/vh,dst=(float)w/h;Matrix m=new Matrix();m.setScale(Math.max(1,src/dst),Math.max(1,dst/src),w*.5f,h*.5f);texture.setTransform(m);}
 @Override public void onSurfaceTextureSizeChanged(SurfaceTexture t,int w,int h){crop();}
 @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture t){release();return true;}
 @Override public void onSurfaceTextureUpdated(SurfaceTexture t){long now=SystemClock.uptimeMillis();if(glasses.isEmpty()||!visible||now-lastSample<100||!isShown())return;lastSample=now;try{Bitmap b=texture.getBitmap(144,144);if(b!=null)sample(b);}catch(Exception ignored){}}
 private void samplePhoto(){if(glasses.isEmpty()||photo.getWidth()<=0||photo.getHeight()<=0)return;try{Bitmap b=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(144f/photo.getWidth(),144f/photo.getHeight());photo.draw(c);sample(b);}catch(Exception ignored){}}
 private void sample(Bitmap b){
 if(getWidth()<=0||getHeight()<=0)return;
 int[] p=new int[2],q=new int[2];getLocationOnScreen(p);
 for(ImageView glass:glasses){
  if(glass.getWidth()<=0||glass.getHeight()<=0||!glass.isShown())continue;
  glass.getLocationOnScreen(q);
  int x=Math.max(0,Math.min(b.getWidth()-1,(q[0]-p[0])*b.getWidth()/getWidth()));
  int y=Math.max(0,Math.min(b.getHeight()-1,(q[1]-p[1])*b.getHeight()/getHeight()));
  int w=Math.max(1,Math.min(b.getWidth()-x,glass.getWidth()*b.getWidth()/getWidth()));
  int h=Math.max(1,Math.min(b.getHeight()-y,glass.getHeight()*b.getHeight()/getHeight()));
  Bitmap crop=Bitmap.createBitmap(b,x,y,w,h);glass.setImageBitmap(crop);
  int rgb=b.getPixel(Math.min(b.getWidth()-1,x+w/2),Math.min(b.getHeight()-1,y+h/2));float lum=(.2126f*Color.red(rgb)+.7152f*Color.green(rgb)+.0722f*Color.blue(rgb))/255f;
  // Local contrast correction keeps white labels readable on bright wallpaper.
  int shade=Math.round(22+lum*75);glass.setColorFilter(Color.argb(shade,0,0,0),PorterDuff.Mode.SRC_ATOP);
 }
 }
 @Override public void onVisibilityAggregated(boolean v){super.onVisibilityAggregated(v);visible=v;updatePlayback();}
 @Override protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);updatePlayback();}
 private void updatePlayback(){if(player==null||!prepared)return;try{boolean play=visible&&isShown()&&getWindowVisibility()==VISIBLE&&ValueAnimator.areAnimatorsEnabled();if(play&&!player.isPlaying())player.start();else if(!play&&player.isPlaying())player.pause();}catch(Exception ignored){}}
 @Override protected void onDetachedFromWindow(){removeCallbacks(resample);generation++;release();for(ImageView v:glasses)v.setImageDrawable(null);photo.setImageDrawable(null);super.onDetachedFromWindow();}
 private void release(){prepared=false;if(player!=null){try{player.release();}catch(Exception ignored){}player=null;}if(surface!=null){try{surface.release();}catch(Exception ignored){}surface=null;}}
}
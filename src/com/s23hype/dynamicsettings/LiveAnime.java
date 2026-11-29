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
 private final java.util.IdentityHashMap<ImageView,OpticalGlass.Lens> lenses=new java.util.IdentityHashMap<>();
 private Bitmap lastFrame;
 void bindGlass(ImageView image){bindGlass(image,24,7,10);}
 void bindGlass(ImageView image,float radius,float blur,float depth){
  glasses.add(image);lenses.put(image,new OpticalGlass.Lens(image,radius,blur,depth));
  image.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)scheduleGlass();});
 }
 void pulseGlass(ImageView image,View origin,float x,float y){
  OpticalGlass.Lens lens=lenses.get(image);if(lens==null)return;
  int[] a=new int[2],b=new int[2];origin.getLocationOnScreen(a);image.getLocationOnScreen(b);
  lens.pulse(a[0]+x-b[0],a[1]+y-b[1]);
 }
 void moveGlass(ImageView image){if(lastFrame!=null&&!lastFrame.isRecycled())sampleOne(lastFrame,image);}
 private final Runnable resample=()->refreshGlass();
 private void scheduleGlass(){removeCallbacks(resample);post(resample);}
 void refreshGlass(){if(!isAttachedToWindow())return;if("photo".equals(kind))samplePhoto();else if(texture.isAvailable())try{Bitmap b=texture.getBitmap(sampleW(),sampleH());if(b!=null)sample(b);}catch(Exception ignored){}}
 void setTheme(Uri newUri,String type){uri=newUri;kind=type;int g=++generation;release();lastFrame=null;photo.setImageDrawable(null);for(ImageView v:glasses)v.setImageDrawable(null);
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
 @Override public void onSurfaceTextureUpdated(SurfaceTexture t){long now=SystemClock.uptimeMillis();if(glasses.isEmpty()||!visible||now-lastSample<48||!isShown())return;lastSample=now;try{Bitmap b=texture.getBitmap(sampleW(),sampleH());if(b!=null)sample(b);}catch(Exception ignored){}}
 private int sampleW(){return Math.max(1,Math.round(640f*getWidth()/Math.max(1,Math.max(getWidth(),getHeight()))));}
 private int sampleH(){return Math.max(1,Math.round(640f*getHeight()/Math.max(1,Math.max(getWidth(),getHeight()))));}
 private void samplePhoto(){if(glasses.isEmpty()||photo.getWidth()<=0||photo.getHeight()<=0)return;try{Bitmap b=Bitmap.createBitmap(sampleW(),sampleH(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(b.getWidth()/(float)photo.getWidth(),b.getHeight()/(float)photo.getHeight());photo.draw(c);sample(b);}catch(Exception ignored){}}
 private void sample(Bitmap b){lastFrame=b;for(ImageView glass:glasses)sampleOne(b,glass);}
 private void sampleOne(Bitmap b,ImageView glass){
  if(getWidth()<=0||getHeight()<=0||glass.getWidth()<=0||glass.getHeight()<=0||!glass.isShown())return;
  int[] p=new int[2],q=new int[2];getLocationOnScreen(p);glass.getLocationOnScreen(q);
  int x=Math.max(0,Math.min(b.getWidth()-1,(q[0]-p[0])*b.getWidth()/getWidth()));
  int y=Math.max(0,Math.min(b.getHeight()-1,(q[1]-p[1])*b.getHeight()/getHeight()));
  int w=Math.max(1,Math.min(b.getWidth()-x,glass.getWidth()*b.getWidth()/getWidth()));
  int h=Math.max(1,Math.min(b.getHeight()-y,glass.getHeight()*b.getHeight()/getHeight()));
  int rgb=b.getPixel(x+w/2,y+h/2);float lum=(.2126f*Color.red(rgb)+.7152f*Color.green(rgb)+.0722f*Color.blue(rgb))/255f;
  OpticalGlass.Lens lens=lenses.get(glass);
  if(glass.isHardwareAccelerated()&&lens!=null&&lens.frame(b,q[0]-p[0],q[1]-p[1],glass.getWidth(),glass.getHeight(),getWidth(),getHeight(),.10f+lum*.17f))return;
  Bitmap crop=Bitmap.createBitmap(b,x,y,w,h);glass.setImageBitmap(crop);
  glass.setColorFilter(Color.argb(Math.round(22+lum*65),0,0,0),PorterDuff.Mode.SRC_ATOP);
  if(Build.VERSION.SDK_INT>=31&&glass.getTag()==null){try{float radius=5*getResources().getDisplayMetrics().density;glass.setRenderEffect(RenderEffect.createBlurEffect(radius,radius,Shader.TileMode.CLAMP));glass.setTag("glass-fallback");}catch(Throwable ignored){}}
 }
 @Override public void onVisibilityAggregated(boolean v){super.onVisibilityAggregated(v);visible=v;updatePlayback();}
 @Override protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);updatePlayback();}
 private void updatePlayback(){if(player==null||!prepared)return;try{boolean play=visible&&isShown()&&getWindowVisibility()==VISIBLE&&ValueAnimator.areAnimatorsEnabled();if(play&&!player.isPlaying())player.start();else if(!play&&player.isPlaying())player.pause();}catch(Exception ignored){}}
 @Override protected void onDetachedFromWindow(){removeCallbacks(resample);generation++;release();lastFrame=null;for(ImageView v:glasses)v.setImageDrawable(null);photo.setImageDrawable(null);super.onDetachedFromWindow();}
 private void release(){prepared=false;if(player!=null){try{player.release();}catch(Exception ignored){}player=null;}if(surface!=null){try{surface.release();}catch(Exception ignored){}surface=null;}}
}
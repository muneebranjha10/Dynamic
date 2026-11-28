package com.s23hype.dynamicsettings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.animation.PathInterpolator;

/** Cinematic rack-focus transition. GPU blur on Android 12+, graceful fade elsewhere. */
final class FocusTransition {
 private final View page, backdrop;
 private final boolean hasBackdrop;
 private final float density;
 private ValueAnimator animator;
 private float progress;
 private int lastPage=-1,lastBackdrop=-1;
 private boolean gpu;
 private static final int LEVELS=12;
 private final RenderEffect[] effects=new RenderEffect[LEVELS+1];
 FocusTransition(View page,View backdrop,boolean hasBackdrop){
  this.page=page;this.backdrop=backdrop;this.hasBackdrop=hasBackdrop;
  density=page.getResources().getDisplayMetrics().density;
 }
 void prepare(){progress=0;page.setAlpha(0);page.setScaleX(.955f);page.setScaleY(.955f);page.setTranslationY(14*density);}
 void open(){
  gpu=Build.VERSION.SDK_INT>=31&&page.isHardwareAccelerated();
  if(gpu){try{for(int i=1;i<=LEVELS;i++){float radius=28*density*i/LEVELS;effects[i]=RenderEffect.createBlurEffect(radius,radius,Shader.TileMode.CLAMP);}}catch(Throwable ignored){gpu=false;}}
  if(!ValueAnimator.areAnimatorsEnabled()){apply(1);return;}
  apply(progress);animateTo(1,490,new PathInterpolator(.20f,0,.18f,1),null);
 }
 void close(Runnable done){
  if(!ValueAnimator.areAnimatorsEnabled()||progress<=.001f){stop();done.run();return;}
  animateTo(0,390,new PathInterpolator(.28f,0,.55f,1),done);
 }
 private void animateTo(float end,long duration,PathInterpolator curve,Runnable done){
  stop();
  final ValueAnimator a=ValueAnimator.ofFloat(progress,end);animator=a;
  a.setDuration(Math.max(100,Math.round(duration*Math.abs(end-progress))));a.setInterpolator(curve);
  a.addUpdateListener(v->apply((float)v.getAnimatedValue()));
  a.addListener(new AnimatorListenerAdapter(){
   boolean cancelled;
   @Override public void onAnimationCancel(Animator a){cancelled=true;}
   @Override public void onAnimationEnd(Animator a){
    if(cancelled)return;animator=null;apply(end);if(done!=null)done.run();
   }
  });
  a.start();
 }
 private float clamp(float p){return Math.max(0,Math.min(1,p));}
 private float smooth(float p){p=clamp(p);return p*p*(3-2*p);}
 private void apply(float p){
  progress=clamp(p);
  float opacity=smooth((progress-.045f)/.76f);
  float focus=smooth((progress-.14f)/.75f);
  page.setAlpha(opacity);page.setScaleX(.955f+.045f*progress);page.setScaleY(.955f+.045f*progress);
  page.setTranslationY(14*density*(1-progress));
  if(hasBackdrop){
   // Keep the captured Settings page under the incoming page, defocus it as the new page appears.
   backdrop.setVisibility(progress>=.999f?View.INVISIBLE:View.VISIBLE);
   backdrop.setAlpha(1);backdrop.setScaleX(1+.025f*progress);backdrop.setScaleY(1+.025f*progress);
  }
  if(gpu){
   int pg=(progress<=0||progress>=.999f)?0:Math.round((1-focus)*LEVELS);
   int bg=progress>=.999f?0:Math.round(smooth(progress/.55f)*LEVELS);
   try{
    if(pg!=lastPage){page.setRenderEffect(effects[pg]);lastPage=pg;}
    if(hasBackdrop&&bg!=lastBackdrop){backdrop.setRenderEffect(effects[bg]);lastBackdrop=bg;}
   }catch(Throwable ignored){clearEffects();gpu=false;}
  }
 }
 private void stop(){if(animator!=null){ValueAnimator a=animator;animator=null;a.cancel();}}
 private void clearEffects(){if(Build.VERSION.SDK_INT>=31){try{page.setRenderEffect(null);backdrop.setRenderEffect(null);}catch(Throwable ignored){}}lastPage=lastBackdrop=0;}
 void dispose(){stop();clearEffects();for(int i=0;i<effects.length;i++)effects[i]=null;}
}

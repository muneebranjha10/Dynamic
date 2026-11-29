package com.s23hype.dynamicsettings;

import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.ImageView;

/**
 * Local wallpaper optical material. Original implementation inspired by
 * GlassLayer 1.4.0 by DrDisagree and AndroidLiquidGlass by Kyant.
 * No upstream SystemUI hooks or screen-capture code is included.
 */
final class OpticalGlass {
 private static final String AGSL =
 "uniform shader image;\n"+
 "uniform float2 extent; uniform float corner; uniform float depth; uniform float density;\n"+
 "uniform float2 touch; uniform float wave; uniform float amount;\n"+
 "float sdf(float2 p){ float2 h=extent*0.5; float r=min(corner,min(h.x,h.y)); float2 q=abs(p-h)-h+r; return length(max(q,0.0))+min(max(q.x,q.y),0.0)-r; }\n"+
 "half4 main(float2 p){\n"+
 " float d=sdf(p); float2 ex=float2(0.75,0.0); float2 ey=ex.yx;\n"+
 " float2 n=float2(sdf(p+ex)-sdf(p-ex),sdf(p+ey)-sdf(p-ey)); n=n/max(length(n),0.001);\n"+
 " float band=1.0-smoothstep(0.0,depth*1.75,max(-d,0.0));\n"+
 " float bevel=band*band; float2 delta=-n*(depth*0.78*bevel);\n"+
 " float2 ray=p-touch; float len=length(ray); float maxR=length(extent);\n"+
 " float ring=(len-wave*maxR*0.72)/max(7.0*density,1.0);\n"+
 " float ripple=sin(ring*2.3)*exp(-ring*ring*0.22)*amount*(1.0-wave);\n"+
 " delta+=ray/max(len,1.0)*ripple*6.0*density;\n"+
 " float2 lo=float2(0.5); float2 hi=max(extent-lo,lo);\n"+
 " half4 base=image.eval(clamp(p+delta,lo,hi));\n"+
 " half red=image.eval(clamp(p+delta*1.055,lo,hi)).r;\n"+
 " half blue=image.eval(clamp(p+delta*0.945,lo,hi)).b;\n"+
 " half3 rgb=half3(red,base.g,blue);\n"+
 " half lum=dot(rgb,half3(0.2126,0.7152,0.0722)); rgb=mix(half3(lum),rgb,1.055);\n"+
 " float shine=max(0.0,dot(n,normalize(float2(-0.62,-0.78))));\n"+
 " float bottom=max(0.0,dot(n,normalize(float2(0.4,0.9))));\n"+
 " float edge=1.0-smoothstep(0.0,1.6*density,max(-d,0.0));\n"+
 " float fresnel=bevel*bevel;\n"+
 " rgb+=half3((edge*(0.065+shine*0.19)+fresnel*shine*0.075+abs(ripple)*0.035)*base.a);\n"+
 " rgb-=half3(bottom*bevel*0.065*base.a);\n"+
 " return half4(clamp(rgb,half3(0.0),half3(base.a)),base.a);\n"+
 "}";

 static final class Lens {
  final ImageView view; final float radiusDp, blurDp, depthDp;
  final float density;
  RuntimeShader shader; RenderEffect blur; ValueAnimator ripple; boolean failed;
  Lens(ImageView view,float radiusDp,float blurDp,float depthDp){
   this.view=view;this.radiusDp=radiusDp;this.blurDp=blurDp;this.depthDp=depthDp;
   density=view.getResources().getDisplayMetrics().density;
   view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r-l!=or-ol||b-t!=ob-ot)setup();});
   view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
    @Override public void onViewAttachedToWindow(View v){setup();}
    @Override public void onViewDetachedFromWindow(View v){if(ripple!=null)ripple.cancel();}
   });
   setup();
  }
  void setup(){
   if(view.getWidth()<=0||view.getHeight()<=0||Build.VERSION.SDK_INT<31)return;
   if(ripple!=null)ripple.cancel();
   try{
    float rad=Math.max(1f,blurDp*density);
    blur=RenderEffect.createBlurEffect(rad,rad,Shader.TileMode.CLAMP);
    if(Build.VERSION.SDK_INT<33||failed){view.setRenderEffect(blur);return;}
    if(shader==null)shader=new RuntimeShader(AGSL);
    shader.setFloatUniform("extent",(float)view.getWidth(),(float)view.getHeight());
    shader.setFloatUniform("corner",Math.min(radiusDp*density,Math.min(view.getWidth(),view.getHeight())/2f));
    shader.setFloatUniform("density",density);
    shader.setFloatUniform("depth",Math.min(depthDp*density,Math.min(view.getWidth(),view.getHeight())*.22f));
    shader.setFloatUniform("touch",view.getWidth()/2f,view.getHeight()/2f);
    update(1f,0f);
   }catch(Throwable t){fallback();}
  }
  void update(float wave,float amount){
   if(shader==null||failed||Build.VERSION.SDK_INT<33)return;
   try{
    shader.setFloatUniform("wave",wave);shader.setFloatUniform("amount",amount);
    RenderEffect lens=RenderEffect.createRuntimeShaderEffect(shader,"image");
    view.setRenderEffect(RenderEffect.createChainEffect(lens,blur));
   }catch(Throwable t){fallback();}
  }
  void fallback(){failed=true;shader=null;if(Build.VERSION.SDK_INT>=31)try{view.setRenderEffect(blur);}catch(Throwable ignored){}}
  void pulse(float x,float y){
   if(shader==null||failed||!ValueAnimator.areAnimatorsEnabled()||!view.isAttachedToWindow())return;
   if(ripple!=null)ripple.cancel();
   try{shader.setFloatUniform("touch",Math.max(0,Math.min(view.getWidth(),x)),Math.max(0,Math.min(view.getHeight(),y)));
    ripple=ValueAnimator.ofFloat(0,1);ripple.setDuration(520);ripple.setInterpolator(a->a);
    ripple.addUpdateListener(a->update((float)a.getAnimatedValue(),1f));
    ripple.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator a){update(1f,0f);}});
    ripple.start();
   }catch(Throwable t){fallback();}
  }
 }
 /** Normalized underdamped spring response, with bounded overshoot. */
 static Interpolator spring(){return t->{
  if(t<=0||t>=1)return t;
  double u=1-Math.exp(-7.4*t)*(Math.cos(11*t)+(7.4/11)*Math.sin(11*t));
  return (float)Math.max(0,Math.min(1.075,u));
 };}
}

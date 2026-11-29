package com.s23hype.dynamicsettings;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.ImageView;

/** Local wallpaper lens; original implementation inspired by GlassLayer and AndroidLiquidGlass. */
final class OpticalGlass {
 // The input is the ENTIRE wallpaper, mapped to local coordinates. Rays can cross
 // the lens boundary and sample the actual scene instead of stretching a cropped image.
 private static final String AGSL =
 "uniform shader scene;\n"+
 "uniform float2 extent; uniform float corner; uniform float depth; uniform float density;\n"+
 "uniform float2 touch; uniform float wave; uniform float amount; uniform float softness; uniform float tint;\n"+
 "float sd(float2 p){float2 h=extent*0.5;float r=min(corner,min(h.x,h.y));float2 q=abs(p-h)-h+r;return length(max(q,float2(0.0)))+min(max(q.x,q.y),0.0)-r;}\n"+
 "half4 main(float2 p){\n"+
 " float d=sd(p);float z=max(-d,0.0);float2 ex=float2(0.8,0.0);float2 ey=ex.yx;\n"+
 " float2 n=float2(sd(p+ex)-sd(p-ex),sd(p+ey)-sd(p-ey));n=n/max(length(n),0.001);\n"+
 " float edgeDepth=max(depth,1.0);float bevel=1.0-smoothstep(0.0,edgeDepth*1.45,z);\n"+
 " float dome=sqrt(max(0.0,1.0-bevel*bevel));float bend=bevel*(0.55+0.45*dome);\n"+
 " float2 delta=-n*edgeDepth*1.9*bend;\n"+
 " float2 center=p-extent*0.5;delta-=center*0.035*(1.0-bevel);\n"+
 " float2 ray=p-touch;float len=length(ray);float ring=(len-wave*length(extent)*0.85)/max(6.0*density,1.0);\n"+
 " float ripple=sin(ring*2.1)*exp(-ring*ring*0.22)*amount*(1.0-wave);delta+=ray/max(len,1.0)*ripple*8.0*density;\n"+
 " float2 uv=p+delta;float s=softness*density*(1.0-0.65*bevel);\n"+
 " float3 rgb=float3(scene.eval(uv).rgb)*0.44;\n"+
 " rgb+=float3(scene.eval(uv+float2(s,0.0)).rgb)*0.14;rgb+=float3(scene.eval(uv-float2(s,0.0)).rgb)*0.14;\n"+
 " rgb+=float3(scene.eval(uv+float2(0.0,s)).rgb)*0.14;rgb+=float3(scene.eval(uv-float2(0.0,s)).rgb)*0.14;\n"+
 " float dispersion=bevel*2.2*density;float red=float(scene.eval(uv-n*dispersion).r);float blue=float(scene.eval(uv+n*dispersion).b);\n"+
 " rgb.r=mix(rgb.r,red,bevel*0.77);rgb.b=mix(rgb.b,blue,bevel*0.77);\n"+
 " float lum=dot(rgb,float3(0.2126,0.7152,0.0722));rgb=mix(float3(lum),rgb,1.10);\n"+
 " rgb*=1.0-tint*(0.48+0.52*lum);\n"+
 " float top=max(0.0,dot(n,normalize(float2(-0.55,-0.83))));float bottom=max(0.0,dot(n,normalize(float2(0.60,0.80))));\n"+
 " float rim=1.0-smoothstep(0.0,1.15*density,z);float ridge=(z-edgeDepth*0.29)/max(1.1*density,1.0);float inner=exp(-ridge*ridge);\n"+
 " float spec=rim*(0.12+top*0.64+bottom*0.15)+inner*top*0.20;\n"+
 " rgb+=float3(spec+bevel*top*0.065+abs(ripple)*0.03);rgb-=float3(bevel*bottom*0.09);\n"+
 " return half4(half3(clamp(rgb,float3(0.0),float3(1.0))),1.0);\n"+
 "}";

 static final class Lens {
  final ImageView view;final float radiusDp,blurDp,depthDp,density;
  RuntimeShader shader;Paint paint;LensDrawable drawable;ValueAnimator ripple;boolean failed,logged;
  float wave=1,amount=0,touchX,touchY;
  Lens(ImageView view,float radiusDp,float blurDp,float depthDp){
   this.view=view;this.radiusDp=radiusDp;this.blurDp=blurDp;this.depthDp=depthDp;density=view.getResources().getDisplayMetrics().density;
   view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
    @Override public void onViewAttachedToWindow(View v){}
    @Override public void onViewDetachedFromWindow(View v){if(ripple!=null)ripple.cancel();}
   });
  }
  boolean frame(Bitmap b,float left,float top,float width,float height,float sceneW,float sceneH,float tint){
   if(Build.VERSION.SDK_INT<33||failed||width<=0||height<=0||sceneW<=0||sceneH<=0)return false;
   try{
    if(shader==null){shader=new RuntimeShader(AGSL);paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);paint.setShader(shader);drawable=new LensDrawable();}
    BitmapShader input=new BitmapShader(b,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
    Matrix m=new Matrix();m.setScale(sceneW/b.getWidth(),sceneH/b.getHeight());m.postTranslate(-left,-top);input.setLocalMatrix(m);
    shader.setInputShader("scene",input);
    shader.setFloatUniform("extent",width,height);shader.setFloatUniform("corner",Math.min(radiusDp*density,Math.min(width,height)/2f));
    shader.setFloatUniform("depth",Math.min(depthDp*density,Math.min(width,height)*.38f));shader.setFloatUniform("density",density);
    shader.setFloatUniform("softness",blurDp);shader.setFloatUniform("tint",tint);
    uniforms();view.clearColorFilter();if(view.getDrawable()!=drawable)view.setImageDrawable(drawable);drawable.invalidateSelf();view.invalidate();
    if(!logged){logged=true;Log.i("DynamicGlass","RuntimeShader lens active "+(int)width+"x"+(int)height);}
    return true;
   }catch(Throwable t){fail(t);return false;}
  }
  void uniforms(){if(shader==null)return;shader.setFloatUniform("touch",touchX,touchY);shader.setFloatUniform("wave",wave);shader.setFloatUniform("amount",amount);}
  void fail(Throwable t){if(!failed)Log.w("DynamicGlass","Optical renderer fallback",t);failed=true;shader=null;paint=null;}
  void pulse(float x,float y){
   if(shader==null||failed||!ValueAnimator.areAnimatorsEnabled()||!view.isAttachedToWindow())return;
   if(ripple!=null)ripple.cancel();
   touchX=Math.max(0,Math.min(view.getWidth(),x));touchY=Math.max(0,Math.min(view.getHeight(),y));amount=1;
   ripple=ValueAnimator.ofFloat(0,1);ripple.setDuration(480);ripple.setInterpolator(a->a);
   ripple.addUpdateListener(a->{wave=(float)a.getAnimatedValue();try{uniforms();view.invalidate();}catch(Throwable t){fail(t);}});
   ripple.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator a){wave=1;amount=0;try{uniforms();view.invalidate();}catch(Throwable t){fail(t);}}});ripple.start();
  }
  private final class LensDrawable extends Drawable {
   @Override public void draw(Canvas c){if(paint==null)return;Rect b=getBounds();if(!c.isHardwareAccelerated()){return;}
    try{c.drawRect(b,paint);}catch(Throwable t){fail(t);view.post(()->view.invalidate());}}
   @Override public void setAlpha(int a){}
   @Override public void setColorFilter(ColorFilter f){}
   @Override public int getOpacity(){return PixelFormat.OPAQUE;}
  }
 }
 static Interpolator spring(){return t->{if(t<=0||t>=1)return t;double u=1-Math.exp(-7.4*t)*(Math.cos(11*t)+(7.4/11)*Math.sin(11*t));return (float)Math.max(0,Math.min(1.075,u));};}
}

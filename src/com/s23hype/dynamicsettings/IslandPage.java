package com.s23hype.dynamicsettings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;

public final class IslandPage {
 private final Context c;
 private final Runnable back;
 private final SharedPreferences prefs;
 final boolean dark;
 final int bg, surface, primary, secondary, accent, line, off;
 private boolean always;
 private ModeTile classic, active;
 private Phone classicPhone, activePhone;
 private TextView classicCaption, activeCaption;
 private IslandSwitch toggle;
 private View previewCard;
 private ValueAnimator modeBlur;
 private int blurStep=-1;
 private final android.graphics.RenderEffect[] modeEffects=new android.graphics.RenderEffect[13];
 IslandPage(Context context,Runnable exit){
  c=context; back=exit;
  dark=(c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff000000:0xfff2f2f7;
  surface=dark?0xff191919:0xffffffff;
  primary=dark?0xfffafafa:0xff191919;
  secondary=dark?0xffa5a5aa:0xff68686e;
  accent=dark?0xff6296ff:0xff2869e6;
  line=dark?0xff343437:0xffdedee4;
  off=dark?0xff626269:0xffb5b5bf;
  prefs=c.getSharedPreferences("dynamic_island_ui",0);
  always=prefs.getBoolean("always_on",false);
 }
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String s,float size,int color){TextView v=new TextView(c);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);v.setIncludeFontPadding(false);return v;}
 GradientDrawable rounded(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
 RippleDrawable ripple(int color,int radius){return new RippleDrawable(ColorStateList.valueOf(dark?0x26ffffff:0x15000000),rounded(color,radius),rounded(0xffffffff,radius));}
 LinearLayout column(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 void space(LinearLayout l,int h){l.addView(new View(c),new LinearLayout.LayoutParams(1,dp(h)));}
 private View backButton(){
  View arrow=new View(c){
   final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   @Override protected void onDraw(Canvas cv){super.onDraw(cv);p.setColor(primary);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);float x=getWidth()/2f,y=getHeight()/2f;Path a=new Path();a.moveTo(x+dp(3.5f),y-dp(7));a.lineTo(x-dp(3.5f),y);a.lineTo(x+dp(3.5f),y+dp(7));cv.drawPath(a,p);}
  };
  arrow.setContentDescription("Navigate up");arrow.setBackground(ripple(Color.TRANSPARENT,24));arrow.setOnClickListener(v->back.run());arrow.setFocusable(true);return arrow;
 }
 private LinearLayout toolbar(TextView label){
  LinearLayout bar=new LinearLayout(c);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),0,dp(16),0);bar.setBackgroundColor(bg);
  bar.addView(backButton(),new LinearLayout.LayoutParams(dp(48),dp(48)));
  if(label!=null)bar.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  return bar;
 }
 private void divider(LinearLayout parent,int left){
  View rule=new View(c);rule.setBackgroundColor(line);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,Math.max(1,dp(.5f)));p.setMarginStart(dp(left));p.setMarginEnd(dp(18));parent.addView(rule,p);
 }
 View view(){
  FrameLayout base=new FrameLayout(c);base.setBackgroundColor(bg);
  ScrollView scroll=new ScrollView(c);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);scroll.setClipToPadding(false);base.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout body=column();body.setPadding(0,0,0,dp(30));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  TextView title=text("Dynamic Island",34,primary);title.setGravity(Gravity.CENTER);title.setTypeface(title.getTypeface(),Typeface.BOLD);title.setPadding(dp(24),dp(12),dp(24),0);body.addView(title,new LinearLayout.LayoutParams(-1,dp(118)));
  body.addView(toolbar(null),new LinearLayout.LayoutParams(-1,dp(52)));
  LinearLayout inner=column();inner.setPadding(dp(12),0,dp(12),0);body.addView(inner,new LinearLayout.LayoutParams(-1,-2));

  LinearLayout card=column();previewCard=card;card.setBackground(rounded(surface,24));card.setPadding(dp(18),dp(22),dp(18),dp(16));inner.addView(card,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout modes=new LinearLayout(c);modes.setGravity(Gravity.CENTER);card.addView(modes,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout l=column(),r=column();l.setGravity(Gravity.CENTER);r.setGravity(Gravity.CENTER);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginEnd(dp(8));modes.addView(l,lp);
  lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(dp(8));modes.addView(r,lp);
  classicPhone=new Phone(false);activePhone=new Phone(true);
  l.addView(classicPhone,new LinearLayout.LayoutParams(-1,dp(186)));r.addView(activePhone,new LinearLayout.LayoutParams(-1,dp(186)));
  classicCaption=text("Classic",14,accent);activeCaption=text("Always-On",14,accent);
  classicCaption.setGravity(Gravity.CENTER);activeCaption.setGravity(Gravity.CENTER);
  l.addView(classicCaption,new LinearLayout.LayoutParams(-1,dp(30)));r.addView(activeCaption,new LinearLayout.LayoutParams(-1,dp(30)));
  l.setBackground(ripple(Color.TRANSPARENT,18));r.setBackground(ripple(Color.TRANSPARENT,18));l.setOnClickListener(v->choose(false));r.setOnClickListener(v->choose(true));
  l.setContentDescription("Classic preview");r.setContentDescription("Always-On preview");
  space(inner,14);
  TextView section=text("Choose how Dynamic Island appears.",14,primary);section.setPadding(dp(8),0,dp(8),0);inner.addView(section,new LinearLayout.LayoutParams(-1,-2));space(inner,10);

  LinearLayout choices=column();choices.setBackground(rounded(surface,24));choices.setClipToOutline(true);inner.addView(choices,new LinearLayout.LayoutParams(-1,-2));
  classic=new ModeTile(false,"Classic","Only appears for active events.");
  active=new ModeTile(true,"Always-On","Stays visible even when inactive.");
  choices.addView(classic,new LinearLayout.LayoutParams(-1,-2));divider(choices,58);choices.addView(active,new LinearLayout.LayoutParams(-1,-2));
  space(inner,16);
  LinearLayout switchRow=new LinearLayout(c);switchRow.setGravity(Gravity.CENTER_VERTICAL);switchRow.setPadding(dp(20),0,dp(18),0);switchRow.setBackground(ripple(surface,24));inner.addView(switchRow,new LinearLayout.LayoutParams(-1,dp(62)));
  TextView label=text("Always-On",17,primary);switchRow.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  toggle=new IslandSwitch();switchRow.addView(toggle,new LinearLayout.LayoutParams(dp(54),dp(48)));switchRow.setOnClickListener(v->choose(!always));
  space(inner,10);
  TextView desc=text("Keep the island visible when there are no active events.",13,secondary);desc.setPadding(dp(18),0,dp(18),0);desc.setLineSpacing(dp(2),1);inner.addView(desc,new LinearLayout.LayoutParams(-1,-2));

  TextView compact=text("Dynamic Island",20,primary);compact.setTypeface(compact.getTypeface(),Typeface.BOLD);
  LinearLayout top=toolbar(compact);top.setVisibility(View.INVISIBLE);top.setAlpha(0);
  base.addView(top,new FrameLayout.LayoutParams(-1,dp(52),Gravity.TOP));
  scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->{
   float fraction=Math.max(0f,Math.min(1f,(y-dp(78))/(float)dp(40)));
   top.setVisibility(fraction>0?View.VISIBLE:View.INVISIBLE);top.setAlpha(fraction);
  });
  scroll.addOnLayoutChangeListener((v,a,b,d,e,oa,ob,od,oe)->{
   if(e-b>0){int min=e-b+dp(118);if(body.getMinimumHeight()!=min)body.setMinimumHeight(min);}
  });
  base.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(View v){}
   @Override public void onViewDetachedFromWindow(View v){if(modeBlur!=null)modeBlur.cancel();clearModeBlur();}
  });
  refresh(false);return base;
 }
 private void choose(boolean value){if(always==value)return;always=value;prefs.edit().putBoolean("always_on",value).apply();refresh(true);}
 private void refresh(boolean animate){
  classic.update(!always);active.update(always);toggle.sync(animate);
  classicCaption.setTextColor(!always?accent:secondary);activeCaption.setTextColor(always?accent:secondary);
  classicPhone.selected=!always;activePhone.selected=always;classicPhone.invalidate();activePhone.invalidate();
  if(animate){Phone p=always?activePhone:classicPhone;p.pulse();animateModeBlur();}
 }
 private void animateModeBlur(){
  if(previewCard==null||!ValueAnimator.areAnimatorsEnabled())return;
  if(modeBlur!=null)modeBlur.cancel();
  final boolean gpu=android.os.Build.VERSION.SDK_INT>=31&&previewCard.isHardwareAccelerated();
  if(gpu){try{
   for(int i=1;i<modeEffects.length;i++)if(modeEffects[i]==null){float radius=dp(17)*i/12f;modeEffects[i]=android.graphics.RenderEffect.createBlurEffect(radius,radius,android.graphics.Shader.TileMode.CLAMP);}
  }catch(Throwable t){clearModeBlur();return;}}
  modeBlur=ValueAnimator.ofFloat(0f,1f);modeBlur.setDuration(380);
  modeBlur.setInterpolator(new android.view.animation.LinearInterpolator());
  modeBlur.addUpdateListener(a->{
   float t=(float)a.getAnimatedValue();
   float peak=t<.28f?t/.28f:1f-(t-.28f)/.72f;
   peak=Math.max(0f,Math.min(1f,peak));peak=peak*peak*(3-2*peak);
   if(gpu){
    int step=Math.round(peak*12);
    if(step!=blurStep){try{previewCard.setRenderEffect(modeEffects[step]);blurStep=step;}catch(Throwable ignored){}}
   }
   previewCard.setAlpha(1f-.13f*peak);previewCard.setScaleX(1f-.012f*peak);previewCard.setScaleY(1f-.012f*peak);
  });
  modeBlur.addListener(new android.animation.AnimatorListenerAdapter(){
   @Override public void onAnimationEnd(android.animation.Animator a){clearModeBlur();}
  });
  modeBlur.start();
 }
 private void clearModeBlur(){
  if(previewCard==null)return;
  if(android.os.Build.VERSION.SDK_INT>=31){try{previewCard.setRenderEffect(null);}catch(Throwable ignored){}}
  blurStep=0;previewCard.setAlpha(1);previewCard.setScaleX(1);previewCard.setScaleY(1);
 }
 private final class ModeTile extends LinearLayout {
  final boolean pill;final TextView label;final Marker marker;
  ModeTile(boolean pill,String name,String detail){
   super(c);this.pill=pill;setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);setMinimumHeight(dp(78));setPadding(dp(19),dp(14),dp(18),dp(14));setBackground(ripple(Color.TRANSPARENT,0));
   marker=new Marker();addView(marker,new LinearLayout.LayoutParams(dp(25),dp(25)));
   LinearLayout labels=column();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(dp(13));addView(labels,lp);
   label=text(name,17,primary);label.setTypeface(label.getTypeface(),Typeface.BOLD);labels.addView(label,new LinearLayout.LayoutParams(-1,-2));
   space(labels,4);TextView sub=text(detail,13,secondary);sub.setLineSpacing(dp(1),1);labels.addView(sub,new LinearLayout.LayoutParams(-1,-2));
   setContentDescription(name+". "+detail);setFocusable(true);setOnClickListener(v->choose(pill));
  }
  void update(boolean selected){setSelected(selected);marker.invalidate();}
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.RadioButton");i.setCheckable(true);i.setChecked(isSelected());}
  final class Marker extends View {
   final Paint p=new Paint(3);Marker(){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
   @Override protected void onDraw(Canvas cv){float x=getWidth()/2f,y=getHeight()/2f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));p.setColor(ModeTile.this.isSelected()?accent:off);cv.drawCircle(x,y,dp(9),p);if(ModeTile.this.isSelected()){p.setStyle(Paint.Style.FILL);cv.drawCircle(x,y,dp(5),p);}}
  }
 }
 private final class IslandSwitch extends View {
  final Paint p=new Paint(3);float progress=always?1:0;ValueAnimator anim;
  IslandSwitch(){super(c);setContentDescription("Always-On");setFocusable(true);setClickable(true);setOnClickListener(v->choose(!always));}
  void sync(boolean animate){if(anim!=null)anim.cancel();float end=always?1:0;if(!animate||!ValueAnimator.areAnimatorsEnabled()||Math.abs(progress-end)<.001f){progress=end;invalidate();return;}anim=ValueAnimator.ofFloat(progress,end);anim.setDuration(210);anim.setInterpolator(new DecelerateInterpolator());anim.addUpdateListener(a->{progress=(float)a.getAnimatedValue();invalidate();});anim.start();sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);}
  int blend(int a,int b,float f){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*f),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*f),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  @Override protected void onDraw(Canvas cv){super.onDraw(cv);float w=dp(48),h=dp(26),x=(getWidth()-w)/2,y=(getHeight()-h)/2,r=h/2;
   p.setColor(blend(off,accent,progress));cv.drawRoundRect(new RectF(x,y,x+w,y+h),r,r,p);
   float thumb=dp(10),cx=x+r+(w-h)*progress;p.setColor(0xffffffff);cv.drawCircle(cx,y+r,thumb,p);
  }
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.Switch");i.setCheckable(true);i.setChecked(always);}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class Phone extends View {
  final Paint p=new Paint(3);final boolean pill;boolean selected;float pulse=0f;ValueAnimator animation;
  Phone(boolean pill){super(c);this.pill=pill;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void pulse(){if(!ValueAnimator.areAnimatorsEnabled())return;if(animation!=null)animation.cancel();animation=ValueAnimator.ofFloat(0,1,0);animation.setDuration(540);animation.setInterpolator(new android.view.animation.PathInterpolator(.2f,0,.2f,1));animation.addUpdateListener(a->{pulse=(float)a.getAnimatedValue();invalidate();});animation.start();}
  @Override protected void onDetachedFromWindow(){if(animation!=null)animation.cancel();super.onDetachedFromWindow();}
  void color(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);}
  void shape(Canvas cv,int color,float l,float t,float r,float b,float rad){color(color);cv.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
  void label(Canvas cv,String s,float x,float y,float size,int color){color(color);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setTextSize(size);cv.drawText(s,x,y,p);}
  @Override protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight(),s=Math.min((w-dp(8))/100f,(h-dp(4))/192f);if(s<=0)return;cv.save();cv.translate((w-100*s)/2,(h-192*s)/2);cv.scale(s,s);
   shape(cv,dark?0xff5c5f65:0xffa6a9b1,0,0,100,192,15);
   shape(cv,0xff101114,1,1,99,191,14);
   RectF screen=new RectF(3.5f,3.5f,96.5f,188.5f);Path clip=new Path();clip.addRoundRect(screen,11,11,Path.Direction.CW);cv.save();cv.clipPath(clip);
   p.setShader(new LinearGradient(0,0,100,190,dark?new int[]{0xff20273d,0xff536780,0xff1b243a}:new int[]{0xffb8c9ee,0xffe7e9f2,0xff8ba3ce},null,Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);cv.drawRect(screen,p);p.setShader(null);
   Path curve=new Path();curve.moveTo(-10,136);curve.cubicTo(18,91,76,74,113,24);curve.lineTo(110,200);curve.lineTo(-10,200);curve.close();
   p.setShader(new LinearGradient(0,55,100,190,dark?new int[]{0xff8b9eb8,0xff34425c,0xff151e31}:new int[]{0xffeff4ff,0xff9eafd8,0xff607bad},null,Shader.TileMode.CLAMP));cv.drawPath(curve,p);p.setShader(null);
   int ink=dark?0xfff3f6ff:0xff202b44,glass=dark?0x88313b53:0xaaffffff;
   label(cv,"9:41",9,13,5.5f,ink);for(int k=0;k<3;k++)shape(cv,ink,77+k*2,13-k*1.5f,78.2f+k*2,13.5f,.5f);shape(cv,ink,85,9,92,13,1.2f);
   label(cv,"9:41",11,41,17,ink);label(cv,"Monday, 29",12,51,6,ink);
   shape(cv,glass,10,62,90,94,9);label(cv,"22°",17,75,11,ink);label(cv,"Partly cloudy",17,85,5.5f,ink);
   color(dark?0xffaebed9:0xff6d84b6);cv.drawCircle(77,74,6,p);shape(cv,dark?0xffc1cde4:0xff899fc8,70,76,85,81,2.5f);
   int[] colors={0xff3977e8,0xff54b98a,0xff8366cc,0xffe58e4f};
   for(int j=0;j<2;j++)for(int k=0;k<4;k++){float x=12+k*20,y=111+j*22;shape(cv,glass,x-1,y-1,x+15,y+15,5);shape(cv,colors[(k+j)%4],x+2,y+2,x+12,y+12,3);color(0xcfffffff);cv.drawCircle(x+7,y+7,2,p);}
   shape(cv,glass,8,160,92,181,9);for(int k=0;k<4;k++){float x=13+k*20;shape(cv,colors[k],x,164,x+13,177,4);color(0xdfffffff);cv.drawCircle(x+6.5f,170.5f,2.3f,p);}
   if(pill||pulse>.01f){float half=(pill?15:3.1f)+pulse*12;shape(cv,0xff08090b,50-half,7,50+half,16,4.5f);color(0xff202b3d);cv.drawCircle(50+half-4,11.5f,1.65f,p);if(pulse>.25f){color(0xff8ed4aa);cv.drawCircle(50-half+4,11.5f,1.2f,p);}}
   else{color(0xff08090b);cv.drawCircle(50,11.5f,3.1f,p);color(0xff1c293c);cv.drawCircle(50,11.5f,1.2f,p);}
   shape(cv,ink,36,184,64,185.5f,1);
   cv.restore();cv.restore();
  }
 }
}

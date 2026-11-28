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
 private IslandSwitch toggle;
 IslandPage(Context context,Runnable exit){
  c=context; back=exit;
  dark=(c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff000000:0xfff2f2f7;
  surface=dark?0xff171717:0xffffffff;
  primary=dark?0xfffafafa:0xff191919;
  secondary=dark?0xffa5a5aa:0xff68686e;
  accent=dark?0xff5793ff:0xff2869e6;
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
 View view(){
  LinearLayout base=column();base.setBackgroundColor(bg);
  LinearLayout toolbar=new LinearLayout(c);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(dp(12),0,dp(12),0);
  base.addView(toolbar,new LinearLayout.LayoutParams(-1,dp(54)));
  View arrow=new View(c){
   final Paint p=new Paint(3);
   @Override protected void onDraw(Canvas cv){super.onDraw(cv);p.setColor(primary);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);float x=getWidth()/2f,y=getHeight()/2f;Path a=new Path();a.moveTo(x+dp(4),y-dp(8));a.lineTo(x-dp(4),y);a.lineTo(x+dp(4),y+dp(8));cv.drawPath(a,p);}
  };
  arrow.setContentDescription("Back");arrow.setBackground(ripple(0x00000000,24));arrow.setOnClickListener(v->back.run());toolbar.addView(arrow,new LinearLayout.LayoutParams(dp(48),dp(48)));
  TextView compact=text("Dynamic Island",20,primary);compact.setTypeface(null,Typeface.BOLD);compact.setAlpha(0);toolbar.addView(compact,new LinearLayout.LayoutParams(0,-1,1));
  ScrollView scroll=new ScrollView(c);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);base.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout body=column();body.setPadding(dp(16),0,dp(16),dp(30));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  TextView title=text("Dynamic Island",32,primary);title.setPadding(dp(8),0,dp(8),0);title.setGravity(Gravity.BOTTOM);body.addView(title,new LinearLayout.LayoutParams(-1,dp(76)));
  space(body,28);
  LinearLayout card=column();card.setBackground(rounded(surface,28));card.setPadding(dp(14),dp(22),dp(14),dp(20));body.addView(card,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout modes=new LinearLayout(c);modes.setGravity(Gravity.CENTER);
  card.addView(modes,new LinearLayout.LayoutParams(-1,-2));
  classic=new ModeTile(false,"Classic");active=new ModeTile(true,"Always-On");
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginEnd(dp(8));modes.addView(classic,lp);
  lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(dp(8));modes.addView(active,lp);
  space(card,18);
  TextView info=text("Choose how Dynamic Island appears when inactive.",13,secondary);info.setGravity(Gravity.CENTER);info.setPadding(dp(10),0,dp(10),0);card.addView(info,new LinearLayout.LayoutParams(-1,-2));
  space(body,16);
  LinearLayout switchRow=new LinearLayout(c);switchRow.setGravity(Gravity.CENTER_VERTICAL);switchRow.setPadding(dp(20),0,dp(20),0);switchRow.setBackground(ripple(surface,26));body.addView(switchRow,new LinearLayout.LayoutParams(-1,dp(72)));
  TextView label=text("Always-On",17,primary);switchRow.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  toggle=new IslandSwitch();switchRow.addView(toggle,new LinearLayout.LayoutParams(dp(52),dp(48)));switchRow.setOnClickListener(v->choose(!always));
  space(body,12);
  TextView desc=text("Keep Dynamic Island visible even when there are no active notifications.",13,secondary);desc.setPadding(dp(16),0,dp(16),0);desc.setLineSpacing(dp(3),1);body.addView(desc,new LinearLayout.LayoutParams(-1,-2));
  scroll.setOnScrollChangeListener((v,x,y,oldX,oldY)->compact.setAlpha(Math.min(1f,Math.max(0f,(y-dp(20))/(float)dp(48)))));
  refresh(false);return base;
 }
 private void choose(boolean value){if(always==value)return;always=value;prefs.edit().putBoolean("always_on",value).apply();refresh(true);}
 private void refresh(boolean animate){classic.update(!always,animate);active.update(always,animate);toggle.sync(animate);}
 private final class ModeTile extends LinearLayout {
  final boolean pill;final TextView label;final Phone phone;final Marker marker;
  ModeTile(boolean pill,String name){
   super(c);this.pill=pill;setOrientation(VERTICAL);setGravity(Gravity.CENTER);setPadding(dp(7),dp(10),dp(7),dp(10));setBackground(ripple(0x00000000,22));
   phone=new Phone(pill);addView(phone,new LinearLayout.LayoutParams(-1,dp(218)));
   label=text(name,15,primary);label.setGravity(Gravity.CENTER);label.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
   addView(label,new LinearLayout.LayoutParams(-1,dp(38)));
   marker=new Marker();addView(marker,new LinearLayout.LayoutParams(dp(24),dp(24)));
   setContentDescription(name+" mode");setFocusable(true);setOnClickListener(v->choose(pill));
  }
  void update(boolean selected,boolean animate){setSelected(selected);label.setTextColor(selected?accent:primary);marker.invalidate();phone.selected=selected;phone.invalidate();if(selected&&animate){phone.animate().cancel();phone.setScaleX(.965f);phone.setScaleY(.965f);phone.animate().scaleX(1).scaleY(1).setDuration(220).setInterpolator(new DecelerateInterpolator()).start();}}
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.RadioButton");i.setCheckable(true);i.setChecked(isSelected());}
  final class Marker extends View {
   final Paint p=new Paint(3);Marker(){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
   @Override protected void onDraw(Canvas cv){float x=getWidth()/2f,y=getHeight()/2f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));p.setColor(ModeTile.this.isSelected()?accent:off);cv.drawCircle(x,y,dp(9),p);if(ModeTile.this.isSelected()){p.setStyle(Paint.Style.FILL);cv.drawCircle(x,y,dp(5),p);}}
  }
 }
 private final class IslandSwitch extends View {
  final Paint p=new Paint(3);float progress=always?1:0;ValueAnimator anim;
  IslandSwitch(){super(c);setContentDescription("Always-On");setFocusable(true);setClickable(true);setOnClickListener(v->choose(!always));}
  void sync(boolean animate){if(anim!=null)anim.cancel();float end=always?1:0;if(!animate||Math.abs(progress-end)<.001f){progress=end;invalidate();return;}anim=ValueAnimator.ofFloat(progress,end);anim.setDuration(210);anim.setInterpolator(new DecelerateInterpolator());anim.addUpdateListener(a->{progress=(float)a.getAnimatedValue();invalidate();});anim.start();sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);}
  int blend(int a,int b,float f){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*f),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*f),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  @Override protected void onDraw(Canvas cv){super.onDraw(cv);float w=dp(48),h=dp(26),x=(getWidth()-w)/2,y=(getHeight()-h)/2,r=h/2;
   p.setColor(blend(off,accent,progress));cv.drawRoundRect(new RectF(x,y,x+w,y+h),r,r,p);
   float thumb=dp(10),cx=x+r+(w-h)*progress;p.setColor(0xffffffff);cv.drawCircle(cx,y+r,thumb,p);
  }
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.Switch");i.setCheckable(true);i.setChecked(always);}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class Phone extends View {
  final Paint p=new Paint(3);final boolean pill;boolean selected;
  Phone(boolean pill){super(c);this.pill=pill;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void color(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);}
  void shape(Canvas cv,int color,float l,float t,float r,float b,float rad){color(color);cv.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
  @Override protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight(),s=Math.min((w-dp(6))/110f,(h-dp(6))/218f);if(s<=0)return;cv.save();cv.translate((w-110*s)/2,(h-218*s)/2);cv.scale(s,s);
   shape(cv,dark?0xff38383c:0xffd9d9df,0,0,110,218,19);
   shape(cv,0xff111217,1,1,109,217,18);
   RectF screen=new RectF(4,4,106,214);Path clip=new Path();clip.addRoundRect(screen,15,15,Path.Direction.CW);cv.save();cv.clipPath(clip);
   p.setShader(new LinearGradient(8,5,101,214,new int[]{0xff102e50,0xff275b8b,0xff89c2d1},new float[]{0,.47f,1},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);cv.drawRect(screen,p);p.setShader(null);
   Path wave=new Path();wave.moveTo(-20,140);wave.cubicTo(15,50,74,68,130,12);wave.lineTo(130,218);wave.lineTo(-20,218);wave.close();
   p.setShader(new LinearGradient(6,55,110,200,new int[]{0xffc6edee,0xff418bad,0xff123858},null,Shader.TileMode.CLAMP));cv.drawPath(wave,p);p.setShader(null);
   Path wave2=new Path();wave2.moveTo(-10,198);wave2.cubicTo(25,110,67,151,120,66);wave2.lineTo(120,218);wave2.lineTo(-10,218);wave2.close();
   p.setShader(new LinearGradient(0,108,110,217,new int[]{0xffa8d8e6,0xff497fa9,0xff172d50},null,Shader.TileMode.CLAMP));cv.drawPath(wave2,p);p.setShader(null);
   color(0xeaffffff);p.setTextSize(6.5f);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));cv.drawText("9:41",12,16,p);
   for(int k=0;k<3;k++)shape(cv,0xeaffffff,81+k*2.3f,16-k*2,82.5f+k*2.3f,16.5f,0.6f);
   shape(cv,0xeaffffff,91,11,99,16,1.5f);shape(cv,0xeaffffff,100,12.5f,101,14.5f,.5f);
   if(pill){shape(cv,0xff050609,38,8,72,18,5);color(0xff121e30);cv.drawCircle(66,13,2,p);}else{color(0xff050609);cv.drawCircle(55,13,3.3f,p);color(0xff1a283b);cv.drawCircle(55,13,1.3f,p);}
   shape(cv,0xbfffffff,38,207,72,209.5f,2);
   cv.restore();if(selected){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(accent);cv.drawRoundRect(new RectF(-1,-1,111,219),20,20,p);p.setStyle(Paint.Style.FILL);}
   cv.restore();
  }
 }
}
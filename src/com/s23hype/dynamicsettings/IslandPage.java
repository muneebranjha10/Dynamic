package com.s23hype.dynamicsettings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.*;

public final class IslandPage {
 private final Context c;private final Runnable back;private final SharedPreferences prefs;
 final boolean dark;final int bg,surface,primary,secondary,accent;
 private boolean always;private Phone classic,active;private GlassRail rail;private IslandSwitch toggle;
 private View previews;private ValueAnimator blur;private int blurStep=-1;
 private final Object[] effects=new Object[9];
 IslandPage(Context context,Runnable exit){
  c=context;back=exit;dark=(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff000000:0xfff2f2f7;surface=dark?0xff191919:0xffffffff;
  primary=dark?0xfffafafa:0xff171719;secondary=dark?0xffa7a7af:0xff68686e;accent=dark?0xff6ba7ff:0xff2869e6;
  prefs=c.getSharedPreferences("dynamic_island_ui",0);always=prefs.getBoolean("always_on",false);
 }
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String s,float size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);return t;}
 GradientDrawable round(int color,float r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 GradientDrawable gradient(int[] colors,float radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,colors);g.setCornerRadius(dp(radius));return g;}
 RippleDrawable ripple(int color,float radius){return new RippleDrawable(ColorStateList.valueOf(dark?0x22ffffff:0x19000000),round(color,radius),round(0xffffffff,radius));}
 LinearLayout column(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 void space(LinearLayout l,int h){l.addView(new View(c),new LinearLayout.LayoutParams(1,dp(h)));}
 private View backButton(){
  View v=new View(c){
   final Paint p=new Paint(3);
   @Override protected void onDraw(Canvas cv){p.setColor(primary);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    float x=getWidth()/2f,y=getHeight()/2f;Path q=new Path();q.moveTo(x+dp(4),y-dp(7));q.lineTo(x-dp(4),y);q.lineTo(x+dp(4),y+dp(7));cv.drawPath(q,p);}
  };v.setBackground(ripple(Color.TRANSPARENT,24));v.setContentDescription("Navigate up");v.setFocusable(true);v.setOnClickListener(a->back.run());return v;
 }
 private LinearLayout toolbar(TextView label){
  LinearLayout bar=new LinearLayout(c);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),0,dp(16),0);bar.setBackgroundColor(bg);
  bar.addView(backButton(),new LinearLayout.LayoutParams(dp(48),dp(48)));if(label!=null)bar.addView(label,new LinearLayout.LayoutParams(0,-1,1));return bar;
 }
 View view(){
  FrameLayout base=new FrameLayout(c);base.setBackgroundColor(bg);
  ScrollView scroll=new ScrollView(c);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);base.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout body=column();body.setPadding(0,0,0,dp(26));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  TextView title=text("Dynamic Island",31,primary);title.setGravity(Gravity.CENTER);title.setTypeface(title.getTypeface(),Typeface.BOLD);body.addView(title,new LinearLayout.LayoutParams(-1,dp(96)));
  body.addView(toolbar(null),new LinearLayout.LayoutParams(-1,dp(50)));
  LinearLayout inner=column();inner.setPadding(dp(14),0,dp(14),0);body.addView(inner,new LinearLayout.LayoutParams(-1,-2));

  // The video sits behind the clean silhouettes and glass mode selector.
  FrameLayout hero=new FrameLayout(c);hero.setBackground(round(0xff080b16,28));hero.setClipToOutline(true);inner.addView(hero,new LinearLayout.LayoutParams(-1,dp(356)));
  LiveAnime anime=new LiveAnime(c);hero.addView(anime,new FrameLayout.LayoutParams(-1,-1));
  View shade=new View(c);shade.setBackground(gradient(new int[]{0x00000000,0x20020918,0x98030715,0xd9050916},0));hero.addView(shade,new FrameLayout.LayoutParams(-1,-1));
  TextView credit=text("KusArt",10,0xc7ffffff);FrameLayout.LayoutParams creditLp=new FrameLayout.LayoutParams(-2,dp(20),Gravity.TOP|Gravity.END);creditLp.setMargins(0,dp(8),dp(12),0);hero.addView(credit,creditLp);
  LinearLayout controls=column();controls.setPadding(dp(18),0,dp(18),dp(14));FrameLayout.LayoutParams ctl=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);hero.addView(controls,ctl);
  LinearLayout phones=new LinearLayout(c);phones.setGravity(Gravity.CENTER);previews=phones;controls.addView(phones,new LinearLayout.LayoutParams(-1,dp(196)));
  classic=new Phone(false);active=new Phone(true);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMarginEnd(dp(12));phones.addView(classic,p);
  p=new LinearLayout.LayoutParams(0,-1,1);p.setMarginStart(dp(12));phones.addView(active,p);
  classic.setContentDescription("Classic preview");active.setContentDescription("Always-On preview");
  classic.setOnClickListener(v->choose(false));active.setOnClickListener(v->choose(true));classic.setFocusable(true);active.setFocusable(true);
  space(controls,9);
  rail=new GlassRail();controls.addView(rail,new LinearLayout.LayoutParams(-1,dp(52)));anime.bindGlass(rail.backdrop);
  space(inner,18);
  LinearLayout switchRow=new LinearLayout(c);switchRow.setGravity(Gravity.CENTER_VERTICAL);switchRow.setPadding(dp(21),0,dp(16),0);switchRow.setBackground(ripple(surface,26));inner.addView(switchRow,new LinearLayout.LayoutParams(-1,dp(70)));
  TextView label=text("Always-On",17,primary);switchRow.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  toggle=new IslandSwitch();switchRow.addView(toggle,new LinearLayout.LayoutParams(dp(56),dp(48)));switchRow.setOnClickListener(v->choose(!always));
  space(inner,12);TextView info=text("Keep the island visible when inactive.",13,secondary);info.setPadding(dp(16),0,dp(16),0);inner.addView(info,new LinearLayout.LayoutParams(-1,-2));

  TextView compact=text("Dynamic Island",20,primary);compact.setTypeface(compact.getTypeface(),Typeface.BOLD);
  LinearLayout top=toolbar(compact);top.setVisibility(View.INVISIBLE);top.setAlpha(0);base.addView(top,new FrameLayout.LayoutParams(-1,dp(50),Gravity.TOP));
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{float f=Math.max(0,Math.min(1,(y-dp(55))/(float)dp(40)));top.setVisibility(f>0?View.VISIBLE:View.INVISIBLE);top.setAlpha(f);});
  base.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(View v){}
   @Override public void onViewDetachedFromWindow(View v){if(blur!=null)blur.cancel();clearBlur();}
  });
  refresh(false);return base;
 }
 private void choose(boolean value){if(always==value)return;always=value;prefs.edit().putBoolean("always_on",value).apply();refresh(true);}
 private void refresh(boolean animate){
  classic.select(!always,animate);active.select(always,animate);rail.sync(animate);toggle.sync(animate);
  if(animate)modeBlur();
 }
 private void modeBlur(){
  if(!ValueAnimator.areAnimatorsEnabled()||previews==null)return;
  if(blur!=null)blur.cancel();
  final boolean gpu=Build.VERSION.SDK_INT>=31&&previews.isHardwareAccelerated();
  if(gpu)try{for(int i=1;i<effects.length;i++)if(effects[i]==null){float r=dp(11)*i/8f;effects[i]=RenderEffect.createBlurEffect(r,r,Shader.TileMode.CLAMP);}}catch(Throwable ignored){}
  blur=ValueAnimator.ofFloat(0,1);blur.setDuration(390);
  blur.addUpdateListener(a->{float t=(float)a.getAnimatedValue(),peak=(float)Math.sin(Math.PI*t);
   if(gpu){int step=Math.round(peak*8);if(step!=blurStep)try{previews.setRenderEffect((RenderEffect)effects[step]);blurStep=step;}catch(Throwable ignored){}}
   previews.setAlpha(1-.14f*peak);previews.setScaleX(1-.018f*peak);previews.setScaleY(1-.018f*peak);
  });
  blur.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator a){clearBlur();}});blur.start();
 }
 private void clearBlur(){if(previews==null)return;if(Build.VERSION.SDK_INT>=31)try{previews.setRenderEffect(null);}catch(Throwable ignored){}blurStep=0;previews.setAlpha(1);previews.setScaleX(1);previews.setScaleY(1);}

 private final class GlassRail extends FrameLayout {
  final ImageView backdrop;final View pill;final TextView left,right;float position=always?1f:0f;ValueAnimator anim;
  GlassRail(){
   super(c);setBackground(round(0x663b5477,26));setClipToOutline(true);
   backdrop=new ImageView(c);backdrop.setScaleType(ImageView.ScaleType.FIT_XY);backdrop.setAlpha(.76f);addView(backdrop,new FrameLayout.LayoutParams(-1,-1));
   View frost=new View(c);GradientDrawable frostBg=gradient(new int[]{0x655b779d,0x42304767,0x6012223c},26);frostBg.setStroke(dp(1),0x55d1e5ff);frost.setBackground(frostBg);addView(frost,new FrameLayout.LayoutParams(-1,-1));
   pill=new View(c);GradientDrawable highlight=gradient(new int[]{0x9ee1edff,0x6c95baff,0x4b517bd0},22);highlight.setStroke(dp(1),0xc2d6e9ff);pill.setBackground(highlight);addView(pill,new FrameLayout.LayoutParams(0,-1));
   LinearLayout labels=new LinearLayout(c);labels.setGravity(Gravity.CENTER_VERTICAL);addView(labels,new FrameLayout.LayoutParams(-1,-1));
   left=text("Classic",15,Color.WHITE);right=text("Always-On",15,Color.WHITE);
   left.setGravity(Gravity.CENTER);right.setGravity(Gravity.CENTER);left.setTypeface(left.getTypeface(),Typeface.BOLD);right.setTypeface(right.getTypeface(),Typeface.BOLD);
   labels.addView(left,new LinearLayout.LayoutParams(0,-1,1));labels.addView(right,new LinearLayout.LayoutParams(0,-1,1));
   left.setOnClickListener(v->choose(false));right.setOnClickListener(v->choose(true));
   left.setFocusable(true);right.setFocusable(true);
  }
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)pill.getLayoutParams();lp.width=Math.max(0,w/2-dp(8));lp.height=Math.max(0,h-dp(8));lp.topMargin=dp(4);lp.leftMargin=dp(4);pill.setLayoutParams(lp);place();}
  void place(){pill.setTranslationX(position*getWidth()/2f);}
  void sync(boolean animate){
   left.setSelected(!always);right.setSelected(always);left.setTextColor(always?0xffb6c7de:0xffffffff);right.setTextColor(always?0xffffffff:0xffb6c7de);
   if(anim!=null)anim.cancel();float end=always?1:0;
   if(!animate||!ValueAnimator.areAnimatorsEnabled()){position=end;place();return;}
   anim=ValueAnimator.ofFloat(position,end);anim.setDuration(390);anim.setInterpolator(new PathInterpolator(.18f,.8f,.22f,1));anim.addUpdateListener(a->{position=(float)a.getAnimatedValue();place();});anim.start();
  }
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class IslandSwitch extends View {
  final Paint p=new Paint(3);float state=always?1:0;ValueAnimator anim;
  IslandSwitch(){super(c);setContentDescription("Always-On");setClickable(true);setFocusable(true);setOnClickListener(v->choose(!always));}
  void sync(boolean animate){if(anim!=null)anim.cancel();float end=always?1:0;if(!animate||!ValueAnimator.areAnimatorsEnabled()){state=end;invalidate();return;}
   anim=ValueAnimator.ofFloat(state,end);anim.setDuration(245);anim.setInterpolator(new PathInterpolator(.2f,0,0,1));anim.addUpdateListener(a->{state=(float)a.getAnimatedValue();invalidate();});anim.start();}
  int mix(int a,int b,float f){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*f),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*f),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  @Override protected void onDraw(Canvas cv){float w=dp(48),h=dp(27),x=(getWidth()-w)/2,y=(getHeight()-h)/2;p.setColor(mix(dark?0xff595960:0xffb5b5be,accent,state));cv.drawRoundRect(new RectF(x,y,x+w,y+h),h/2,h/2,p);p.setColor(Color.WHITE);cv.drawCircle(x+h/2+(w-h)*state,y+h/2,dp(10.5f),p);}
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.Switch");i.setCheckable(true);i.setChecked(always);}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class Phone extends View {
  final Paint p=new Paint(3);final boolean pill;float selection=0;ValueAnimator anim;
  Phone(boolean pill){super(c);this.pill=pill;}
  void select(boolean selected,boolean animate){setSelected(selected);if(anim!=null)anim.cancel();float end=selected?1:0;
   if(!animate||!ValueAnimator.areAnimatorsEnabled()){selection=end;invalidate();return;}anim=ValueAnimator.ofFloat(selection,end);anim.setDuration(390);anim.setInterpolator(new PathInterpolator(.2f,0,.2f,1));anim.addUpdateListener(a->{selection=(float)a.getAnimatedValue();invalidate();});anim.start();}
  void fill(Canvas cv,int color,float l,float t,float r,float b,float rad){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);cv.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
  @Override protected void onDraw(Canvas cv){
   float scale=Math.min((getWidth()-dp(8))/104f,(getHeight()-dp(6))/192f);if(scale<=0)return;
   cv.save();cv.translate((getWidth()-104*scale)/2,(getHeight()-192*scale)/2);cv.scale(scale,scale);
   // Screenshot-inspired simple edge-to-edge phones. No status bar, clock, apps or navigation icons.
   fill(cv,0xff464c59,0,0,104,192,20);fill(cv,0xff080a10,1.5f,1.5f,102.5f,190.5f,18.5f);
   RectF screen=new RectF(3.5f,3.5f,100.5f,188.5f);
   p.setShader(new LinearGradient(0,0,15,192,new int[]{0xff4598e7,0xff326eae,0xff15385f},new float[]{0,.48f,1},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);cv.drawRoundRect(screen,16,16,p);p.setShader(null);
   p.setColor(Color.argb(Math.round(26+selection*38),216,237,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.8f);cv.drawRoundRect(new RectF(4,4,100,188),15.5f,15.5f,p);
   if(selection>.01f){p.setColor(Color.argb(Math.round(195*selection),127,191,255));p.setStrokeWidth(1.4f);cv.drawRoundRect(new RectF(.7f,.7f,103.3f,191.3f),19.3f,19.3f,p);}
   p.setStyle(Paint.Style.FILL);
   if(pill)fill(cv,0xff030508,34,12,70,23,5.5f);
   else{p.setColor(0xff030508);cv.drawCircle(52,15,3.2f,p);}
   cv.restore();
  }
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.RadioButton");i.setCheckable(true);i.setChecked(isSelected());}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
}

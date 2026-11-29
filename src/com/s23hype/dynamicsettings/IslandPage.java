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
 private View previews;private LiveAnime anime;private TextView themeLabel;private int selectionGeneration;private boolean picking;static final int PICK_THEME=0x6d23;private ValueAnimator blur;private int blurStep=-1;
 private final Object[] effects=new Object[9];
 IslandPage(Context context,Runnable exit){
  c=context;back=exit;dark=(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff000000:0xfff2f2f7;surface=dark?0xff191919:0xffffffff;
  primary=dark?0xfffafafa:0xff171719;secondary=dark?0xffa7a7af:0xff68686e;accent=dark?0xff6ba7ff:0xff2869e6;
  prefs=c.getSharedPreferences("dynamic_island_ui",0);always=prefs.getBoolean("always_on",false);
 }
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String s,float size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);t.setTypeface(Typeface.create(Typeface.create("sans-serif",Typeface.NORMAL),400,false));t.setShadowLayer(dp(1.5f),0,dp(1),0x65000000);return t;}
 GradientDrawable round(int color,float r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 GradientDrawable gradient(int[] colors,float radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,colors);g.setCornerRadius(dp(radius));return g;}
 RippleDrawable ripple(int color,float radius){return new RippleDrawable(ColorStateList.valueOf(dark?0x22ffffff:0x19000000),round(color,radius),round(0xffffffff,radius));}
 LinearLayout column(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 void space(LinearLayout l,int h){l.addView(new View(c),new LinearLayout.LayoutParams(1,dp(h)));}
 private View backButton(){
  View v=new View(c){
   final Paint p=new Paint(3);
   @Override protected void onDraw(Canvas cv){p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    float x=getWidth()/2f,y=getHeight()/2f;Path q=new Path();q.moveTo(x+dp(4),y-dp(7));q.lineTo(x-dp(4),y);q.lineTo(x+dp(4),y+dp(7));cv.drawPath(q,p);}
  };v.setBackground(ripple(0x21000000,24));v.setContentDescription("Navigate up");v.setFocusable(true);v.setOnClickListener(a->back.run());return v;
 }
 private LinearLayout toolbar(TextView label){
  LinearLayout bar=new LinearLayout(c);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),0,dp(16),0);bar.setBackgroundColor(Color.TRANSPARENT);
  bar.addView(backButton(),new LinearLayout.LayoutParams(dp(48),dp(48)));if(label!=null)bar.addView(label,new LinearLayout.LayoutParams(0,-1,1));return bar;
 }
 View view(){
  FrameLayout base=new FrameLayout(c);base.setBackgroundColor(bg);
  anime=new LiveAnime(c);base.addView(anime,new FrameLayout.LayoutParams(-1,-1));
  View shade=new View(c);shade.setBackground(gradient(new int[]{0x62000000,0x0d000000,0x18000000,0x44000000},0));base.addView(shade,new FrameLayout.LayoutParams(-1,-1));
  FrameLayout foreground=new FrameLayout(c);base.addView(foreground,new FrameLayout.LayoutParams(-1,-1));
  if(Build.VERSION.SDK_INT>=30){base.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets in=i.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());foreground.setPadding(in.left,in.top,in.right,in.bottom);return i;});base.requestApplyInsets();}
  ScrollView scroll=new ScrollView(c);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);foreground.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout body=column();body.setPadding(0,0,0,dp(26));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  final boolean landscape=c.getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;
  TextView title=text("Dynamic Island",landscape?21:27,Color.WHITE);title.setGravity(Gravity.CENTER);title.setTypeface(Typeface.create(Typeface.create("sans-serif",Typeface.NORMAL),500,false));
  title.setShadowLayer(dp(3),0,dp(1),0x99000000);
  FrameLayout heading=new FrameLayout(c);heading.setPadding(dp(18),0,dp(18),0);
  heading.addView(title,new FrameLayout.LayoutParams(-1,-1));
  FrameLayout.LayoutParams up=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.START|Gravity.CENTER_VERTICAL);
  heading.addView(backButton(),up);body.addView(heading,new LinearLayout.LayoutParams(-1,dp(landscape?52:76)));
  LinearLayout inner=new LinearLayout(c);inner.setOrientation(landscape?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);inner.setGravity(Gravity.CENTER_VERTICAL);
  inner.setPadding(dp(landscape?24:16),dp(landscape?4:20),dp(landscape?24:16),dp(12));body.addView(inner,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout controls=column(),settings=column();
  if(landscape){
   LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1.15f);l.setMarginEnd(dp(24));inner.addView(controls,l);inner.addView(settings,new LinearLayout.LayoutParams(0,-2,1f));
  }else{inner.addView(controls,new LinearLayout.LayoutParams(-1,-2));space(inner,22);inner.addView(settings,new LinearLayout.LayoutParams(-1,-2));}
  LinearLayout phones=new LinearLayout(c);phones.setGravity(Gravity.CENTER);previews=phones;
  int previewHeight=landscape?Math.max(96,Math.min(152,c.getResources().getConfiguration().screenHeightDp-138)):Math.max(244,Math.min(278,c.getResources().getConfiguration().screenHeightDp/3));
  controls.addView(phones,new LinearLayout.LayoutParams(-1,dp(previewHeight)));
  classic=new Phone(false);active=new Phone(true);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMarginEnd(dp(5));phones.addView(classic,lp);
  lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMarginStart(dp(5));phones.addView(active,lp);
  classic.setContentDescription("Classic preview");active.setContentDescription("Always-On preview");
  classic.setOnClickListener(v->choose(false));active.setOnClickListener(v->choose(true));classic.setFocusable(true);active.setFocusable(true);
  anime.bindGlass(classic.frost,22,2.2f,19);anime.bindGlass(active.frost,22,2.2f,19);
  touchGlass(classic,classic.frost);touchGlass(active,active.frost);
  space(controls,14);rail=new GlassRail();controls.addView(rail,new LinearLayout.LayoutParams(-1,dp(48)));anime.bindGlass(rail.backdrop,24,3.5f,13);anime.bindGlass(rail.pillGlass,20,1.6f,17);

  LinearLayout switchRow=new LinearLayout(c);switchRow.setGravity(Gravity.CENTER_VERTICAL);switchRow.setPadding(dp(18),dp(8),dp(15),dp(8));
  settings.addView(glassCard(switchRow,()->choose(!always)),new LinearLayout.LayoutParams(-1,dp(landscape?56:68)));
  LinearLayout switchTexts=column();switchTexts.setGravity(Gravity.CENTER_VERTICAL);switchRow.addView(switchTexts,new LinearLayout.LayoutParams(0,-1,1));
  TextView label=text("Always-On",16,Color.WHITE);switchTexts.addView(label);space(switchTexts,4);TextView info=text("Visible when inactive",12,0xffd9dfe8);switchTexts.addView(info);
  toggle=new IslandSwitch();switchRow.addView(toggle,new LinearLayout.LayoutParams(dp(58),dp(48)));anime.bindGlass(toggle.thumb,12,1.4f,8);touchGlass(toggle,toggle.thumb);
  space(settings,12);
  LinearLayout themeRow=new LinearLayout(c);themeRow.setGravity(Gravity.CENTER_VERTICAL);themeRow.setPadding(dp(18),dp(8),dp(16),dp(8));
  settings.addView(glassCard(themeRow,()->themeOptions()),new LinearLayout.LayoutParams(-1,dp(landscape?60:70)));
  LinearLayout themeTexts=column();themeTexts.setGravity(Gravity.CENTER_VERTICAL);themeRow.addView(themeTexts,new LinearLayout.LayoutParams(0,-1,1));
  themeTexts.addView(text("Background theme",16,Color.WHITE));space(themeTexts,4);themeLabel=text("Choose photo or video",12,0xffd9dfe8);themeTexts.addView(themeLabel);
  TextView next=text("›",24,Color.WHITE);themeRow.addView(next);
  space(settings,10);TextView limit=text("Videos up to 10 min",11,0xffe3e7ed);limit.setGravity(Gravity.CENTER);settings.addView(limit,new LinearLayout.LayoutParams(-1,dp(24)));
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->anime.refreshGlass());
  base.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(View v){}
   @Override public void onViewDetachedFromWindow(View v){if(blur!=null)blur.cancel();clearBlur();}
  });
  loadTheme();refresh(false);return base;
 }
 private void touchGlass(View control,ImageView surface){
  control.setOnTouchListener((v,event)->{if(event.getActionMasked()==MotionEvent.ACTION_DOWN)anime.pulseGlass(surface,v,event.getX(),event.getY());return false;});
 }
 private FrameLayout glassCard(View content,Runnable action){
  FrameLayout card=new FrameLayout(c);card.setBackground(round(0x14000000,24));card.setClipToOutline(true);
  ImageView sample=new ImageView(c);sample.setScaleType(ImageView.ScaleType.FIT_XY);card.addView(sample,new FrameLayout.LayoutParams(-1,-1));anime.bindGlass(sample,24,5,15);touchGlass(content,sample);
  View sheen=new View(c);GradientDrawable g=gradient(new int[]{0x0cffffff,0x16000000,0x28000000},24);g.setStroke(Math.max(1,dp(.5f)),0x36ffffff);sheen.setBackground(g);card.addView(sheen,new FrameLayout.LayoutParams(-1,-1));
  card.addView(content,new FrameLayout.LayoutParams(-1,-1));content.setOnClickListener(v->action.run());content.setForeground(ripple(Color.TRANSPARENT,24));return card;
 }
 private void loadTheme(){
  String uri=prefs.getString("background_uri","");String type=prefs.getString("background_type","");
  anime.setTheme(uri.isEmpty()?null:android.net.Uri.parse(uri),type);
  themeLabel.setText(uri.isEmpty()?"Default anime":("video".equals(type)?"Custom video":"Custom photo"));
 }
 private void themeOptions(){
  if(!(c instanceof android.app.Activity))return;
  new android.app.AlertDialog.Builder(c).setTitle("Background theme").setItems(new CharSequence[]{"Choose photo","Choose video","Restore default anime"},(d,which)->{
   if(which==2){selectionGeneration++;prefs.edit().remove("background_uri").remove("background_type").apply();loadTheme();return;}
   android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
   i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType(which==0?"image/*":"video/*");
   i.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION|android.content.Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
   try{picking=true;((android.app.Activity)c).startActivityForResult(i,PICK_THEME);}catch(Exception ex){picking=false;toast("Gallery is unavailable.");}
  }).show();
 }
 void result(int request,int result,android.content.Intent data){
  if(request!=PICK_THEME||!picking)return;picking=false;
  if(result!=android.app.Activity.RESULT_OK||data==null||data.getData()==null)return;
  final android.net.Uri uri=data.getData();if(!"content".equals(uri.getScheme())){toast("Choose a local gallery item.");return;}
  final int generation=++selectionGeneration;
  final android.content.ContentResolver resolver=c.getContentResolver();
  try{resolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception e){toast("This provider does not allow permanent access. Choose another item.");return;}
  themeLabel.setText("Checking media…");
  new Thread(()->{
   String kind=null,error=null;
   try{
    String mime=resolver.getType(uri);
    if(mime!=null&&mime.startsWith("image/")){
     android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(resolver,uri),(decoder,info,source)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();float s=Math.min(1f,128f/Math.max(w,h));decoder.setTargetSize(Math.max(1,(int)(w*s)),Math.max(1,(int)(h*s)));});
     kind="photo";
    }else if(mime!=null&&mime.startsWith("video/")){
     android.media.MediaMetadataRetriever mmr=new android.media.MediaMetadataRetriever();
     try{mmr.setDataSource(c,uri);String duration=mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
      String hasVideo=mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO);
      long ms=duration==null?-1:Long.parseLong(duration);
      if(ms>600000L)error="Video must be 10 minutes or shorter.";
      else if(ms<=0||!"yes".equals(hasVideo))error="Cannot read this video.";
      else kind="video";
     }finally{try{mmr.release();}catch(Exception ignored){}}
    }else error="Choose a supported photo or video.";
   }catch(Exception e){error="Unable to open this media.";}
   final String chosen=kind,message=error;
   ((android.app.Activity)c).runOnUiThread(()->{
    if(generation!=selectionGeneration||((android.app.Activity)c).isDestroyed())return;
    if(chosen!=null){prefs.edit().putString("background_uri",uri.toString()).putString("background_type",chosen).apply();}
    else toast(message==null?"Unable to open media.":message);
    loadTheme();
   });
  },"DynamicThemeCheck").start();
 }
 private void toast(String message){Toast.makeText(c,message,Toast.LENGTH_SHORT).show();}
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
  final ImageView backdrop,pillGlass;final FrameLayout pill;final TextView left,right;float position=always?1f:0f;ValueAnimator anim;
  GlassRail(){
   super(c);setBackground(round(0x18000000,26));setClipToOutline(true);
   backdrop=new ImageView(c);backdrop.setScaleType(ImageView.ScaleType.FIT_XY);backdrop.setAlpha(.90f);addView(backdrop,new FrameLayout.LayoutParams(-1,-1));
   View frost=new View(c);GradientDrawable frostBg=gradient(new int[]{0x0bffffff,0x16000000,0x26000000},26);frostBg.setStroke(Math.max(1,dp(.5f)),0x42ffffff);frost.setBackground(frostBg);addView(frost,new FrameLayout.LayoutParams(-1,-1));
   pill=new FrameLayout(c);pill.setBackground(round(0x19000000,22));pill.setClipToOutline(true);
   pillGlass=new ImageView(c);pillGlass.setScaleType(ImageView.ScaleType.FIT_XY);pill.addView(pillGlass,new FrameLayout.LayoutParams(-1,-1));
   View gleam=new View(c);GradientDrawable highlight=gradient(new int[]{0x1dffffff,0x00ffffff,0x10ffffff},22);highlight.setStroke(Math.max(1,dp(.5f)),0x66ffffff);gleam.setBackground(highlight);pill.addView(gleam,new FrameLayout.LayoutParams(-1,-1));addView(pill,new FrameLayout.LayoutParams(0,-1));
   LinearLayout labels=new LinearLayout(c);labels.setGravity(Gravity.CENTER_VERTICAL);addView(labels,new FrameLayout.LayoutParams(-1,-1));
   left=text("Classic",15,Color.WHITE);right=text("Always-On",15,Color.WHITE);
   left.setGravity(Gravity.CENTER);right.setGravity(Gravity.CENTER);left.setTypeface(Typeface.create(Typeface.create("sans-serif",0),500,false));right.setTypeface(left.getTypeface());
   labels.addView(left,new LinearLayout.LayoutParams(0,-1,1));labels.addView(right,new LinearLayout.LayoutParams(0,-1,1));
   left.setOnClickListener(v->choose(false));right.setOnClickListener(v->choose(true));
   left.setFocusable(true);right.setFocusable(true);touchGlass(left,backdrop);touchGlass(right,backdrop);
  }
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)pill.getLayoutParams();lp.width=Math.max(0,w/2-dp(8));lp.height=Math.max(0,h-dp(8));lp.topMargin=dp(4);lp.leftMargin=dp(4);pill.setLayoutParams(lp);place();}
  void place(){float pos=Math.max(0,Math.min(1,position));pill.setTranslationX(pos*getWidth()/2f);float flex=(float)Math.sin(Math.PI*pos);float bounce=Math.abs(position-pos);pill.setScaleX(1+.055f*flex+.45f*bounce);pill.setScaleY(1-.04f*flex-.2f*bounce);left.setAlpha(.76f+.24f*(1-pos));right.setAlpha(.76f+.24f*pos);anime.moveGlass(pillGlass);}
  void sync(boolean animate){
   left.setSelected(!always);right.setSelected(always);left.setTextColor(always?0xffd5dbe4:0xffffffff);right.setTextColor(always?0xffffffff:0xffd5dbe4);
   if(anim!=null)anim.cancel();float end=always?1:0;
   if(!animate||!ValueAnimator.areAnimatorsEnabled()){position=end;place();return;}
   anim=ValueAnimator.ofFloat(position,end);anim.setDuration(520);anim.setInterpolator(OpticalGlass.spring());anim.addUpdateListener(a->{position=(float)a.getAnimatedValue();place();});anim.start();
  }
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class IslandSwitch extends FrameLayout {
  final Paint p=new Paint(3);float state=always?1:0;ValueAnimator anim;final ImageView thumb;
  IslandSwitch(){super(c);setWillNotDraw(false);setContentDescription("Always-On");setClickable(true);setFocusable(true);setOnClickListener(v->choose(!always));
   thumb=new ImageView(c);thumb.setScaleType(ImageView.ScaleType.FIT_XY);thumb.setBackground(round(0x25ffffff,12));thumb.setClipToOutline(true);addView(thumb,new FrameLayout.LayoutParams(dp(23),dp(23),Gravity.CENTER_VERTICAL|Gravity.LEFT));}
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);place();}
  void place(){float s=Math.max(0,Math.min(1,state));thumb.setTranslationX((getWidth()-dp(50))/2f+dp(3)+dp(21)*s);float k=(float)Math.sin(Math.PI*s);thumb.setScaleX(1+.1f*k);thumb.setScaleY(1-.07f*k);anime.moveGlass(thumb);invalidate();}
  void sync(boolean animate){if(anim!=null)anim.cancel();float end=always?1:0;if(!animate||!ValueAnimator.areAnimatorsEnabled()){state=end;place();return;}
   anim=ValueAnimator.ofFloat(state,end);anim.setDuration(390);anim.setInterpolator(OpticalGlass.spring());anim.addUpdateListener(a->{state=(float)a.getAnimatedValue();place();});anim.start();}
  int mix(int a,int b,float f){return Color.argb(Math.round(Color.alpha(a)+(Color.alpha(b)-Color.alpha(a))*f),Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*f),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*f),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  @Override protected void onDraw(Canvas cv){float s=Math.max(0,Math.min(1,state)),w=dp(50),h=dp(28),x=(getWidth()-w)/2,y=(getHeight()-h)/2;p.setStyle(Paint.Style.FILL);p.setColor(mix(0x80646d7d,0xb33b92fa,s));cv.drawRoundRect(new RectF(x,y,x+w,y+h),h/2,h/2,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(.6f));p.setColor(0x55ffffff);cv.drawRoundRect(new RectF(x,y,x+w,y+h),h/2,h/2,p);}
  @Override protected void dispatchDraw(Canvas cv){super.dispatchDraw(cv);float cx=thumb.getX()+thumb.getWidth()/2f,cy=thumb.getY()+thumb.getHeight()/2f,rx=thumb.getWidth()*thumb.getScaleX()/2f,ry=thumb.getHeight()*thumb.getScaleY()/2f;p.setStyle(Paint.Style.FILL);p.setColor(0x32ffffff);cv.drawOval(new RectF(cx-rx,cy-ry,cx+rx,cy+ry),p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,dp(.7f)));p.setColor(0xb0ffffff);cv.drawOval(new RectF(cx-rx+.5f,cy-ry+.5f,cx+rx-.5f,cy+ry-.5f),p);}
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.Switch");i.setCheckable(true);i.setChecked(always);}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private final class Phone extends FrameLayout {
  final Paint p=new Paint(3);final boolean pill;float selection=0;ValueAnimator anim;final ImageView frost;
  Phone(boolean pill){super(c);this.pill=pill;setWillNotDraw(false);frost=new ImageView(c);frost.setScaleType(ImageView.ScaleType.FIT_XY);frost.setBackground(round(0x19000000,22));frost.setClipToOutline(true);frost.setAlpha(1f);addView(frost,new FrameLayout.LayoutParams(1,1,Gravity.CENTER));}
  @Override protected void onMeasure(int ws,int hs){
   int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);float s=Math.min((w-dp(8))/104f,(h-dp(6))/192f);
   FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)frost.getLayoutParams();lp.width=Math.max(1,Math.round(97*s));lp.height=Math.max(1,Math.round(185*s));super.onMeasure(ws,hs);
  }
  void select(boolean selected,boolean animate){setSelected(selected);if(anim!=null)anim.cancel();float end=selected?1:0;
   if(!animate||!ValueAnimator.areAnimatorsEnabled()){selection=end;invalidate();return;}anim=ValueAnimator.ofFloat(selection,end);anim.setDuration(390);anim.setInterpolator(new PathInterpolator(.2f,0,.2f,1));anim.addUpdateListener(a->{selection=(float)a.getAnimatedValue();invalidate();});anim.start();}
  void fill(Canvas cv,int color,float l,float t,float r,float b,float rad){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);cv.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
  @Override protected void dispatchDraw(Canvas cv){
   super.dispatchDraw(cv);
   float scale=Math.min((getWidth()-dp(8))/104f,(getHeight()-dp(6))/192f);if(scale<=0)return;
   cv.save();cv.translate((getWidth()-104*scale)/2,(getHeight()-192*scale)/2);cv.scale(scale,scale);
   RectF screen=new RectF(3.5f,3.5f,100.5f,188.5f);
   p.setShader(new LinearGradient(0,0,104,192,new int[]{0x12ffffff,0x00ffffff,0x0e000000},new float[]{0,.48f,1},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);cv.drawRoundRect(screen,16,16,p);p.setShader(null);
   p.setColor(0x30ffffff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.55f);cv.drawRoundRect(new RectF(2,2,102,190),18,18,p);
   p.setShader(new LinearGradient(0,0,104,192,new int[]{0x80ffffff,0x08ffffff,0x40ffffff},null,Shader.TileMode.CLAMP));p.setStrokeWidth(.55f);cv.drawRoundRect(new RectF(4,4,100,188),16,16,p);p.setShader(null);
   if(selection>.01f){p.setColor(Color.argb(Math.round(110*selection),225,240,255));p.setStrokeWidth(.85f);cv.drawRoundRect(new RectF(.7f,.7f,103.3f,191.3f),19.3f,19.3f,p);}
   p.setStyle(Paint.Style.FILL);
   if(pill)fill(cv,0xff030508,34,12,70,23,5.5f);
   else{p.setColor(0xff030508);cv.drawCircle(52,15,3.2f,p);}
   cv.restore();
  }
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo i){super.onInitializeAccessibilityNodeInfo(i);i.setClassName("android.widget.RadioButton");i.setCheckable(true);i.setChecked(isSelected());}
  @Override protected void onDetachedFromWindow(){if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
}

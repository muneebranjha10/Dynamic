package com.s23hype.dynamicsettings;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public final class IslandPage {
 private final Context c; private final Runnable back; private final SharedPreferences prefs;
 private boolean always; private Phone classic,active; private TextView classicLabel,activeLabel; private Switch toggle;
 private final int white=0xfff4f2fc, muted=0xffaaa5c3, accent=0xff709bff;
 IslandPage(Context context,Runnable exit){c=context;back=exit;prefs=c.getSharedPreferences("dynamic_island_ui",0);always=prefs.getBoolean("always_on",false);}
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
 GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 void space(LinearLayout l,int h){l.addView(new View(c),new LinearLayout.LayoutParams(1,dp(h)));}
 View view(){
  LinearLayout base=column();base.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff10081e,0xff24134f,0xff17163d}));
  ScrollView scroll=new ScrollView(c);scroll.setFillViewport(true);scroll.setClipToPadding(false);base.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
  LinearLayout body=column();body.setPadding(dp(24),dp(8),dp(24),dp(28));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  TextView arrow=text("‹",36,white);arrow.setGravity(Gravity.CENTER);arrow.setContentDescription("Back");arrow.setOnClickListener(v->back.run());body.addView(arrow,new LinearLayout.LayoutParams(dp(48),dp(48)));
  space(body,24);
  TextView title=text("Dynamic Island",28,white);title.setGravity(Gravity.CENTER);body.addView(title,new LinearLayout.LayoutParams(-1,dp(45)));
  space(body,30);
  TextView section=text("DYNAMIC ISLAND",12,muted);body.addView(section);space(body,12);
  LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER);body.addView(row,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout left=column(),right=column();left.setGravity(Gravity.CENTER);right.setGravity(Gravity.CENTER);row.addView(left,new LinearLayout.LayoutParams(0,-2,1));row.addView(right,new LinearLayout.LayoutParams(0,-2,1));
  classic=new Phone(false);active=new Phone(true);left.addView(classic,new LinearLayout.LayoutParams(dp(118),dp(218)));right.addView(active,new LinearLayout.LayoutParams(dp(118),dp(218)));
  classicLabel=text("Classic",15,white);activeLabel=text("Always-On",15,accent);classicLabel.setGravity(Gravity.CENTER);activeLabel.setGravity(Gravity.CENTER);
  left.addView(classicLabel,new LinearLayout.LayoutParams(-1,dp(40)));right.addView(activeLabel,new LinearLayout.LayoutParams(-1,dp(40)));
  left.setContentDescription("Classic mode");right.setContentDescription("Always-On mode");left.setOnClickListener(v->choose(false));right.setOnClickListener(v->choose(true));space(body,30);
  LinearLayout card=new LinearLayout(c);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(16),dp(8),dp(12),dp(8));card.setBackground(round(0x554e5284,20));body.addView(card,new LinearLayout.LayoutParams(-1,dp(68)));
  TextView label=text("Always-On",17,white);card.addView(label,new LinearLayout.LayoutParams(0,-1,1));
  toggle=new Switch(c);toggle.setShowText(false);toggle.setContentDescription("Always-On");toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(white));toggle.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff6193ff,0xff57546c}));card.addView(toggle);toggle.setOnCheckedChangeListener((b,is)->choose(is));card.setOnClickListener(v->choose(!always));
  space(body,14);TextView info=text("Always-On keeps the Dynamic Island visible even when inactive.",13,muted);info.setGravity(Gravity.TOP);body.addView(info);
  refresh();return base;
 }
 private void choose(boolean value){if(always==value)return;always=value;prefs.edit().putBoolean("always_on",always).apply();refresh();Phone p=always?active:classic;p.animate().cancel();p.setScaleX(.96f);p.setScaleY(.96f);p.animate().scaleX(1f).scaleY(1f).setDuration(190).start();}
 private void refresh(){classicLabel.setTextColor(always?white:accent);activeLabel.setTextColor(always?accent:white);classic.invalidate();active.invalidate();if(toggle.isChecked()!=always)toggle.setChecked(always);}
 private final class Phone extends View{
  private final boolean pill;private final Paint paint=new Paint(3);
  Phone(boolean pill){super(c);this.pill=pill;setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
  @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight(),pad=dp(5);RectF r=new RectF(pad,pad,w-pad,h-pad);float radius=dp(17);
   paint.setShader(new LinearGradient(0,0,w,h,new int[]{0xff5478f9,0xff91b2ff},null,Shader.TileMode.CLAMP));paint.setStyle(Paint.Style.FILL);canvas.drawRoundRect(r,radius,radius,paint);paint.setShader(null);
   if(always==pill){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xff9bb7ff);canvas.drawRoundRect(new RectF(dp(1.5f),dp(1.5f),w-dp(1.5f),h-dp(1.5f)),radius+dp(3),radius+dp(3),paint);}
   paint.setStyle(Paint.Style.FILL);paint.setColor(0xff111321);float y=dp(16);
   if(pill)canvas.drawRoundRect(new RectF(w/2-dp(18),y-dp(4),w/2+dp(18),y+dp(4)),dp(5),dp(5),paint);else canvas.drawCircle(w/2,y,dp(3.5f),paint);
  }
 }
}
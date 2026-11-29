package com.s23hype.dynamicsettings;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class Hook implements IXposedHookLoadPackage {
 private static final String KEY="s23hype_dynamic_island";
 private static final String ARG="com.s23hype.dynamicsettings.PAGE";
 private static final String DISPLAY="com.android.settings.DisplaySettings";
 private static final java.util.WeakHashMap<Activity,java.lang.ref.WeakReference<IslandPage>> pages=new java.util.WeakHashMap<>();
 private static final String OVERLAY="com.s23hype.dynamicsettings.content";
 public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p){
  if(!"com.android.settings".equals(p.packageName)||!"com.android.settings".equals(p.processName))return;
  try{
   Class<?> host=Class.forName("com.android.settings.SubSettings",false,p.classLoader);
   for(Class<?> k=host;k!=null&&Activity.class.isAssignableFrom(k);k=k.getSuperclass()){
    XposedBridge.hookAllMethods(k,"onActivityResult",new XC_MethodHook(){
     @Override protected void afterHookedMethod(MethodHookParam h){
      try{if(h.args.length!=3||!(h.args[0] instanceof Integer)||((Integer)h.args[0])!=IslandPage.PICK_THEME)return;
       java.lang.ref.WeakReference<IslandPage> ref=pages.get((Activity)h.thisObject);IslandPage page=ref==null?null:ref.get();
       if(page!=null)page.result((Integer)h.args[0],(Integer)h.args[1],(android.content.Intent)h.args[2]);
      }catch(Throwable t){XposedBridge.log("DynamicSettings picker: "+t);}
     }
    });
   }
   Class<?> display=Class.forName(DISPLAY,false,p.classLoader);
   XposedBridge.hookAllMethods(display,"onResume",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam h){
     try{
      Object fragment=h.thisObject;
      Activity a=(Activity)fragment.getClass().getMethod("getActivity").invoke(fragment);
      if(a==null||a.isFinishing()||a.isDestroyed())return;
      Bundle args=(Bundle)fragment.getClass().getMethod("getArguments").invoke(fragment);
      Bundle launch=a.getIntent()==null?null:a.getIntent().getBundleExtra(":settings:show_fragment_args");
      if((args!=null&&args.getBoolean(ARG,false))||(launch!=null&&launch.getBoolean(ARG,false))){
       if("com.android.settings.SubSettings".equals(a.getClass().getName())||a.getClass().getName().endsWith(".SubSettings"))showPage(a);
       return;
      }
      inject(fragment,p.classLoader,a);
     }catch(Throwable t){XposedBridge.log("DynamicSettings: "+t);}
    }
   });
  }catch(Throwable t){XposedBridge.log("DynamicSettings: "+t);}
 }
 private static void inject(Object fragment,ClassLoader loader,Activity activity)throws Exception{
  Object screen=fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
  if(screen==null||screen.getClass().getMethod("findPreference",CharSequence.class).invoke(screen,KEY)!=null)return;
  Class<?> pref=Class.forName("androidx.preference.Preference",false,loader);
  Object row=pref.getConstructor(Context.class).newInstance(activity);
  pref.getMethod("setKey",String.class).invoke(row,KEY);
  pref.getMethod("setTitle",CharSequence.class).invoke(row,"Dynamic Island");
  pref.getMethod("setOrder",int.class).invoke(row,10000);
  // Let Settings' own onPreferenceStartFragment/SubSettingLauncher choose its normal
  // activity and transition instead of manufacturing a Dialog/window animation.
  pref.getMethod("setFragment",String.class).invoke(row,DISPLAY);
  Bundle extras=(Bundle)pref.getMethod("getExtras").invoke(row);
  extras.putBoolean(ARG,true);
  screen.getClass().getMethod("addPreference",pref).invoke(screen,row);
  XposedBridge.log("DynamicSettings: native fragment route installed");
 }
 private static void showPage(Activity a){
  ViewGroup root=a.findViewById(android.R.id.content);
  if(root==null||root.findViewWithTag(OVERLAY)!=null)return;
  IslandPage page=new IslandPage(a,()->a.finish());
  View custom=page.view();custom.setTag(OVERLAY);custom.setClickable(true);custom.setFocusable(true);
  // Keep the original fragment alive so Samsung owns its activity lifecycle.
  // Only hide the views of the explicitly marked secondary page.
  int prior=root.getChildCount();
  root.addView(custom,new FrameLayout.LayoutParams(-1,-1));
  for(int i=0;i<prior;i++)root.getChildAt(i).setVisibility(View.INVISIBLE);
  pages.put(a,new java.lang.ref.WeakReference<>(page));
  a.setTitle("Dynamic Island");
  a.getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);a.getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
  if(android.os.Build.VERSION.SDK_INT>=30){
   a.getWindow().setDecorFitsSystemWindows(false);custom.requestApplyInsets();
   android.view.WindowInsetsController c=a.getWindow().getInsetsController();
   if(c!=null){int mask=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;c.setSystemBarsAppearance(0,mask);}
  }
  XposedBridge.log("DynamicSettings: native SubSettings page rendered");
 }
}

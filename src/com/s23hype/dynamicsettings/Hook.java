package com.s23hype.dynamicsettings;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import java.lang.reflect.Proxy;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public final class Hook implements IXposedHookLoadPackage {
 public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
  if(!"com.android.settings".equals(p.packageName)||!"com.android.settings".equals(p.processName))return;
  try{
   Class<?> display=Class.forName("com.android.settings.DisplaySettings",false,p.classLoader);
   XposedBridge.hookAllMethods(display,"onResume",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam h){try{inject(h.thisObject,p.classLoader);}catch(Throwable t){XposedBridge.log("DynamicSettings: "+t);}}
   });
  }catch(Throwable t){XposedBridge.log("DynamicSettings: "+t);}
 }
 private static void inject(Object fragment,ClassLoader loader)throws Exception{
  Object screen=fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
  if(screen==null)return;
  if(screen.getClass().getMethod("findPreference",CharSequence.class).invoke(screen,"s23hype_dynamic_island")!=null)return;
  Activity activity=(Activity)fragment.getClass().getMethod("getActivity").invoke(fragment);
  if(activity==null||activity.isFinishing())return;
  Class<?> pref=Class.forName("androidx.preference.Preference",false,loader);
  Object row=pref.getConstructor(Context.class).newInstance(activity);
  pref.getMethod("setKey",String.class).invoke(row,"s23hype_dynamic_island");
  pref.getMethod("setTitle",CharSequence.class).invoke(row,"Dynamic Island");
  pref.getMethod("setOrder",int.class).invoke(row,10000);
  Class<?> listener=Class.forName("androidx.preference.Preference$OnPreferenceClickListener",false,loader);
  Object proxy=Proxy.newProxyInstance(loader,new Class<?>[]{listener},(obj,method,args)->{
   if("onPreferenceClick".equals(method.getName())){try{open(activity);}catch(Throwable t){XposedBridge.log("DynamicSettings page: "+t);}return true;}
   if("hashCode".equals(method.getName()))return System.identityHashCode(obj);
   if("equals".equals(method.getName()))return obj==args[0];
   return "Dynamic Island";
  });
  pref.getMethod("setOnPreferenceClickListener",listener).invoke(row,proxy);
  screen.getClass().getMethod("addPreference",pref).invoke(screen,row);
  XposedBridge.log("DynamicSettings: injected Display preference");
 }
 private static void open(Activity a){
  if(a.isFinishing()||a.isDestroyed())return;
  boolean dark=(a.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
  PageDialog d=new PageDialog(a,dark);d.open();
 }
 private static final class PageDialog extends Dialog {
  final Activity owner; final boolean dark;
  android.view.View content; android.widget.ImageView backdrop;
  android.graphics.Bitmap snapshot;
  FocusTransition transition;
  boolean closing, disposed;
  PageDialog(Activity a,boolean dark){super(a,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);owner=a;this.dark=dark;}
  private android.graphics.Bitmap capture(){
   if(android.os.Build.VERSION.SDK_INT<31)return null;
   android.view.View source=owner.getWindow().getDecorView();
   int w=source.getWidth(),h=source.getHeight();
   if(w<=0||h<=0)return null;
   // In-memory, half-resolution capture of this Settings window only.
   // No screenshots, storage, media permission, or network access.
   android.graphics.Bitmap bmp=null;
   try{
    float scale=Math.min(.5f,900f/Math.max(w,h));
    bmp=android.graphics.Bitmap.createBitmap(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),android.graphics.Bitmap.Config.ARGB_8888);
    android.graphics.Canvas canvas=new android.graphics.Canvas(bmp);
    canvas.drawColor(dark?0xff000000:0xfff2f2f7);
    canvas.scale(bmp.getWidth()/(float)w,bmp.getHeight()/(float)h);
    source.draw(canvas);
    return bmp;
   }catch(Throwable error){if(bmp!=null)bmp.recycle();return null;}
  }
  void open(){
   requestWindowFeature(Window.FEATURE_NO_TITLE);
   IslandPage page=new IslandPage(owner,()->dismiss());
   android.widget.FrameLayout frame=new android.widget.FrameLayout(owner);
   frame.setBackgroundColor(android.graphics.Color.TRANSPARENT);frame.setClipChildren(false);
   snapshot=capture();
   backdrop=new android.widget.ImageView(owner);
   backdrop.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   backdrop.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
   if(snapshot!=null)backdrop.setImageBitmap(snapshot);else backdrop.setVisibility(android.view.View.GONE);
   frame.addView(backdrop,new android.widget.FrameLayout.LayoutParams(-1,-1));
   content=page.view();frame.addView(content,new android.widget.FrameLayout.LayoutParams(-1,-1));
   transition=new FocusTransition(content,backdrop,snapshot!=null);
   setContentView(frame);Window w=getWindow();
   if(w!=null){
    w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
    w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|WindowManager.LayoutParams.FLAG_FULLSCREEN);
    w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
    w.setWindowAnimations(0);w.setStatusBarColor(android.graphics.Color.TRANSPARENT);w.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
    if(android.os.Build.VERSION.SDK_INT>=29){w.setStatusBarContrastEnforced(false);w.setNavigationBarContrastEnforced(false);}
    if(android.os.Build.VERSION.SDK_INT>=30){
     w.setDecorFitsSystemWindows(false);
     content.setOnApplyWindowInsetsListener((v,insets)->{
      android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
      v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
     });
     android.view.WindowInsetsController controller=w.getInsetsController();
     if(controller!=null){int mask=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(dark?0:mask,mask);}
    }else{
     w.setStatusBarColor(page.bg);w.setNavigationBarColor(page.bg);
     w.getDecorView().setSystemUiVisibility(dark?0:android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }
   }
   setOnDismissListener(dialog->dispose());
   transition.prepare();show();
   if(w!=null){w.setLayout(-1,-1);w.setWindowAnimations(0);}
   content.requestApplyInsets();
   content.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener(){
    @Override public boolean onPreDraw(){
     if(content.getViewTreeObserver().isAlive())content.getViewTreeObserver().removeOnPreDrawListener(this);
     if(!closing&&isShowing())transition.open();
     return true;
    }
   });
  }
  @Override public void onBackPressed(){dismiss();}
  @Override public void dismiss(){
   if(closing)return;
   if(transition==null||!isShowing()||owner.isFinishing()||owner.isDestroyed()){finishDismiss();return;}
   closing=true;transition.close(()->finishDismiss());
  }
  private void finishDismiss(){dispose();super.dismiss();}
  private void dispose(){
   if(disposed)return;disposed=true;
   if(transition!=null)transition.dispose();
   if(backdrop!=null)backdrop.setImageDrawable(null);
   // Let GC release the bitmap after the render thread drops its reference.
   snapshot=null;
  }
 }
}

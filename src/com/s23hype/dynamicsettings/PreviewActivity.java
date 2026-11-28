package com.s23hype.dynamicsettings;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.view.View;
public final class PreviewActivity extends Activity {
 @Override public void onCreate(Bundle state){
  boolean dark=(getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  setTheme(dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
  super.onCreate(state);
  IslandPage page=new IslandPage(this,()->finish());
  getWindow().setStatusBarColor(page.bg);getWindow().setNavigationBarColor(page.bg);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  setContentView(page.view());
 }
}
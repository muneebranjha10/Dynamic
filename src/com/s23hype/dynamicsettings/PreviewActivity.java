package com.s23hype.dynamicsettings;
import android.app.Activity;import android.os.Bundle;import android.content.Intent;import android.view.View;
public final class PreviewActivity extends Activity {
 private IslandPage page;
 @Override public void onCreate(Bundle state){super.onCreate(state);page=new IslandPage(this,()->finish());
 getWindow().setStatusBarColor(0);getWindow().setNavigationBarColor(0);
 if(android.os.Build.VERSION.SDK_INT>=30){getWindow().setDecorFitsSystemWindows(false);android.view.WindowInsetsController ic=getWindow().getInsetsController();if(ic!=null)ic.setSystemBarsAppearance(0,24);}
 else getWindow().getDecorView().setSystemUiVisibility(0);
 setContentView(page.view());}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(page!=null)page.result(request,result,data);}
}
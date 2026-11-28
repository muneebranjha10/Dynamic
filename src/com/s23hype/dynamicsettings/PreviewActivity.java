package com.s23hype.dynamicsettings;
import android.app.Activity;
import android.os.Bundle;
public final class PreviewActivity extends Activity {
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(0xff10091e);getWindow().setNavigationBarColor(0xff15143b);setContentView(new IslandPage(this,()->finish()).view());}
}
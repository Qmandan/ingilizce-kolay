package com.cumleatolyesi.masterclass;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> picker; TextToSpeech tts; boolean ready=false; String pendingBackup;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); setContentView(web); WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setAllowFileAccessFromFileURLs(false); s.setAllowUniversalAccessFromFileURLs(false);
 tts=new TextToSpeech(this,status->{ready=status==TextToSpeech.SUCCESS; if(ready)tts.setLanguage(Locale.US);});
 web.addJavascriptInterface(new Bridge(),"AndroidApp");
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.getUrl().toString().startsWith("file:///android_asset/");}});
 web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null); picker=cb; Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");try{startActivityForResult(i,10);}catch(Exception e){picker.onReceiveValue(null);picker=null;}return true;}});
 web.loadUrl("file:///android_asset/index.html"); }
 public class Bridge { @JavascriptInterface public void speak(String text,String lang,float rate){runOnUiThread(()->{if(!ready){Toast.makeText(MainActivity.this,"Ses motoru hazır değil",Toast.LENGTH_SHORT).show();return;} int result=tts.setLanguage(Locale.forLanguageTag(lang));if(result<0){Toast.makeText(MainActivity.this,"İngilizce ses paketini yükleyin",Toast.LENGTH_LONG).show();return;}tts.setSpeechRate(rate);tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"speech");});} @JavascriptInterface public void cancel(){runOnUiThread(()->{if(tts!=null)tts.stop();});} @JavascriptInterface public void backup(String json){runOnUiThread(()->{pendingBackup=json;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"cumle-atolyesi-yedek.json");startActivityForResult(i,11);});}}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==10&&picker!=null){picker.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);picker=null;}if(req==11&&result==RESULT_OK&&data!=null&&pendingBackup!=null){try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(pendingBackup.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"Yedek kaydedildi",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Yedek kaydedilemedi",Toast.LENGTH_LONG).show();}pendingBackup=null;}}
 @Override public void onBackPressed(){web.evaluateJavascript("typeof home==='function' ? home('dashboard') : null",null);}
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}web.destroy();super.onDestroy();}
}

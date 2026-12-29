package af.crystalfashion.app;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.webkit.*;import java.io.*;
public class MainActivity extends Activity {
 WebView w; ValueCallback<Uri[]> upload; String pending;
 @Override public void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);
 w.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("file".equals(u.getScheme()))return false;try{Intent i=new Intent(Intent.ACTION_VIEW,u);if(i.resolveActivity(getPackageManager())!=null)startActivity(i);}catch(Exception ignored){}return true;}});
 w.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(upload!=null)upload.onReceiveValue(null);upload=cb;try{startActivityForResult(p.createIntent(),10);return true;}catch(Exception e){upload=null;return false;}}});
 w.addJavascriptInterface(new Object(){@JavascriptInterface public void backup(String data){runOnUiThread(()->{pending=data;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"Crystal-Fashion-Backup.json");try{startActivityForResult(i,11);}catch(Exception e){Toast.makeText(MainActivity.this,"Backup unavailable",0).show();}});}},"NativeBackup");
 w.loadUrl("file:///android_asset/index.html");
 }
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&upload!=null){upload.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));upload=null;}if(r==11&&c==RESULT_OK&&d!=null&&pending!=null){try(OutputStream o=getContentResolver().openOutputStream(d.getData())){o.write(pending.getBytes("UTF-8"));Toast.makeText(this,"Backup saved",0).show();}catch(Exception e){Toast.makeText(this,"Backup failed",0).show();}pending=null;}}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
}
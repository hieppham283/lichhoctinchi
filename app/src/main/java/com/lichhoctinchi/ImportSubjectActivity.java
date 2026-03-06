package com.lichhoctinchi;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lichhoctinchi.AsyncTask.ImportSubject;
import com.lichhoctinchi.SQLite.DbHelper;

public class ImportSubjectActivity extends AppCompatActivity {

    WebView webView;
    Button button;

    WebSettings webSettings;

    CountDownTimer timer;

    public static int status;
    public static DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_import_subject);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        webView = findViewById(R.id.webView);
        button = findViewById(R.id.buttonImport);

        webSettings = webView.getSettings();

        dbHelper = new DbHelper(this);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                Toast.makeText(getBaseContext(), "Oh no! " + description, Toast.LENGTH_SHORT).show();
            }
        });
        webView.clearCache(true);

        webSettings.setDefaultZoom(WebSettings.ZoomDensity.FAR);
        webSettings.setBuiltInZoomControls(true);
        webView.setInitialScale(150);
        webSettings.setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new MyJavaScriptInterface(), "HtmlViewer");
        webView.loadUrl("https://qldt.utc.edu.vn");

        button.setOnClickListener(view -> {
            notification("Đang import ...");
            webView.loadUrl("javascript:window.HtmlViewer.exec('<html>'+document.getElementsByTagName('html')[0].innerHTML+'</html>');");
            timer = new CountDownTimer(300000, 1000) {
                @Override
                public void onTick(long l) {
                    if (status == 1) {
                        cancel();
                        notification("Import thành công");
                        finish();
                    }
                }

                @Override
                public void onFinish() {
                    cancel();
                }
            }.start();
        });
    }

    public void notification(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }


    class MyJavaScriptInterface {

        @JavascriptInterface
        public void exec(String html) {
            new ImportSubject().execute(html);
        }
    }
}
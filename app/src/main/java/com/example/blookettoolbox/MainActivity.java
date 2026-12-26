package com.example.blookettoolbox;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private LinearLayout drawer, rewardList;
    private TextView modeText, statusText;
    private SharedPreferences prefs;
    private JSONArray rewards;
    private String detectedMode = "Not detected";
    private final int bg = Color.rgb(21,25,35);
    private final int mint = Color.rgb(84,214,154);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("toolbox", MODE_PRIVATE);
        try { rewards = new JSONArray(prefs.getString("rewards", "[]")); }
        catch(Exception e) { rewards = new JSONArray(); }
        buildUi();
        web.loadUrl("https://www.blooket.com/");
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(bg);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setDatabaseEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                detectMode();
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web, new FrameLayout.LayoutParams(-1,-1));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(bg);
        shell.setPadding(18,14,18,12);
        shell.setElevation(18f);

        shell.addView(text("BLOOKET TOOLBOX",18,Color.WHITE,true));
        shell.addView(text("Mobile companion • visible information only",11,0xFF9DA9BC,false));
        modeText = text("Mode: " + detectedMode,14,mint,true);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1,-2);
        mp.topMargin=12; shell.addView(modeText,mp);

        Button toggle = new Button(this);
        toggle.setText("Hide toolbox / return to game");
        shell.addView(toggle);
        statusText = text("Reward entries are saved on this device.",12,0xFFB8C2D2,false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2);
        sp.topMargin=8; shell.addView(statusText,sp);

        TextView rewardHead = text("REWARD TRACKER",13,Color.WHITE,true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2);
        hp.topMargin=12; shell.addView(rewardHead,hp);
        EditText rewardName = new EditText(this);
        rewardName.setSingleLine(true); rewardName.setHint("Reward you received");
        shell.addView(rewardName);
        EditText detail = new EditText(this);
        detail.setSingleLine(true); detail.setHint("Optional details");
        shell.addView(detail);
        Button add = new Button(this);
        add.setText("Log reward"); shell.addView(add);
        rewardList = new LinearLayout(this);
        rewardList.setOrientation(LinearLayout.VERTICAL);
        shell.addView(rewardList);
        Button refresh = new Button(this);
        refresh.setText("Refresh detected mode"); shell.addView(refresh);

        drawer = shell;
        FrameLayout.LayoutParams dp = new FrameLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        root.addView(drawer,dp);
        toggle.setOnClickListener(v -> drawer.setVisibility(View.GONE));
        refresh.setOnClickListener(v -> detectMode());
        add.setOnClickListener(v -> {
            String name = rewardName.getText().toString().trim();
            if(name.isEmpty()) { statusText.setText("Enter a reward name first."); return; }
            try {
                JSONObject item = new JSONObject();
                item.put("name",name);
                item.put("detail",detail.getText().toString().trim());
                item.put("mode",detectedMode);
                item.put("time",System.currentTimeMillis());
                rewards.put(item);
                prefs.edit().putString("rewards",rewards.toString()).apply();
                rewardName.setText(""); detail.setText("");
                renderRewards();
                statusText.setText("Reward saved locally.");
            } catch(Exception e) { statusText.setText("Could not save reward."); }
        });
        setContentView(root);
        renderRewards();
    }

    private void detectMode() {
        if (web == null || modeText == null) return;
        web.evaluateJavascript("(document.body.innerText||'').slice(0,7000)", value -> {
            String v = value == null ? "" : value.toLowerCase();
            String found = "Unidentified / other mode";
            String[] modes = {"Gold Quest","Crypto Hack","Fishing Frenzy","Monster Brawl","Tower Defense","Factory","Cafe"};
            for(String m : modes) if(v.contains(m.toLowerCase())) { found=m; break; }
            detectedMode=found;
            modeText.setText("Mode: " + detectedMode);
        });
    }

    private void renderRewards() {
        if(rewardList == null) return;
        rewardList.removeAllViews();
        for(int i=rewards.length()-1;i>=0;i--) {
            JSONObject item = rewards.optJSONObject(i);
            if(item==null) continue;
            String label = item.optString("name");
            if(!item.optString("detail").isEmpty()) label += " — " + item.optString("detail");
            TextView row = text("• " + label,12,0xFFE8EDF5,false);
            row.setPadding(0,5,0,5);
            rewardList.addView(row);
        }
        if(rewards.length()==0) rewardList.addView(text("No rewards logged yet.",11,0xFF9DA9BC,false));
    }

    @Override public void onBackPressed() {
        if(web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}

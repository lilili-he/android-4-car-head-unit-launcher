package io.github.lililihe.litecar;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AppsActivity extends Activity {
    private List<ResolveInfo> apps = new ArrayList<ResolveInfo>();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = pm.queryIntentActivities(query, 0);
        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override public int compare(ResolveInfo a, ResolveInfo b) {
                return String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm)));
            }
        });

        GridView grid = new GridView(this);
        grid.setBackgroundColor(Color.rgb(8, 15, 24));
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(dp(132));
        grid.setPadding(dp(16), dp(16), dp(16), dp(16));
        grid.setHorizontalSpacing(dp(12));
        grid.setVerticalSpacing(dp(12));
        grid.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return apps.size(); }
            @Override public Object getItem(int position) { return apps.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout box;
                ImageView icon;
                TextView label;
                if (convertView instanceof LinearLayout) {
                    box = (LinearLayout) convertView;
                    icon = (ImageView) box.getChildAt(0);
                    label = (TextView) box.getChildAt(1);
                } else {
                    box = new LinearLayout(AppsActivity.this);
                    box.setOrientation(LinearLayout.VERTICAL);
                    box.setGravity(Gravity.CENTER);
                    box.setPadding(dp(8), dp(12), dp(8), dp(12));
                    box.setBackgroundColor(Color.rgb(24, 38, 54));
                    icon = new ImageView(AppsActivity.this);
                    box.addView(icon, new LinearLayout.LayoutParams(dp(56), dp(56)));
                    label = new TextView(AppsActivity.this);
                    label.setTextColor(Color.WHITE);
                    label.setTextSize(16);
                    label.setGravity(Gravity.CENTER);
                    label.setMaxLines(2);
                    box.addView(label, new LinearLayout.LayoutParams(-1, dp(44)));
                }
                ResolveInfo info = apps.get(position);
                icon.setImageDrawable(info.loadIcon(pm));
                label.setText(info.loadLabel(pm));
                return box;
            }
        });
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ResolveInfo info = apps.get(position);
                Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                if (launch == null) {
                    Toast.makeText(AppsActivity.this, "无法打开该应用", Toast.LENGTH_SHORT).show();
                } else {
                    startActivity(launch);
                }
            }
        });
        setContentView(grid);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}

package app.morrow;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(15,17,16), panel = Color.rgb(26,29,27), muted = Color.rgb(145,151,145), ink = Color.rgb(242,244,238), accent = Color.rgb(198,239,111);
    private LinearLayout root, taskList;
    private TextView progressText, progressCount, timerText, timerButton, timerStatus;
    private ProgressBar progressBar;
    private JSONArray tasks = new JSONArray();
    private SharedPreferences prefs;
    private Handler handler = new Handler();
    private int seconds = 25 * 60;
    private boolean running = false;
    private final Runnable tick = new Runnable() {
        public void run() {
            if (!running) return;
            seconds--;
            if (seconds <= 0) {
                seconds = 0; running = false; timerStatus.setText("SESSION COMPLETE"); timerButton.setText("START AGAIN");
                new AlertDialog.Builder(MainActivity.this).setTitle("Nice work.").setMessage("You protected 25 minutes for what matters.").setPositiveButton("Done", (d,w) -> resetTimer()).show();
            } else handler.postDelayed(this, 1000);
            updateTimer();
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        prefs = getSharedPreferences("morrow", MODE_PRIVATE);
        try { tasks = new JSONArray(prefs.getString("tasks", "[]")); } catch(Exception ignored) {}
        build();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setFontFeatureSettings("kern"); t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL)); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(1); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }
    private void pad(View v, int a, int b, int c, int d) { v.setPadding(dp(a),dp(b),dp(c),dp(d)); }
    private void build() {
        root = column(); root.setBackgroundColor(bg); pad(root,22,18,22,18);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setClipToPadding(false);
        LinearLayout page = column();
        LinearLayout top = row(); TextView brand = label("morrow",20,ink,true); top.addView(brand,new LinearLayout.LayoutParams(0,dp(34),1));
        TextView mark = label("●  YOUR DAY, YOUR PACE",10,accent,true); top.addView(mark); page.addView(top);
        TextView date = label(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault()),10,muted,true);
        LinearLayout.LayoutParams dateP = lp(-2,24); dateP.topMargin=dp(30); page.addView(date,dateP);
        TextView heading = label("Make today
count.",36,ink,true); heading.setLineSpacing(dp(1),1f); page.addView(heading);
        TextView sub = label("A little progress is still progress.",14,muted,false); LinearLayout.LayoutParams sp=lp(-2,28); sp.topMargin=dp(7); page.addView(sub,sp);

        LinearLayout overview = column(); overview.setBackground(shape(panel,20)); pad(overview,18,17,18,17);
        LinearLayout.LayoutParams op=lp(-1,-2); op.topMargin=dp(25); page.addView(overview,op);
        LinearLayout overviewTop=row(); overviewTop.addView(label("TODAY'S PROGRESS",10,muted,true),new LinearLayout.LayoutParams(0,dp(20),1));
        progressCount=label("0 / 0",12,ink,true); overviewTop.addView(progressCount); overview.addView(overviewTop);
        progressBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progressBar.setMax(100); progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent)); progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(48,53,47)));
        LinearLayout.LayoutParams bp=lp(-1,5); bp.topMargin=dp(14); overview.addView(progressBar,bp);
        progressText=label("Start with one small thing.",12,muted,false); LinearLayout.LayoutParams tp=lp(-1,22); tp.topMargin=dp(10); overview.addView(progressText,tp);

        LinearLayout section=row(); LinearLayout.LayoutParams secp=lp(-1,36); secp.topMargin=dp(27); page.addView(section,secp);
        section.addView(label("Your priorities",19,ink,true),new LinearLayout.LayoutParams(0,dp(30),1));
        TextView add=label("+  ADD TASK",10,accent,true); add.setGravity(Gravity.CENTER); add.setBackground(shape(Color.rgb(42,51,35),30)); pad(add,13,0,13,0); section.addView(add,lp(-2,32)); add.setOnClickListener(v->addTask());
        taskList=column(); LinearLayout.LayoutParams tlp=lp(-1,-2); tlp.topMargin=dp(10); page.addView(taskList,tlp);

        LinearLayout focus=column(); focus.setBackground(shape(Color.rgb(34,40,31),22)); pad(focus,19,18,19,18);
        LinearLayout.LayoutParams fp=lp(-1,-2); fp.topMargin=dp(27); page.addView(focus,fp);
        LinearLayout ftop=row(); ftop.addView(label("FOCUS ROOM",10,accent,true),new LinearLayout.LayoutParams(0,dp(20),1)); ftop.addView(label("25 MIN",10,muted,true)); focus.addView(ftop);
        TextView focusTitle=label("One thing at a time.",18,ink,true); LinearLayout.LayoutParams ftt=lp(-1,29); ftt.topMargin=dp(7); focus.addView(focusTitle,ftt);
        timerText=label("25:00",42,ink,true); timerText.setGravity(Gravity.CENTER); LinearLayout.LayoutParams ttp=lp(-1,62); ttp.topMargin=dp(10); focus.addView(timerText,ttp);
        timerStatus=label("READY WHEN YOU ARE",9,muted,true); timerStatus.setGravity(Gravity.CENTER); focus.addView(timerStatus,lp(-1,20));
        timerButton=label("START FOCUS",11,bg,true); timerButton.setGravity(Gravity.CENTER); timerButton.setBackground(shape(accent,30)); LinearLayout.LayoutParams tbp=lp(-1,46); tbp.topMargin=dp(13); focus.addView(timerButton,tbp);
        timerButton.setOnClickListener(v->{ if(seconds==0) resetTimer(); else if(running){running=false;handler.removeCallbacks(tick);timerStatus.setText("PAUSED");timerButton.setText("RESUME FOCUS");}else{running=true;timerStatus.setText("FOCUS IN PROGRESS");timerButton.setText("PAUSE SESSION");handler.postDelayed(tick,1000);} });

        TextView footer=label("LESS NOISE. MORE YOU.",9,Color.rgb(83,91,82),true); footer.setGravity(Gravity.CENTER); LinearLayout.LayoutParams foot=lp(-1,45); foot.topMargin=dp(12); page.addView(footer,foot);
        scroll.addView(page); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
        renderTasks();
    }
    private void addTask() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setTextColor(ink); input.setHintTextColor(muted); input.setHint("What needs your attention?");
        input.setPadding(dp(14),dp(10),dp(14),dp(10)); input.setBackground(shape(panel,12));
        new AlertDialog.Builder(this).setTitle("Add a priority").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Add",(d,w)->{
            String value=input.getText().toString().trim(); if(!value.isEmpty()){JSONObject item=new JSONObject();try{item.put("title",value);item.put("done",false);tasks.put(item);save();renderTasks();}catch(Exception ignored){}}
        }).show();
    }
    private void renderTasks() {
        taskList.removeAllViews(); int done=0;
        for(int i=0;i<tasks.length();i++) if(tasks.optJSONObject(i)!=null && tasks.optJSONObject(i).optBoolean("done")) done++;
        int total=tasks.length(); progressCount.setText(done+" / "+total); progressBar.setProgress(total==0?0:(done*100/total));
        progressText.setText(total==0?"Start with one small thing.":done==total?"Everything is done. Take the win.":(total-done)+" more to go. Keep it simple.");
        if(total==0){LinearLayout empty=column();empty.setBackground(shape(Color.rgb(22,25,23),16));pad(empty,17,16,17,16);empty.addView(label("Nothing on the list yet.",14,ink,true));TextView hint=label("Add one priority. You don't need a 20-step plan.",12,muted,false);LinearLayout.LayoutParams hp=lp(-1,22);hp.topMargin=dp(5);empty.addView(hint,hp);taskList.addView(empty);return;}
        for(int i=0;i<tasks.length();i++){
            final int index=i; JSONObject item=tasks.optJSONObject(i); if(item==null)continue;
            LinearLayout line=row(); line.setBackground(shape(panel,14)); pad(line,12,8,12,8); LinearLayout.LayoutParams linep=lp(-1,58);linep.bottomMargin=dp(7);taskList.addView(line,linep);
            CheckBox check=new CheckBox(this);check.setButtonTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{accent,muted}));check.setChecked(item.optBoolean("done"));line.addView(check,lp(36,48));
            TextView title=label(item.optString("title"),14,item.optBoolean("done")?muted:ink,!item.optBoolean("done"));if(item.optBoolean("done"))title.setPaintFlags(title.getPaintFlags()|16);line.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            TextView remove=label("×",22,muted,false);remove.setGravity(Gravity.CENTER);line.addView(remove,lp(34,42));remove.setOnClickListener(v->{JSONArray next=new JSONArray();for(int j=0;j<tasks.length();j++)if(j!=index)next.put(tasks.opt(j));tasks=next;save();renderTasks();});
            check.setOnCheckedChangeListener((button,checked)->{try{tasks.getJSONObject(index).put("done",checked);save();renderTasks();}catch(Exception ignored){}});
        }
    }
    private void save(){prefs.edit().putString("tasks",tasks.toString()).apply();}
    private void updateTimer(){timerText.setText(String.format(Locale.getDefault(),"%02d:%02d",seconds/60,seconds%60));}
    private void resetTimer(){running=false;handler.removeCallbacks(tick);seconds=25*60;updateTimer();timerStatus.setText("READY WHEN YOU ARE");timerButton.setText("START FOCUS");}
    @Override protected void onDestroy(){handler.removeCallbacks(tick);super.onDestroy();}
}

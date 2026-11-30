package com.mano.hafez;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0A0B22"), CARD = Color.parseColor("#17194A"), GRN = Color.parseColor("#4ADE80"), TXT = Color.parseColor("#EEF0FF"), SUB = Color.parseColor("#9A9FD0"), RED = Color.parseColor("#F87171"), VI = Color.parseColor("#818CF8");
    static final int[] DAYS = {0, 1, 2, 4, 8, 16};
    SharedPreferences sp; JSONArray cards; FrameLayout root; List<Integer> queue = new ArrayList<>(); boolean shown;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("c", cards.toString()).apply(); }
    long today() { return System.currentTimeMillis() / 86400000L; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { cards = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { cards = new JSONArray(); }
        root = new FrameLayout(this); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); setContentView(root); home();
    }
    @Override public void onBackPressed() { if (!queue.isEmpty() || inReview) { inReview = false; queue.clear(); home(); } else super.onBackPressed(); }
    boolean inReview;

    int dueCount() { int n = 0; for (int i = 0; i < cards.length(); i++) if (cards.optJSONObject(i).optLong("due") <= today()) n++; return n; }

    void home() {
        inReview = false; root.removeAllViews(); ScrollView sv = new ScrollView(this); LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c); root.addView(sv);
        c.addView(tv("🧠 حافظ", 30, GRN, true)); c.addView(tv("بطاقات حفظ بنظام التكرار المتباعد: تراجع اللي بتنساه أكتر", 14, SUB, false));
        int due = dueCount(), n = cards.length(); int[] box = new int[6]; for (int i = 0; i < n; i++) box[cards.optJSONObject(i).optInt("b", 1)]++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(Color.parseColor("#26297A"), 20));
        s.addView(tv("📚 " + n + " بطاقة  •  ⏰ " + due + " مستحقة اليوم", 16, TXT, true));
        StringBuilder sb = new StringBuilder("مستويات الحفظ:  "); for (int i = 1; i <= 5; i++) sb.append("م" + i + ": " + box[i] + "   "); s.addView(tv(sb.toString(), 13, SUB, false), lp(6)); c.addView(s, lp(14));
        TextView go = tv(due > 0 ? "▶️ ابدأ مراجعة اليوم (" + due + ")" : "🎉 مفيش مراجعة مستحقة", 17, due > 0 ? Color.BLACK : SUB, true); go.setGravity(Gravity.CENTER); go.setPadding(dp(16), dp(16), dp(16), dp(16)); go.setBackground(bg(due > 0 ? GRN : CARD, 18));
        if (due > 0) go.setOnClickListener(v -> startReview()); c.addView(go, lp(12));
        TextView add = tv("＋ بطاقة جديدة", 15, VI, true), imp = tv("📥 إضافة عدة بطاقات دفعة واحدة", 15, VI, true);
        for (TextView t : new TextView[]{add, imp}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(14), dp(14), dp(14), dp(14)); t.setBackground(bg(CARD, 16)); }
        add.setOnClickListener(v -> addCard()); imp.setOnClickListener(v -> bulk()); c.addView(add, lp(10)); c.addView(imp, lp(8));
        c.addView(tv("كل البطاقات (ضغطة طويلة للحذف)", 13, SUB, true), lp(18));
        for (int i = n - 1; i >= 0; i--) { final int k = i; JSONObject o = cards.optJSONObject(i); TextView t = tv(o.optString("f") + "  ←  " + o.optString("k") + "   [م" + o.optInt("b", 1) + "]", 14, TXT, false); t.setPadding(dp(14), dp(10), dp(14), dp(10)); t.setBackground(bg(CARD, 12));
            t.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف البطاقة؟").setPositiveButton("حذف", (d, w) -> { cards.remove(k); save(); home(); }).setNegativeButton("إلغاء", null).show(); return true; }); c.addView(t, lp(6)); }
    }

    EditText in(String h, int lines) { EditText e = new EditText(this); e.setHint(h); if (lines > 1) e.setMinLines(lines); else e.setSingleLine(true); return e; }
    void addCard() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText a = in("السؤال / الكلمة", 1), b = in("الإجابة", 2); f.addView(a); f.addView(b);
        new AlertDialog.Builder(this).setTitle("بطاقة جديدة").setView(f).setPositiveButton("حفظ", (d, w) -> put(a.getText().toString(), b.getText().toString())).setNegativeButton("إلغاء", null).show();
    }
    void put(String q, String a) { q = q.trim(); a = a.trim(); if (q.isEmpty() || a.isEmpty()) return; try { JSONObject o = new JSONObject(); o.put("f", q); o.put("k", a); o.put("b", 1); o.put("due", today()); cards.put(o); } catch (Exception e) {} save(); home(); }
    void bulk() {
        final EditText e = in("كل سطر: السؤال=الإجابة", 8); LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2)); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        new AlertDialog.Builder(this).setTitle("إضافة دفعة").setMessage("سطر لكل بطاقة بالشكل: سؤال=إجابة").setView(f).setPositiveButton("إضافة", (d, w) -> { int n = 0;
            for (String l : e.getText().toString().split("\n")) { int i = l.indexOf('='); if (i > 0 && i < l.length() - 1) { try { JSONObject o = new JSONObject(); o.put("f", l.substring(0, i).trim()); o.put("k", l.substring(i + 1).trim()); o.put("b", 1); o.put("due", today()); cards.put(o); n++; } catch (Exception x) {} } }
            save(); Toast.makeText(this, "أُضيفت " + n + " بطاقة", Toast.LENGTH_SHORT).show(); home(); }).setNegativeButton("إلغاء", null).show();
    }

    void startReview() { queue.clear(); for (int i = 0; i < cards.length(); i++) if (cards.optJSONObject(i).optLong("due") <= today()) queue.add(i); Collections.shuffle(queue); inReview = true; review(); }

    void review() {
        root.removeAllViews(); if (queue.isEmpty()) { inReview = false; home(); Toast.makeText(this, "🎉 خلصت مراجعة اليوم", Toast.LENGTH_LONG).show(); return; }
        final int idx = queue.get(0); final JSONObject o = cards.optJSONObject(idx); shown = false;
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(20), dp(50), dp(20), dp(30)); c.setGravity(Gravity.CENTER_HORIZONTAL); root.addView(c);
        TextView cnt = tv("باقي " + queue.size() + "  •  مستوى " + o.optInt("b", 1), 14, SUB, true); c.addView(cnt);
        final TextView card = tv(o.optString("f") + "\n\n👆 اضغط لإظهار الإجابة", 26, TXT, true); card.setGravity(Gravity.CENTER); card.setPadding(dp(20), dp(40), dp(20), dp(40)); card.setBackground(bg(CARD, 28)); c.addView(card, new LinearLayout.LayoutParams(-1, 0, 1));
        final LinearLayout btns = new LinearLayout(this); btns.setWeightSum(2); btns.setVisibility(View.INVISIBLE);
        TextView no = tv("😕 نسيتها", 17, Color.BLACK, true), yes = tv("✅ عرفتها", 17, Color.BLACK, true); no.setGravity(Gravity.CENTER); yes.setGravity(Gravity.CENTER);
        for (TextView t : new TextView[]{no, yes}) { t.setPadding(dp(10), dp(16), dp(10), dp(16)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(5), 0, dp(5), 0); btns.addView(t, p); }
        no.setBackground(bg(RED, 16)); yes.setBackground(bg(GRN, 16)); no.setOnClickListener(v -> answer(idx, false)); yes.setOnClickListener(v -> answer(idx, true)); c.addView(btns, lp(14));
        card.setOnClickListener(v -> { shown = true; card.setText(o.optString("f") + "\n\n— — —\n\n" + o.optString("k")); btns.setVisibility(View.VISIBLE); });
    }

    void answer(int idx, boolean ok) {
        try { JSONObject o = cards.optJSONObject(idx); int b = o.optInt("b", 1); b = ok ? Math.min(5, b + 1) : 1; o.put("b", b); o.put("due", today() + (ok ? DAYS[b] : 0) + (ok ? 0 : 0));
            if (!ok) { queue.remove(0); queue.add(Math.min(queue.size(), 3), idx); } else queue.remove(0); } catch (Exception e) {}
        save(); review();
    }
}

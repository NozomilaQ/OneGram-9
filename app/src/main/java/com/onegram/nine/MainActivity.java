package com.onegram.nine;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.text.*;
import java.util.*;

public class MainActivity extends Activity {
    int bg = Color.rgb(246,247,251), card = Color.WHITE, ink = Color.rgb(24,27,34),
        muted = Color.rgb(125,130,142), accent = Color.rgb(64,91,190), bubble = Color.rgb(231,236,255);
    boolean dark = false;
    LinearLayout root, body;
    EditText search;
    ArrayList<Chat> chats = new ArrayList<>();
    String profileName = "Даниил", profileStatus = "На связи";
    int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+.5f); }

    static class Msg { String text; boolean mine; Msg(String t, boolean m){text=t;mine=m;} }
    static class Chat {
        String name, preview, time, initials; int color, unread; ArrayList<Msg> msgs = new ArrayList<>();
        Chat(String n,String p,String t,String i,int c,int u){name=n;preview=p;time=t;initials=i;color=c;unread=u;}
    }
    @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(246,247,251)); getWindow().setNavigationBarColor(Color.rgb(246,247,251)); seed(); showChats(); }
    void seed(){
        Chat[] a = {
            new Chat("Самир","Ахах, договорились 😄","16:42","С",0xff6B8ED6,2),
            new Chat("Мама","Не забудь купить хлеб","15:18","М",0xffD58A78,1),
            new Chat("Игровой чат","Даня: кто сегодня в катку?","14:56","ИЧ",0xff8C78C9,5),
            new Chat("Алина","Скинула тебе фотографии","13:20","А",0xffC77FA5,0),
            new Chat("Работа","Накладная уже готова","12:04","Р",0xff6C9D88,0),
            new Chat("Новости технологий","Вышло новое обновление","Вчера","НТ",0xffC28D4F,0),
            new Chat("Друзья","Встречаемся в субботу?","Вчера","Д",0xff639EAA,0),
            new Chat("Избранное","Ссылка на полезную статью","Пн","★",0xffD1A84E,0)
        };
        String[][] samples = {
            {"Привет! Как дела?","Нормально, ты как?","Ахах, договорились 😄"},
            {"Ты сегодня дома?","Да, буду вечером","Не забудь купить хлеб"},
            {"Кто сегодня играет?","Я после 20:00","Даня: кто сегодня в катку?"},
            {"Привет, держи фото","Спасибо!","Скинула тебе фотографии"},
            {"Добрый день","Документы отправил","Накладная уже готова"},
            {"Новости за сегодня","Вышло новое обновление","Вышло новое обновление"},
            {"Есть планы на выходные?","Пока нет","Встречаемся в субботу?"},
            {"Сохраню сюда","Полезная заметка","Ссылка на полезную статью"}
        };
        for(int i=0;i<a.length;i++){ chats.add(a[i]); for(int j=0;j<samples[i].length;j++) a[i].msgs.add(new Msg(samples[i][j],j==1)); }
    }
    GradientDrawable shape(int color,float radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    LinearLayout vertical(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    LinearLayout horizontal(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}
    void base(String title,String subtitle){
        root=vertical(); root.setBackgroundColor(bg); setContentView(root);
        LinearLayout head=vertical(); pad(head,22,18,22,10);
        TextView small=text("ONEGRAM 9  ·  DEMO",11,accent,true); head.addView(small);
        TextView h=text(title,31,ink,true); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(7); head.addView(h,hp);
        if(subtitle!=null){TextView st=text(subtitle,14,muted,false); head.addView(st);}
        root.addView(head);
        body=vertical(); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1); root.addView(body,bp);
    }
    void nav(){
        LinearLayout bar=horizontal(); bar.setBackgroundColor(card); pad(bar,14,8,14,8);
        String[] labels={"Чаты","Контакты","Профиль"};
        for(int i=0;i<3;i++){ final int n=i; TextView v=text(labels[i],13,i==0?accent:muted,true); v.setGravity(Gravity.CENTER); bar.addView(v,new LinearLayout.LayoutParams(0,dp(42),1)); v.setOnClickListener(w->{if(n==0)showChats();else if(n==1)showContacts();else showProfile();});}
        root.addView(bar);
    }
    void showChats(){
        base("Сообщения","Всё важное — рядом");
        LinearLayout searchWrap=vertical(); pad(searchWrap,18,4,18,12);
        search=new EditText(this); search.setSingleLine(true); search.setTextSize(15); search.setHint("Поиск"); search.setCompoundDrawablePadding(dp(8)); search.setPadding(dp(17),dp(12),dp(17),dp(12)); search.setBackground(shape(card,22)); searchWrap.addView(search);
        body.addView(searchWrap);
        ScrollView scroll=new ScrollView(this); LinearLayout list=vertical(); pad(list,12,0,12,12); scroll.addView(list); body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Runnable fill=()->{list.removeAllViews(); String q=search.getText().toString().toLowerCase(); for(Chat c:chats){if(!c.name.toLowerCase().contains(q)&&!c.preview.toLowerCase().contains(q))continue; list.addView(chatRow(c));}};
        fill.run(); search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){} public void onTextChanged(CharSequence s,int st,int before,int count){fill.run();} public void afterTextChanged(Editable e){}});
        nav();
    }
    View chatRow(Chat c){
        LinearLayout row=horizontal(); row.setBackground(shape(card,23)); pad(row,13,12,13,12);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=dp(8); row.setLayoutParams(rp);
        TextView avatar=text(c.initials,17,Color.WHITE,true); avatar.setGravity(Gravity.CENTER); avatar.setBackground(shape(c.color,50)); row.addView(avatar,new LinearLayout.LayoutParams(dp(51),dp(51)));
        LinearLayout mid=vertical(); LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,-2,1); mp.leftMargin=dp(12); row.addView(mid,mp);
        LinearLayout top=horizontal(); top.addView(text(c.name,16,ink,true),new LinearLayout.LayoutParams(0,-2,1)); top.addView(text(c.time,11,muted,false)); mid.addView(top);
        TextView prev=text(c.preview,13,muted,false); prev.setMaxLines(1); prev.setEllipsize(TextUtils.TruncateAt.END); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2); pp.topMargin=dp(5); mid.addView(prev,pp);
        if(c.unread>0){TextView badge=text(""+c.unread,11,Color.WHITE,true); badge.setGravity(Gravity.CENTER); badge.setBackground(shape(accent,30)); row.addView(badge,new LinearLayout.LayoutParams(dp(23),dp(23)));}
        row.setOnClickListener(v->showChat(c)); return row;
    }
    void showChat(Chat c){
        base(c.name,"был(а) недавно");
        LinearLayout messages=vertical(); pad(messages,14,14,14,12);
        ScrollView sc=new ScrollView(this); sc.addView(messages); body.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        for(Msg m:c.msgs) addBubble(messages,m);
        LinearLayout composer=horizontal(); composer.setBackgroundColor(card); pad(composer,12,9,12,9);
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Сообщение"); input.setTextSize(14); input.setBackground(shape(bg,22)); pad(input,14,3,14,3);
        composer.addView(input,new LinearLayout.LayoutParams(0,dp(46),1));
        TextView send=text("➤",21,Color.WHITE,true); send.setGravity(Gravity.CENTER); send.setBackground(shape(accent,30)); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(46),dp(46)); sp.leftMargin=dp(8); composer.addView(send,sp);
        send.setOnClickListener(v->{String s=input.getText().toString().trim();if(!s.isEmpty()){Msg m=new Msg(s,true);c.msgs.add(m);addBubble(messages,m);c.preview=s;c.time="Сейчас";input.setText("");sc.post(()->sc.fullScroll(View.FOCUS_DOWN));}});
        body.addView(composer); TextView back=text("‹  Все чаты",14,accent,true); pad(back,18,8,18,8); root.addView(back,1); back.setOnClickListener(v->showChats());
    }
    void addBubble(LinearLayout list,Msg m){
        TextView t=text(m.text,14,ink,false); pad(t,15,11,15,11); t.setBackground(shape(m.mine?bubble:card,19));
        LinearLayout line=horizontal(); line.setGravity(m.mine?Gravity.RIGHT:Gravity.LEFT); line.addView(t,new LinearLayout.LayoutParams(-2,-2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); list.addView(line,lp);
    }
    void showProfile(){
        base("Профиль","Тестовый аккаунт · данные только на устройстве");
        LinearLayout content=vertical(); content.setGravity(Gravity.CENTER_HORIZONTAL); pad(content,20,22,20,20); body.addView(content);
        TextView av=text("Д",34,Color.WHITE,true); av.setGravity(Gravity.CENTER); av.setBackground(shape(accent,80)); content.addView(av,new LinearLayout.LayoutParams(dp(100),dp(100)));
        TextView name=text(profileName,23,ink,true); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.topMargin=dp(14);content.addView(name,p);
        content.addView(text("@onegram_demo · "+profileStatus,14,muted,false));
        addSetting(content,"Изменить имя","Тестовый профиль",()->{EditText e=new EditText(this);e.setText(profileName);new AlertDialog.Builder(this).setTitle("Имя профиля").setView(e).setPositiveButton("Сохранить",(d,w)->{profileName=e.getText().toString();showProfile();}).setNegativeButton("Отмена",null).show();});
        addSetting(content,"Оформление",dark?"Тёмная тема":"Светлая тема",()->{dark=!dark; if(dark){bg=0xff111318;card=0xff20232b;ink=0xfff3f4f8;muted=0xffa4a9b5;bubble=0xff303c62;}else{bg=0xfff6f7fb;card=Color.WHITE;ink=0xff181b22;muted=0xff7d828e;bubble=0xffe7ecff;} showProfile();});
        addSetting(content,"О приложении","OneGram 9 · тестовая сборка 0.1",()->new AlertDialog.Builder(this).setMessage("Демонстрационный интерфейс. Не подключается к Telegram и не отправляет сообщения в интернет.").setPositiveButton("Понятно",null).show());
        nav();
    }
    void addSetting(LinearLayout parent,String title,String sub,Runnable action){
        LinearLayout r=vertical(); r.setBackground(shape(card,20)); pad(r,16,14,16,14); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);parent.addView(r,p);
        r.addView(text(title,15,ink,true)); r.addView(text(sub,12,muted,false)); r.setOnClickListener(v->action.run());
    }
    void showContacts(){
        base("Контакты","Демо-собеседники");
        LinearLayout l=vertical();pad(l,16,12,16,12);body.addView(l);
        for(Chat c:chats){TextView t=text("●   "+c.name,16,ink,true);pad(t,14,15,14,15);t.setBackground(shape(card,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);l.addView(t,p);t.setOnClickListener(v->showChat(c));}
        nav();
    }
}

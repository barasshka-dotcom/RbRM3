package com.regionmanager.roblox;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.SharedPreferences;
import android.net.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
 final int BG=0xFF0A0D17, PANEL=0xFF171D2D, PANEL2=0xFF202840, TXT=0xFFF4F5FF, MUTED=0xFF9AA5C2, ACC=0xFF9A87FF, GREEN=0xFF62D9A5, AMBER=0xFFFFC56E, RED=0xFFFF7785;
 final ExecutorService pool=Executors.newFixedThreadPool(3);
 final String[] countryNames={"США","Норвегия","Нидерланды","Германия","Франция","Великобритания","Канада","Япония","Швеция","Финляндия","Швейцария","Польша","Испания","Италия","Австралия","Бразилия","Сингапур","Турция","Россия"};
 final String[] countryCodes={"US","NO","NL","DE","FR","GB","CA","JP","SE","FI","CH","PL","ES","IT","AU","BR","SG","TR","RU"};
 final String[] flags={"🇺🇸","🇳🇴","🇳🇱","🇩🇪","🇫🇷","🇬🇧","🇨🇦","🇯🇵","🇸🇪","🇫🇮","🇨🇭","🇵🇱","🇪🇸","🇮🇹","🇦🇺","🇧🇷","🇸🇬","🇹🇷","🇷🇺"};
 SharedPreferences prefs;
 LinearLayout root, content;
 TextView homeVpn, homeIp, homeCountry, homeProvider, homeMatch, lastChecked;
 String ip="—", country="—", code="", provider="—", city="—", region="—";
 String lastResult="Проверка ещё не выполнялась";
 boolean checking=false;
 @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("region_manager",0);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);showHome();}
 int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 TextView t(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
 LinearLayout card(){LinearLayout c=col();c.setBackground(shape(PANEL,18));pad(c,16,15,16,15);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);c.setLayoutParams(p);return c;}
 void heading(LinearLayout c,String s){TextView h=t(s,11,MUTED,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);c.addView(h,p);}
 void frame(String subtitle){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);root=col();pad(root,18,16,18,20);sc.addView(root);setContentView(sc);
  LinearLayout brand=row();TextView mark=t("◈",29,ACC,true);brand.addView(mark);LinearLayout words=col();pad(words,9,0,0,0);words.addView(t("ROBLOX REGION MANAGER",13,TXT,true));words.addView(t("ЛИЧНАЯ ДИАГНОСТИКА",9,MUTED,true));brand.addView(words,new LinearLayout.LayoutParams(0,-2,1));TextView pill=t("v3.0",10,MUTED,true);pill.setBackground(shape(PANEL2,40));pad(pill,10,7,10,7);brand.addView(pill);root.addView(brand);
  TextView sub=t(subtitle,12,MUTED,false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(9);sp.bottomMargin=dp(18);root.addView(sub,sp);}
 void addButton(LinearLayout parent,String title,String desc,Runnable run){LinearLayout item=col();pad(item,0,8,0,8);item.addView(t(title,14,TXT,true));if(desc!=null)item.addView(t(desc,11,MUTED,false));item.setOnClickListener(v->run.run());parent.addView(item);}
 boolean vpn(){try{ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();NetworkCapabilities c=cm.getNetworkCapabilities(n);return c!=null&&c.hasTransport(NetworkCapabilities.TRANSPORT_VPN);}catch(Exception e){return false;}}
 void refreshStatus(){if(homeVpn!=null){boolean v=vpn();homeVpn.setText(v?"● VPN-туннель обнаружен":"○ VPN-туннель не обнаружен");homeVpn.setTextColor(v?GREEN:AMBER);}}
 void showHome(){frame("Проверка VPN, IP-адреса и соответствия выбранной стране");
  LinearLayout hero=card();hero.setBackground(shape(0xFF242044,20));hero.addView(t("ПОДКЛЮЧЕНИЕ",11,0xFFC9C0FF,true));homeVpn=t(vpn()?"● VPN-туннель обнаружен":"○ VPN-туннель не обнаружен",19,TXT,true);LinearLayout.LayoutParams v=new LinearLayout.LayoutParams(-1,-2);v.topMargin=dp(12);hero.addView(homeVpn,v);hero.addView(t("Включи HideMy.name Auto или OpenVPN. Приложение проверяет системный VPN и фактический внешний IP.",12,0xFFD2D0E8,false));root.addView(hero);
  LinearLayout ipcard=card();heading(ipcard,"ВНЕШНИЙ IP");homeIp=t("IP-адрес: "+prefs.getString("ip","ещё не проверен"),17,TXT,true);ipcard.addView(homeIp);homeCountry=t("Страна: "+prefs.getString("country","—"),13,MUTED,false);ipcard.addView(homeCountry);homeProvider=t("Провайдер: "+prefs.getString("provider","—"),12,MUTED,false);ipcard.addView(homeProvider);lastChecked=t(prefs.getString("last","Проверка ещё не выполнялась"),10,MUTED,false);ipcard.addView(lastChecked);root.addView(ipcard);
  Button check=new Button(this);check.setText("ПРОВЕРИТЬ ПОДКЛЮЧЕНИЕ");check.setAllCaps(false);check.setTextColor(-1);check.setBackground(shape(0xFF715CE3,15));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(54));bp.bottomMargin=dp(12);root.addView(check,bp);check.setOnClickListener(vw->checkIp(check));
  LinearLayout target=card();heading(target,"ЦЕЛЕВАЯ СТРАНА");Spinner spinner=new Spinner(this);ArrayList<String> names=new ArrayList<>();for(int i=0;i<countryNames.length;i++)names.add(flags[i]+"  "+countryNames[i]);ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,names){public View getView(int p,View v,android.view.ViewGroup g){TextView q=(TextView)super.getView(p,v,g);q.setTextColor(TXT);q.setTextSize(17);return q;}public View getDropDownView(int p,View v,android.view.ViewGroup g){TextView q=(TextView)super.getDropDownView(p,v,g);q.setTextColor(TXT);q.setBackgroundColor(PANEL);q.setPadding(dp(12),dp(12),dp(12),dp(12));return q;}};a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spinner.setAdapter(a);int saved=prefs.getInt("target",0);spinner.setSelection(Math.max(0,Math.min(saved,countryNames.length-1)));spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?>p){}public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){prefs.edit().putInt("target",pos).apply();updateMatch(pos);}});target.addView(spinner);homeMatch=t("Совпадение IP: ожидает проверки",13,MUTED,false);target.addView(homeMatch);root.addView(target);
  LinearLayout tests=card();heading(tests,"ИНСТРУМЕНТЫ ДИАГНОСТИКИ");addButton(tests,"Тест DNS","Открывает независимый DNS leak test в браузере.",()->open("https://www.dnsleaktest.com/"));addButton(tests,"Тест WebRTC","Открывает проверку WebRTC в браузере.",()->open("https://browserleaks.com/webrtc"));addButton(tests,"Проверка скорости","Открывает тест скорости соединения.",()->open("https://fast.com/"));root.addView(tests);
  LinearLayout rb=card();heading(rb,"СПРАВКА ROBLOX");addButton(rb,"Региональные ограничения","Официальная справка Roblox.",()->open("https://en.help.roblox.com/hc/en-us/articles/41116913453844-Regional-Restrictions-on-Features-and-Content"));addButton(rb,"Чат и проверка возраста","Официальная справка Roblox.",()->open("https://en.help.roblox.com/hc/en-us/articles/43611824582292-How-to-chat-on-Roblox"));addButton(rb,"Обмен предметами","Официальная справка Roblox.",()->open("https://en.help.roblox.com/hc/en-us/articles/203313310-Trading-on-Roblox"));addButton(rb,"Информация аккаунта","Открыть настройки Account Info.",()->open("https://www.roblox.com/my/account#!/info"));root.addView(rb);
  LinearLayout about=card();heading(about,"ПРИВАТНОСТЬ И ОГРАНИЧЕНИЯ");about.addView(t("Нет авторизации Roblox или HideMy.name, нет полей для паролей, нет скрытых служб и разрешений на управление устройством. Для проверки IP запрос отправляется сервису ipwho.is по HTTPS. DNS/WebRTC тестируются на внешних страницах. Выбор страны не изменяет серверный Account Location Roblox.",12,TXT,false));root.addView(about);root.addView(t("Неофициальное приложение. Не связано с Roblox или HideMy.name.",10,MUTED,false));refreshStatus();}
 void updateMatch(int pos){if(homeMatch==null)return;if(code.isEmpty()){homeMatch.setText("Совпадение IP: ожидает проверки");return;}boolean ok=code.equals(countryCodes[pos]);homeMatch.setText(ok?"✓ IP совпадает с выбранной страной":"! IP не совпадает с выбранной страной");homeMatch.setTextColor(ok?GREEN:AMBER);}
 void open(String u){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception e){Toast.makeText(this,"Не удалось открыть ссылку",0).show();}}
 void checkIp(Button button){if(checking)return;checking=true;button.setEnabled(false);button.setText("ПРОВЕРКА…");refreshStatus();pool.execute(()->{String a="—",b="Не определена",c="",d="—",e="—",f="—",err="";try{HttpURLConnection con=(HttpURLConnection)new URL("https://ipwho.is/").openConnection();con.setConnectTimeout(10000);con.setReadTimeout(10000);con.setRequestProperty("Accept","application/json");BufferedReader r=new BufferedReader(new InputStreamReader(con.getInputStream()));StringBuilder sb=new StringBuilder();String line;while((line=r.readLine())!=null)sb.append(line);r.close();con.disconnect();JSONObject j=new JSONObject(sb.toString());if(j.optBoolean("success")){a=j.optString("ip","—");b=j.optString("country","Не определена");c=j.optString("country_code","");d=j.optString("connection", "{}");JSONObject conn=j.optJSONObject("connection");if(conn!=null)d=conn.optString("isp",conn.optString("org","—"));e=j.optString("city","—");f=j.optString("region","—");}else err="Сервис геолокации не вернул результат.";}catch(Exception ex){err="Не удалось проверить IP. Проверь интернет и повтори попытку.";}final String fa=a,fb=b,fc=c,fd=d,fe=e,ff=f,fg=err;runOnUiThread(()->{ip=fa;country=fb;code=fc;provider=fd;city=fe;region=ff;prefs.edit().putString("ip",fa).putString("country",fb).putString("provider",fd).putString("last",new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm",java.util.Locale.getDefault()).format(new java.util.Date())).apply();homeIp.setText("IP-адрес: "+fa);homeCountry.setText("Страна: "+fb+" ("+fc+") · "+fe+", "+ff);homeProvider.setText("Провайдер: "+fd);lastChecked.setText("Последняя проверка: "+prefs.getString("last",""));refreshStatus();updateMatch(prefs.getInt("target",0));if(!fg.isEmpty())new AlertDialog.Builder(this).setTitle("Проверка не завершена").setMessage(fg).setPositiveButton("ОК",null).show();button.setEnabled(true);button.setText("ПРОВЕРИТЬ ПОДКЛЮЧЕНИЕ");checking=false;});});}
 @Override protected void onResume(){super.onResume();refreshStatus();}
 @Override protected void onDestroy(){super.onDestroy();pool.shutdownNow();}
}

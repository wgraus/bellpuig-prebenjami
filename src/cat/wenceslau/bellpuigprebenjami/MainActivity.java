package cat.wenceslau.bellpuigprebenjami;
import android.app.Activity; import android.content.Intent; import android.graphics.Color; import android.graphics.Typeface;
import android.net.Uri; import android.os.Bundle; import android.view.Gravity; import android.view.View;
import android.widget.*;
import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*;
import java.util.regex.*;
public class MainActivity extends Activity {
  static final String BASE="https://www.fcf.cat/ca/competicio/2026-2027/prebenjami-s7/grup-16/";
  String[] tabs={"calendari","resultats","classificacio"}; String[] names={"Calendari","Resultats","Classificació"};
  int tab=1, jornada=11; LinearLayout list; TextView status; Button[] tabBtns=new Button[3]; TextView jorLabel;
  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  TextView tv(String s,float sz,int col,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);t.setTextColor(col);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
  protected void onCreate(Bundle b){super.onCreate(b);
    ScrollView scroll=new ScrollView(this); LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(dp(14),dp(14),dp(14),dp(20)); root.setBackgroundColor(Color.rgb(247,249,252)); scroll.addView(root);
    LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
    ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);head.addView(logo,new LinearLayout.LayoutParams(dp(64),dp(64)));
    LinearLayout ht=new LinearLayout(this);ht.setOrientation(LinearLayout.VERTICAL);ht.setPadding(dp(12),0,0,0);
    ht.addView(tv("Escola Futbol Bellpuig",21,Color.rgb(10,45,110),true));
    ht.addView(tv("Prebenjamí S7 · Grup 16 · FCF 2026-2027",14,Color.DKGRAY,false)); head.addView(ht); root.addView(head);
    LinearLayout tabRow=new LinearLayout(this);tabRow.setPadding(0,dp(14),0,dp(8));
    for(int i=0;i<3;i++){final int k=i;Button btn=new Button(this);btn.setText(names[i]);btn.setOnClickListener(v->{tab=k;load();});tabBtns[i]=btn;
      tabRow.addView(btn,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));}
    root.addView(tabRow);
    LinearLayout jor=new LinearLayout(this);jor.setGravity(Gravity.CENTER);
    Button prev=new Button(this);prev.setText("◀");prev.setOnClickListener(v->{if(jornada>1){jornada--;load();}});
    Button next=new Button(this);next.setText("▶");next.setOnClickListener(v->{if(jornada<30){jornada++;load();}});
    jorLabel=tv("",17,Color.rgb(10,45,110),true);jorLabel.setPadding(dp(16),0,dp(16),0);
    jor.addView(prev);jor.addView(jorLabel);jor.addView(next);root.addView(jor);
    status=tv("",13,Color.GRAY,false);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(8),0,dp(8));root.addView(status);
    list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);root.addView(list);
    Button official=new Button(this);official.setText("Obre la pàgina oficial de la FCF");
    official.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url()))));root.addView(official);
    root.addView(tv("Font: Federació Catalana de Futbol (fcf.cat), dades en directe.",12,Color.GRAY,false));
    setContentView(scroll); load();
  }
  String url(){return BASE+tabs[tab]+"?jornada="+jornada;}
  void load(){jorLabel.setText("Jornada "+jornada);
    for(int i=0;i<3;i++)tabBtns[i].setTextColor(i==tab?Color.rgb(200,16,46):Color.BLACK);
    status.setText("Carregant "+names[tab].toLowerCase()+" de la FCF…");list.removeAllViews();
    final String u=url(); final int myTab=tab;
    new Thread(()->{try{String html=fetch(u);List<String> rows=parse(html,myTab);
      runOnUiThread(()->show(rows));}catch(Exception e){runOnUiThread(()->showError(e));}}).start();
  }
  String fetch(String u)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
    c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestProperty("User-Agent","Mozilla/5.0 (Android) BellpuigPrebenjami/1.0");
    try(InputStream in=c.getInputStream();ByteArrayOutputStream o=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)o.write(buf,0,n);
      return new String(o.toByteArray(),StandardCharsets.UTF_8);}}
  String clean(String s){s=s.replaceAll("(?is)<script.*?</script>"," ").replaceAll("(?is)<style.*?</style>"," ");
    s=s.replaceAll("(?i)<br[^>]*>"," · ").replaceAll("<[^>]+>"," ");
    s=s.replace("&nbsp;"," ").replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").replace("&apos;","'");
    return s.replaceAll("\\s+"," ").trim();}
  List<String> parse(String html,int myTab){List<String> out=new ArrayList<>();
    Matcher tr=Pattern.compile("(?is)<tr[^>]*>(.*?)</tr>").matcher(html);
    while(tr.find()){List<String> cells=new ArrayList<>();
      Matcher td=Pattern.compile("(?is)<t[dh][^>]*>(.*?)</t[dh]>").matcher(tr.group(1));
      while(td.find()){String c=clean(td.group(1));if(!c.isEmpty())cells.add(c);}
      if(cells.size()>=2){String row=String.join("  ·  ",cells);
        if(row.length()>3&&!out.contains(row))out.add(row);}}
    if(out.isEmpty()){ // fallback: línies de text amb equips o marcadors
      String text=clean(html.replaceAll("(?i)</(p|div|li|h\\d)>","\n"));
      for(String line:text.split("\n")){line=line.trim();
        if(line.length()>8&&(line.toUpperCase().contains("BELLPUIG")||line.matches(".*\\d+\\s*-\\s*\\d+.*")))out.add(line);}}
    return out;}
  void show(List<String> rows){list.removeAllViews();
    if(rows.isEmpty()){status.setText("La FCF encara no publica dades d'aquesta jornada en aquesta secció.");
      list.addView(card("Sense dades publicades per a la jornada "+jornada+". Prova una altra jornada o obre la pàgina oficial.",false));return;}
    status.setText(names[tab]+" · Jornada "+jornada+" · "+rows.size()+" files");
    for(String r:rows)list.addView(card(r,r.toUpperCase().contains("BELLPUIG")));}
  void showError(Exception e){status.setText("No s'ha pogut connectar amb fcf.cat.");
    list.addView(card("Sense connexió o error de la FCF. Comprova la connexió i torna-ho a provar canviant de pestanya, o obre la pàgina oficial.",false));}
  View card(String s,boolean bell){TextView t=tv(s,bell?16:14,bell?Color.WHITE:Color.rgb(25,35,55),bell);
    t.setPadding(dp(12),dp(10),dp(12),dp(10));
    android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
    bg.setCornerRadius(dp(10));bg.setColor(bell?Color.rgb(10,70,170):Color.WHITE);
    bg.setStroke(dp(1),bell?Color.rgb(250,200,0):Color.rgb(215,222,235));t.setBackground(bg);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(8));t.setLayoutParams(p);return t;}
}

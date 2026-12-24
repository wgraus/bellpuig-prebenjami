package cat.wenceslau.bellpuigprebenjami;
import android.app.Activity; import android.content.Intent; import android.content.res.Configuration;
import android.graphics.Color; import android.graphics.Typeface; import android.graphics.drawable.GradientDrawable;
import android.net.Uri; import android.os.Bundle; import android.text.SpannableString; import android.text.Spanned;
import android.text.style.StyleSpan; import android.view.Gravity; import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat; import java.util.*;

// Mateix aspecte que la web «Calendari Bellpuig»: verd pitch + daurat, una sola pantalla amb scroll.
public class MainActivity extends Activity {
  static final String BASE="https://www.fcf.cat/ca/competicio/2026-2027/prebenjami-s7/grup-16/";
  static final String BELL="ESCOLA FUTBOL BELLPUIG C.E.";
  boolean dark; int bg,surface,surface2,ink,muted,line,pitch,pitchDark,pitchSoft,gold,goldSoft,retired;
  int jornada, propera, classif=11; LinearLayout root; ScrollView scroll;
  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  void palette(){dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
    if(!dark){bg=0xFFEEF2EC;surface=0xFFFFFFFF;surface2=0xFFF4F7F2;ink=0xFF16241A;muted=0xFF5C6D60;line=0xFFD9E2D7;
      pitch=0xFF1C7A3D;pitchDark=0xFF145C2D;pitchSoft=0xFFE2F2E4;gold=0xFFB8860B;goldSoft=0xFFFDF3D7;retired=0xFF8A938A;}
    else{bg=0xFF0D1510;surface=0xFF16211A;surface2=0xFF1B2920;ink=0xFFE8F0E9;muted=0xFF9DB3A2;line=0xFF2A3D30;
      pitch=0xFF3FAE62;pitchDark=0xFF57C47A;pitchSoft=0xFF1D3626;gold=0xFFE0B84F;goldSoft=0xFF38300F;retired=0xFF77837A;}}
  TextView tv(String s,float sz,int col,int weight){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);
    t.setTextColor(col);t.setTypeface(Typeface.create("sans-serif",weight>=700?Typeface.BOLD:Typeface.NORMAL));
    t.setLineSpacing(0,1.15f);return t;}
  GradientDrawable cardBg(int fill,int stroke,int sw,int radius){GradientDrawable g=new GradientDrawable();
    g.setColor(fill);g.setCornerRadius(dp(radius));if(sw>0)g.setStroke(dp(sw),stroke);return g;}
  GradientDrawable gradBg(int from,int to,int stroke,int sw,int radius){GradientDrawable g=new GradientDrawable(
    GradientDrawable.Orientation.TL_BR,new int[]{from,to});g.setCornerRadius(dp(radius));
    if(sw>0)g.setStroke(dp(sw),stroke);return g;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
  LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
  void margins(View v,int t,int b){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)v.getLayoutParams();
    if(p==null)p=lp(-1,-2);p.setMargins(0,dp(t),0,dp(b));v.setLayoutParams(p);}
  TextView pill(String s,int fill,int col){TextView t=tv(s,11,col,800);t.setGravity(Gravity.CENTER);
    t.setPadding(dp(9),dp(3),dp(9),dp(3));t.setBackground(cardBg(fill,0,0,999));return t;}
  TextView goldPill(){TextView t=pill("BELLPUIG",goldSoft,gold);t.setTextSize(10);
    GradientDrawable g=cardBg(goldSoft,gold,1,999);t.setBackground(g);return t;}
  String pretty(String s){StringBuilder o=new StringBuilder();
    for(String w:s.toLowerCase(Locale.ROOT).split(" ")){if(w.isEmpty())continue;
      if(o.length()>0)o.append(' ');
      o.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));}
    return o.toString().replace("C.e.","C.E.").replace("C.f.","C.F.").replace("F.","F.")
      .replace("d'urgell","d'Urgell").replace(",c",",C");}
  boolean isBell(String s){return s.contains("BELLPUIG");}
  boolean isRetired(String s){return s.startsWith("BALAGUER")||s.startsWith("FUNDACIO");}
  Date parse(String d){try{return new SimpleDateFormat("dd/MM/yyyy",Locale.ROOT).parse(d);}catch(Exception e){return null;}}
  String longDate(String d){Date dt=parse(d);if(dt==null)return d;
    String s=new SimpleDateFormat("EEEE, d 'de' MMMM 'del' yyyy",new Locale("ca","ES")).format(dt);
    return Character.toUpperCase(s.charAt(0))+s.substring(1);}
  String shortDate(String d){Date dt=parse(d);if(dt==null)return d;
    return new SimpleDateFormat("d 'de' MMM",new Locale("ca","ES")).format(dt).replace(".","");}
  int daysTo(String d){Date dt=parse(d);if(dt==null)return 9999;
    Calendar a=Calendar.getInstance(),b=Calendar.getInstance();b.setTime(dt);
    for(Calendar c:new Calendar[]{a,b}){c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);}
    return (int)((b.getTimeInMillis()-a.getTimeInMillis())/86400000L);}
  boolean hasScores(int j){for(String[] m:Data.PARTITS[j-1])if(!m[4].isEmpty())return true;return false;}

  protected void onCreate(Bundle b){super.onCreate(b);palette();
    propera=30;for(int j=1;j<=30;j++)if(daysTo(Data.JORNADES[j-1][0])>=0){propera=j;break;}
    jornada=propera;
    scroll=new ScrollView(this);scroll.setBackgroundColor(bg);
    root=col();root.setPadding(dp(16),dp(20),dp(16),dp(40));scroll.addView(root);
    setContentView(scroll);render();}
  void render(){root.removeAllViews();header();controls(true);jornadaHead();bellCard();matches();
    controls(false);standings();footer();}
  void header(){LinearLayout h=row();h.setGravity(Gravity.CENTER_VERTICAL);
    ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);
    logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
    logo.setBackground(cardBg(Color.WHITE,pitch,2,16));logo.setClipToOutline(true);
    h.addView(logo,lp(dp(64),dp(64)));
    LinearLayout ht=col();ht.setPadding(dp(16),0,0,0);
    TextView eye=tv("FUTBOL 7 · TEMPORADA 2026-2027",13,pitchDark,700);eye.setLetterSpacing(0.08f);ht.addView(eye);
    ht.addView(tv("Prebenjamí S7 · Grup 16",30,ink,850));
    h.addView(ht);root.addView(h);
    TextView sub=tv("Calendari, resultats i classificació de l'Escola Futbol Bellpuig — s'obre a la propera jornada, i amb «← Anterior» pots tirar enrere fins a la Jornada 1 per veure els marcadors.",15,muted,400);
    margins(sub,10,0);root.addView(sub);}
  Button btn(String s,boolean enabled,Runnable r){Button b=new Button(this);b.setText(s);b.setTextSize(15);
    b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setTextColor(ink);b.setAllCaps(false);
    b.setBackground(cardBg(surface,line,1,12));b.setMinHeight(dp(44));b.setPadding(dp(14),dp(8),dp(14),dp(8));
    b.setEnabled(enabled);if(!enabled)b.setAlpha(0.4f);b.setOnClickListener(v->r.run());return b;}
  void go(int j){jornada=Math.max(1,Math.min(30,j));render();scroll.post(()->scroll.smoothScrollTo(0,0));}
  void controls(boolean top){LinearLayout c=row();c.setGravity(Gravity.CENTER_VERTICAL);
    margins(c,top?18:26,4);
    c.addView(btn("← Anterior",jornada>1,()->go(jornada-1)));
    Spinner sp=new Spinner(this);List<String> labels=new ArrayList<>();
    for(int j=1;j<=30;j++){String l="Jornada "+j+" · "+shortDate(Data.JORNADES[j-1][0]);
      if(j==propera)l+=" (propera)";else if(hasScores(j))l+=" · resultats";labels.add(l);}
    ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,labels);
    ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);sp.setAdapter(ad);
    sp.setSelection(jornada-1);sp.setBackground(cardBg(surface,line,1,12));sp.setMinimumHeight(dp(44));
    final boolean[] first={true};
    sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
      public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
        if(v instanceof TextView){((TextView)v).setTextColor(ink);((TextView)v).setTextSize(15);
          ((TextView)v).setTypeface(Typeface.create("sans-serif",Typeface.BOLD));}
        if(first[0]){first[0]=false;return;} if(pos+1!=jornada)go(pos+1);}
      public void onNothingSelected(AdapterView<?> p){}});
    LinearLayout.LayoutParams spLp=lp(0,-2);spLp.weight=1;spLp.setMargins(dp(10),0,dp(10),0);
    c.addView(sp,spLp);
    c.addView(btn("Següent →",jornada<30,()->go(jornada+1)));
    root.addView(c);
    if(jornada!=propera){Button t=btn("Torna a la propera jornada",true,()->go(propera));
      t.setBackground(cardBg(pitch,pitch,1,12));t.setTextColor(Color.WHITE);margins(t,6,4);root.addView(t);}}
  void jornadaHead(){LinearLayout h=row();h.setGravity(Gravity.CENTER_VERTICAL);margins(h,22,4);
    h.addView(tv("Jornada "+jornada,25,ink,850));
    String badge;int fill;
    if(jornada==propera){int d=daysTo(Data.JORNADES[jornada-1][0]);
      badge=d<=0?"Aquest cap de setmana":d==1?"Propera · demà":"Propera · en "+d+" dies";fill=pitch;}
    else if(hasScores(jornada)){badge="Jornada passada · resultats";fill=retired;}
    else{badge="Jornada futura";fill=retired;}
    TextView p=pill(badge,fill,Color.WHITE);p.setTextSize(12);
    LinearLayout.LayoutParams pp=lp(-2,-2);pp.setMargins(dp(12),0,0,0);h.addView(p,pp);root.addView(h);
    Date sun=parse(Data.JORNADES[jornada-1][0]);Calendar cal=Calendar.getInstance();cal.setTime(sun);
    cal.add(Calendar.DAY_OF_MONTH,-1);
    String sat=new SimpleDateFormat("d 'de' MMMM",new Locale("ca","ES")).format(cal.getTime());
    String sunS=new SimpleDateFormat("d 'de' MMMM 'del' yyyy",new Locale("ca","ES")).format(sun);
    String txt="Cap de setmana del "+sat+" i "+sunS+" · "+(jornada<=15?"Primera volta":"Segona volta");
    TextView w=tv(txt,15,muted,400);margins(w,0,14);root.addView(w);}
  String[] bellMatch(){for(String[] m:Data.PARTITS[jornada-1])if(isBell(m[0])||isBell(m[1]))return m;return null;}
  void bellCard(){LinearLayout c=col();c.setPadding(dp(18),dp(16),dp(18),dp(16));
    c.setBackground(gradBg(pitchSoft,surface,pitch,2,16));margins(c,0,22);c.setElevation(dp(2));
    String[] m=bellMatch();boolean descansa=isBell(Data.JORNADES[jornada-1][1]);
    LinearLayout lab=row();lab.setGravity(Gravity.CENTER_VERTICAL);
    ImageView mini=new ImageView(this);mini.setImageResource(R.drawable.logo);
    mini.setScaleType(ImageView.ScaleType.CENTER_CROP);mini.setClipToOutline(true);
    lab.addView(mini,lp(dp(22),dp(22)));
    String label=descansa?"EL BELLPUIG DESCANSA":(m!=null&&!m[4].isEmpty()?"RESULTAT DEL BELLPUIG":"PARTIT DEL BELLPUIG");
    TextView lt=tv(label,12,pitchDark,800);lt.setLetterSpacing(0.09f);lt.setPadding(dp(8),0,0,0);
    lab.addView(lt);c.addView(lab);
    if(descansa){c.addView(tv("Escola Futbol Bellpuig C.E. no juga aquesta jornada",19,ink,700));
      c.addView(tv("Li toca descansar a la Jornada "+jornada+".",15,muted,400));root.addView(c);return;}
    if(m==null){c.addView(tv("El Bellpuig no apareix en cap partit d'aquesta jornada a la FCF.",17,ink,700));
      root.addView(c);return;}
    TextView line1=tv(pretty(m[0])+"  vs  "+pretty(m[1]),19,ink,700);margins(line1,8,0);c.addView(line1);
    if(!m[4].isEmpty()){LinearLayout sr=row();sr.setGravity(Gravity.CENTER_VERTICAL);margins(sr,4,0);
      sr.addView(tv(m[4],38,pitchDark,850));
      String[] g=m[4].split(" – ");int gh=Integer.parseInt(g[0].trim()),ga=Integer.parseInt(g[1].trim());
      int mine=isBell(m[0])?gh:ga,theirs=isBell(m[0])?ga:gh;
      String out=mine>theirs?"VICTÒRIA":mine<theirs?"DERROTA":"EMPAT";
      int fill=mine>theirs?pitch:mine<theirs?retired:gold;
      TextView p=pill(out,fill,Color.WHITE);LinearLayout.LayoutParams pp=lp(-2,-2);
      pp.setMargins(dp(14),0,0,0);sr.addView(p,pp);c.addView(sr);}
    if(m[2].isEmpty()){c.addView(tv("No es juga: el rival és un equip retirat a la FCF, sense data ni resultat.",15,muted,400));}
    else{int d=daysTo(m[2]);String rel=d==0?" · avui":d==1?" · demà":d>1?" · en "+d+" dies":"";
      String when=longDate(m[2])+" a les "+m[3]+" h"+rel+(isBell(m[0])?" · a casa":" · a fora");
      TextView w=tv(when,15,muted,400);margins(w,6,0);c.addView(w);}
    root.addView(c);}
  void matches(){List<String[]> ms=new ArrayList<>(Arrays.asList(Data.PARTITS[jornada-1]));
    ms.sort((a,b)->{if(a[2].isEmpty()&&b[2].isEmpty())return 0;if(a[2].isEmpty())return 1;if(b[2].isEmpty())return -1;
      int c=a[2].substring(6).compareTo(b[2].substring(6));if(c!=0)return c;
      c=a[2].substring(3,5).compareTo(b[2].substring(3,5));if(c!=0)return c;
      c=a[2].substring(0,2).compareTo(b[2].substring(0,2));if(c!=0)return c;return a[3].compareTo(b[3]);});
    String day=null;
    for(String[] m:ms){String d=m[2].isEmpty()?"SENSE DATA · EQUIP RETIRAT":longDate(m[2]).toUpperCase(new Locale("ca","ES"));
      if(!d.equals(day)){day=d;TextView t=tv(d,13,muted,800);t.setLetterSpacing(0.07f);
        margins(t,20,10);root.addView(t);}
      root.addView(matchCard(m));}
    if(jornada==8){TextView n=tv("El Balaguer i el Joventut Mollerussa, equips retirats, no apareixen en cap partit d'aquesta jornada a la FCF.",15,muted,400);
      n.setPadding(dp(16),dp(12),dp(16),dp(12));n.setBackground(cardBg(surface2,line,1,14));
      margins(n,10,0);root.addView(n);}
    String desc=Data.JORNADES[jornada-1][1];boolean bellDesc=isBell(desc);
    LinearLayout dc=row();dc.setGravity(Gravity.CENTER_VERTICAL);dc.setPadding(dp(16),dp(12),dp(16),dp(12));
    dc.setBackground(bellDesc?gradBg(pitchSoft,surface,pitch,2,14):cardBg(surface2,line,1,14));
    margins(dc,10,0);
    dc.addView(tv("Descansa: "+pretty(desc),15,bellDesc?ink:muted,bellDesc?700:400));
    if(bellDesc){TextView p=goldPill();LinearLayout.LayoutParams pp=lp(-2,-2);pp.setMargins(dp(10),0,0,0);dc.addView(p,pp);}
    root.addView(dc);}
  View matchCard(String[] m){boolean bell=isBell(m[0])||isBell(m[1]);
    boolean noDate=m[2].isEmpty();boolean score=!m[4].isEmpty();
    LinearLayout c=row();c.setGravity(Gravity.CENTER_VERTICAL);c.setPadding(dp(16),dp(13),dp(16),dp(13));
    c.setBackground(bell?gradBg(pitchSoft,surface,pitch,2,14):cardBg(surface,line,1,14));
    if(noDate)c.setAlpha(0.72f);else c.setElevation(dp(1));margins(c,0,10);
    LinearLayout chip=col();chip.setGravity(Gravity.CENTER);chip.setPadding(dp(2),dp(7),dp(2),dp(7));
    int chipBg=bell?pitch:score?ink:surface2;int chipCol=bell||score?Color.WHITE:ink;
    chip.setBackground(cardBg(chipBg,line,bell||score?0:1,10));
    String main=score?m[4]:noDate?"—":m[3];
    String micro=score?"RESULTAT":noDate?"SENSE HORA":"HORES";
    TextView mt=tv(main,score?18:16,chipCol,800);mt.setGravity(Gravity.CENTER);chip.addView(mt);
    TextView mc=tv(micro,10,bell?0xFFD9F2DF:score?(dark?0xFF16241A:0xFFE8F0E9):muted,700);
    mc.setGravity(Gravity.CENTER);chip.addView(mc);
    c.addView(chip,lp(dp(score?72:58),-2));
    LinearLayout teams=col();teams.setPadding(dp(14),0,0,0);
    int gh=-1,ga=-1;if(score){String[] g=m[4].split(" – ");gh=Integer.parseInt(g[0].trim());ga=Integer.parseInt(g[1].trim());}
    teams.addView(teamLine(m[0],"LOCAL",score&&gh>ga,score&&gh<ga));
    TextView contra=tv("contra",12,muted,700);margins(contra,1,1);teams.addView(contra);
    teams.addView(teamLine(m[1],"VISITANT",score&&ga>gh,score&&ga<gh));
    if(score)teams.addView(tv("Jugat a les "+m[3]+" h",13,muted,400));
    LinearLayout.LayoutParams tp=lp(0,-2);tp.weight=1;c.addView(teams,tp);return c;}
  View teamLine(String team,String role,boolean winner,boolean loser){LinearLayout l=row();
    l.setGravity(Gravity.CENTER_VERTICAL);boolean bell=isBell(team);
    int col=bell?pitchDark:loser?muted:ink;int w=bell||winner?800:650;
    TextView name=tv(pretty(team),16,col,w);l.addView(name);
    TextView r=tv(role,11,muted,700);r.setPadding(dp(8),0,0,0);l.addView(r);
    if(bell){TextView p=goldPill();LinearLayout.LayoutParams pp=lp(-2,-2);pp.setMargins(dp(8),0,0,0);l.addView(p,pp);}
    if(isRetired(team)){TextView p=pill("RETIRAT",Color.TRANSPARENT,retired);p.setTextSize(10);
      p.setBackground(cardBg(Color.TRANSPARENT,retired,1,999));
      LinearLayout.LayoutParams pp=lp(-2,-2);pp.setMargins(dp(8),0,0,0);l.addView(p,pp);}
    return l;}
  void standings(){LinearLayout h=row();h.setGravity(Gravity.CENTER_VERTICAL);margins(h,34,12);
    h.addView(tv("Classificació",25,ink,850));
    LinearLayout seg=row();seg.setPadding(dp(3),dp(3),dp(3),dp(3));
    seg.setBackground(cardBg(surface2,line,1,999));
    for(int n:new int[]{10,11}){Button b=new Button(this);b.setText("Després de la J"+n);
      b.setTextSize(13);b.setAllCaps(false);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
      b.setMinHeight(dp(38));b.setPadding(dp(14),dp(6),dp(14),dp(6));
      boolean sel=classif==n;b.setTextColor(sel?Color.WHITE:muted);
      b.setBackground(cardBg(sel?pitch:Color.TRANSPARENT,0,0,999));
      final int nn=n;b.setOnClickListener(v->{classif=nn;render();});seg.addView(b);}
    LinearLayout.LayoutParams sp=lp(-2,-2);sp.setMargins(dp(12),0,0,0);h.addView(seg,sp);root.addView(h);
    LinearLayout table=col();table.setBackground(cardBg(surface,line,1,16));
    table.setClipToOutline(true);table.setElevation(dp(2));margins(table,0,0);
    boolean wide=getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density>=560;
    table.addView(classRow(new String[]{"P","Equip","Pts","J","G","E","P","F–C","Últims"},true,wide,false,0));
    String[][] rows=classif==10?Data.CLASSIF10:Data.CLASSIF11;
    for(int i=0;i<rows.length;i++){String[] r=rows[i];
      String[] cells={String.valueOf(i+1),pretty(r[0]),r[1],r[2],r[3],r[4],r[5],r[6]+"–"+r[7],r[8]};
      table.addView(classRow(cells,false,wide,isBell(r[0]),i));}
    root.addView(table);
    TextView note=tv("Després de la Jornada "+classif+", l'Escola Futbol Bellpuig és 8a amb 10 punts. Els equips retirats (Balaguer i Joventut Mollerussa B) no surten a la classificació de la FCF.",13,muted,400);
    margins(note,10,0);root.addView(note);}
  View classRow(String[] cells,boolean head,boolean wide,boolean bell,int idx){
    LinearLayout r=row();r.setGravity(Gravity.CENTER_VERTICAL);
    r.setPadding(dp(4),dp(head?8:9),dp(4),dp(head?8:9));
    if(head)r.setBackgroundColor(surface2);
    else if(bell)r.setBackground(gradBg(pitchSoft,surface,0,0,0));
    float[] weights={0.45f,3.2f,0.7f,0.5f,0.5f,0.5f,0.5f,0.9f,1.5f};
    for(int i=0;i<cells.length;i++){if(i==7&&!wide)continue;
      View cell;
      if(i==8&&!head){LinearLayout f=row();f.setGravity(Gravity.CENTER);
        for(char ch:cells[i].toCharArray()){int fill=ch=='G'?pitch:ch=='E'?gold:0xFFB3402E;
          TextView c=tv(String.valueOf(ch),9,Color.WHITE,850);c.setGravity(Gravity.CENTER);
          c.setBackground(cardBg(fill,0,0,999));
          LinearLayout.LayoutParams cp=lp(dp(17),dp(17));cp.setMargins(dp(1),0,dp(1),0);f.addView(c,cp);}
        cell=f;}
      else{int col=head?muted:bell?pitchDark:ink;
        int w=head?800:i==0||i==2?850:bell?750:620;
        TextView t=tv(cells[i],head?11:i==1?13:14,col,w);
        t.setGravity(i==1?Gravity.START:Gravity.CENTER);
        if(i==1)t.setPadding(dp(6),0,0,0);
        if(i==1&&bell){LinearLayout ll=row();ll.setGravity(Gravity.CENTER_VERTICAL);ll.addView(t);
          TextView p=goldPill();LinearLayout.LayoutParams pp=lp(-2,-2);pp.setMargins(dp(6),0,0,0);
          ll.addView(p,pp);cell=ll;}else cell=t;}
      LinearLayout.LayoutParams cp=lp(0,-2);cp.weight=weights[i];r.addView(cell,cp);}
    if(!head){LinearLayout wrap=col();wrap.addView(r);
      View div=new View(this);div.setBackgroundColor(bell?pitch:line);
      wrap.addView(div,lp(-1,dp(bell?2:1)));return wrap;}
    return r;}
  void footer(){View div=new View(this);div.setBackgroundColor(line);margins(div,30,16);
    root.addView(div,lp(-1,dp(1)));
    root.addView(tv("Dades de la Federació Catalana de Futbol, consultades el 24 de desembre de 2026: calendari de les jornades 1 a 30, resultats de les jornades 1 a 11 i classificació després de les jornades 10 i 11. Els horaris poden canviar: confirma'ls sempre a la font oficial.",14,muted,400));
    String[][] links={{"Calendari de la Jornada "+jornada+" a fcf.cat ↗",BASE+"calendari?jornada="+jornada},
      {"Resultats de la Jornada "+jornada+" a fcf.cat ↗",BASE+"resultats?jornada="+jornada},
      {"Classificació després de la Jornada "+classif+" a fcf.cat ↗",BASE+"classificacio?jornada="+classif}};
    for(String[] l:links){TextView t=tv(l[0],14,pitchDark,650);margins(t,8,0);
      t.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(l[1]))));root.addView(t);}
    TextView last=tv("Els partits contra equips marcats com a «retirat» no tenen data ni hora a la FCF.",14,muted,400);
    margins(last,8,0);root.addView(last);}
}

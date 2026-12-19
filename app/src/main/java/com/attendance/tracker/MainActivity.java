package com.attendance.tracker;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.Color;import android.view.*;import android.widget.*;import org.json.*;import java.util.*;import java.text.*;import java.io.*;
public class MainActivity extends Activity {
 JSONArray students; JSONObject records; LinearLayout root,body; String day=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()), filter="All classes"; int tab=4; 
 public void onCreate(Bundle b){super.onCreate(b);if(b!=null){day=b.getString("day",day);tab=b.getInt("tab",4);search=b.getString("search","");filter=b.getString("filter",filter);}try{students=new JSONArray(getPreferences(0).getString("students","[]"));records=new JSONObject(getPreferences(0).getString("records","{}"));}catch(Exception e){students=new JSONArray();records=new JSONObject();}show();}
 void save(){getPreferences(0).edit().putString("students",students.toString()).putString("records",records.toString()).apply();}
 boolean dark; int bg,fg,muted,surface,primary; String search=""; int minRate=75; JSONObject previous=null; String previousDay="";
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 android.graphics.drawable.GradientDrawable round(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),dark?0x40FFFFFF:0xDFFFFFFF);return d;}
 void theme(){dark=(getResources().getConfiguration().uiMode&48)==32;bg=Color.parseColor(dark?"#10152B":"#E8EDFF");fg=Color.parseColor(dark?"#F0F4F9":"#1B2533");muted=Color.parseColor(dark?"#AFBCC9":"#64748B");surface=Color.parseColor(dark?"#992C3655":"#BFFFFFFF");primary=Color.parseColor(dark?"#B6C5FF":"#5145C8");minRate=getPreferences(0).getInt("minRate",75);}
 void text(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(size<=14?muted:fg);t.setTypeface(android.graphics.Typeface.create(size>=18?"sans-serif-medium":"sans-serif",0));t.setLetterSpacing(size>=20?-0.025f:0.01f);t.setPadding(dp(8),dp(10),dp(8),dp(7));l.addView(t);}
 LinearLayout card(LinearLayout host){LinearLayout c=column();c.setPadding(dp(16),dp(12),dp(16),dp(12));c.setBackground(round(surface,24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));host.addView(c,p);return c;}
 void progress(LinearLayout host,int value){ProgressBar b=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);b.setMax(100);b.setProgress(Math.min(100,Math.max(0,value)));b.setProgressTintList(android.content.res.ColorStateList.valueOf(primary));host.addView(b,new LinearLayout.LayoutParams(-1,dp(8)));}
 void beforeMark(){try{previous=new JSONObject(records.toString());previousDay=day;}catch(Exception e){previous=null;}}
 Button pill(String title,boolean active,Runnable run){Button b=new Button(this);b.setAllCaps(false);b.setText(title);b.setTextSize(12);b.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));b.setLetterSpacing(0.01f);b.setStateListAnimator(null);b.setMinWidth(0);b.setMinimumWidth(0);b.setTextColor(active?Color.WHITE:fg);b.setPadding(dp(6),0,dp(6),0);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22000000),round(active?Color.parseColor(title.equals("Present")?"#087F68":title.equals("Absent")?"#B93656":title.equals("Late")?"#986000":"#5145C8"):surface,13),null));b.setOnClickListener(v->run.run());return b;}
 void button(LinearLayout l,String s,Runnable r){Button b=pill(s,false,r);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.setMargins(0,dp(4),0,dp(4));l.addView(b,p);}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 boolean visible(JSONObject s){return (filter.equals("All classes")||filter.equals(s.optString("class"))) && (s.optString("name")+" "+s.optString("roll")).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));}
 String status(String id,String d){JSONObject r=records.optJSONObject(d);return r==null?"":r.optString(id);}
 void mark(String id,String value){try{JSONObject r=records.optJSONObject(day);if(r==null){r=new JSONObject();records.put(day,r);}r.put(id,value);}catch(Exception e){toast(e.toString());}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void show(){theme();root=column();root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,dark?new int[]{0xFF10152B,0xFF293057,0xFF153C49}:new int[]{0xFFF8F9FD,0xFFF1EEFF,0xFFF8F9FD}));getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);root.setPadding(dp(16),dp(8),dp(16),dp(8));if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets x=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(dp(16)+x.left,dp(8)+x.top,dp(16)+x.right,dp(8)+x.bottom);return i;});setContentView(root);text(root,"ATTENDANCE / TRACKER",12);text(root,new String[]{"Attendance","Students","Insights","Settings","Overview","Calendar"}[tab],32);TreeSet<String> cs=new TreeSet<>();for(int i=0;i<students.length();i++)cs.add(students.optJSONObject(i).optString("class"));ArrayList<String> options=new ArrayList<>();options.add("All classes");options.addAll(cs);Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options));sp.setSelection(Math.max(0,options.indexOf(filter)));sp.setBackground(round(surface,16));if(tab<3)root.addView(sp,new LinearLayout.LayoutParams(-1,dp(48)));if(tab<3)button(root,search.isEmpty()?"Search students":"Clear search",()->{if(!search.isEmpty()){search="";show();return;}EditText e=new EditText(this);e.setSingleLine(true);e.setHint("Name or roll number");new AlertDialog.Builder(this).setTitle("Find student").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Search",(d,w)->{search=e.getText().toString().trim();show();}).show();});sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int p,long id){if(!filter.equals(options.get(p))){filter=options.get(p);show();}}});ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=column();scroll.addView(body);if(tab==4){dashboard();}else if(tab==5){calendar();}else if(tab==3){LinearLayout settings=card(body);text(settings,"Preferences",22);button(settings,"Minimum attendance: "+minRate+"%",()->{EditText e=new EditText(this);e.setInputType(2);e.setText(""+minRate);new AlertDialog.Builder(this).setTitle("Attendance target (0–100)").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{try{int n=Integer.parseInt(e.getText().toString());if(n<0||n>100)throw new Exception();getPreferences(0).edit().putInt("minRate",n).apply();show();}catch(Exception ex){toast("Enter 0 to 100");}}).show();});text(settings,"Data & backup",20);button(settings,"Save JSON backup",()->document(BACKUP));button(settings,"Restore from file",()->document(RESTORE));text(settings,"Backups contain unencrypted student records. Keep them private.",14);text(settings,"Offline storage • Late counts as present",14);}else if(tab==1){button(body,"+ Add student",()->edit(null));}else{button(body,(tab==2?"Report month: "+day.substring(0,7):"Date: "+day),()->{String[] d=day.split("-");new DatePickerDialog(this,(v,y,m,k)->{day=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,k);show();},Integer.parseInt(d[0]),Integer.parseInt(d[1])-1,Integer.parseInt(d[2])).show();});}if(tab==0){int p=0,a=0,l=0,n=0;for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(!visible(s))continue;n++;switch(status(s.optString("id"),day)){case "P":p++;break;case "A":a++;break;case "L":l++;break;}}LinearLayout summary=card(body);text(summary,"Daily overview",22);text(summary,(p+a+l)+" / "+n+" marked",28);text(summary,"Present "+p+"   •   Absent "+a+"   •   Late "+l,14);progress(summary,n==0?0:(p+a+l)*100/n);button(body,"Mark all present",()->{beforeMark();for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(visible(s))mark(s.optString("id"),"P");}save();show();});if(previous!=null&&day.equals(previousDay))button(body,"Undo last attendance change",()->{records=previous;previous=null;save();show();});}if(tab==2){analytics();LinearLayout reports=card(body);text(reports,"Monthly reports",20);text(reports,"Includes students matching your filters",14);button(reports,"Save PDF",()->document(PDF));button(reports,"Save Excel workbook",()->document(EXCEL));button(reports,"Export CSV",()->export());}if(tab<3)for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(!visible(s))continue;String id=s.optString("id");LinearLayout item=card(body);text(item,s.optString("name")+"   •   "+s.optString("class"),18);text(item,"Roll "+s.optString("roll"),13);if(tab==0){LinearLayout row=new LinearLayout(this);item.addView(row);for(String k:new String[]{"P","A","L"}){Button b=pill(k.equals("P")?"Present":k.equals("A")?"Absent":"Late",status(id,day).equals(k),()->{beforeMark();mark(id,k);save();show();});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(2),0,dp(2),0);row.addView(b,lp);}}else if(tab==1){button(item,"View profile",()->profile(s));button(item,"Edit",()->edit(s));button(item,"Remove",()->new AlertDialog.Builder(this).setMessage("Remove student and attendance history?").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{for(int j=0;j<students.length();j++)if(students.optJSONObject(j).optString("id").equals(id)){students.remove(j);break;}Iterator<String> it=records.keys();while(it.hasNext())records.optJSONObject(it.next()).remove(id);filter="All classes";previous=null;save();show();}).show());}else{int[] r=report(id);int n=r[0]+r[1]+r[2];double pct=n==0?0:100.0*(r[0]+r[2])/n;text(item,"Present "+r[0]+"   Absent "+r[1]+"   Late "+r[2],14);text(item,n==0?"No records":String.format(Locale.US,"%.1f%%",pct)+(pct<minRate?" • Below target":""),18);progress(item,(int)Math.round(pct));}}if(tab<3&&students.length()==0)text(body,"Add students using the Students tab.",16);LinearLayout nav=new LinearLayout(this);nav.setBackground(round(surface,24));nav.setPadding(dp(4),dp(4),dp(4),dp(4));root.addView(nav);String[] names={"Home","Mark","Students","Insights","Settings"};int[] tabs={4,0,1,2,3};for(int i=0;i<names.length;i++){final int idx=tabs[i];nav.addView(pill(names[i],tab==idx,()->{tab=idx;show();}),new LinearLayout.LayoutParams(0,dp(54),1));}}

 void dashboard(){LinearLayout hero=card(body);hero.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xFF8171F5,0xFF5145C8}));hero.getBackground().setTintList(null);((android.graphics.drawable.GradientDrawable)hero.getBackground()).setCornerRadius(dp(24));TextView h=new TextView(this);h.setText("Your classroom, at a glance");h.setTextColor(Color.WHITE);h.setTextSize(24);h.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));h.setPadding(dp(8),dp(16),dp(8),dp(16));hero.addView(h);int p=0,a=0,l=0;for(int i=0;i<students.length();i++){switch(status(students.optJSONObject(i).optString("id"),day)){case "P":p++;break;case "A":a++;break;case "L":l++;break;}}LinearLayout stats=card(body);text(stats,"Daily attendance · "+day,20);ring(stats,p+l,p+a+l);text(stats,students.length()+" students  •  "+p+" present  •  "+a+" absent  •  "+l+" late",14);button(body,"Take attendance",()->{tab=0;show();});button(body,"Attendance calendar",()->{tab=5;show();});button(body,"Monthly insights",()->{tab=2;show();});button(body,"Manage students",()->{tab=1;show();});}
 void ring(LinearLayout host,int yes,int total){final int pct=total==0?0:Math.round(100f*yes/total);View v=new View(this){protected void onDraw(android.graphics.Canvas c){super.onDraw(c);android.graphics.Paint p=new android.graphics.Paint(3);float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-dp(18);p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(dp(10));p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setColor(dark?0xFF424966:0xFFE8E5F8);c.drawCircle(x,y,r,p);p.setColor(primary);c.drawArc(x-r,y-r,x+r,y+r,-90,3.6f*pct,false,p);p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(fg);p.setTextAlign(android.graphics.Paint.Align.CENTER);p.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));p.setTextSize(dp(32));c.drawText(total==0?"—":pct+"%",x,y+dp(8),p);p.setTextSize(dp(12));p.setColor(muted);c.drawText("Attendance",x,y+dp(29),p);}};host.addView(v,new LinearLayout.LayoutParams(-1,dp(180)));}
 void analytics(){int yes=0,total=0;for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(!visible(s))continue;int[] r=report(s.optString("id"));yes+=r[0]+r[2];total+=r[0]+r[1]+r[2];}LinearLayout c=card(body);text(c,"Monthly attendance",20);ring(c,yes,total);text(c,total+" recorded attendance entries",14);text(c,"Last 7 days",18);Calendar cal=Calendar.getInstance();try{cal.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(day));}catch(Exception e){}cal.add(Calendar.DATE,-6);for(int k=0;k<7;k++){String d=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cal.getTime());int n=0,p=0;for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(!visible(s))continue;String st=status(s.optString("id"),d);if(!st.isEmpty())n++;if(st.equals("P")||st.equals("L"))p++;}text(c,d.substring(5)+"   "+(n==0?"No records":Math.round(100f*p/n)+"%"),13);progress(c,n==0?0:Math.round(100f*p/n));cal.add(Calendar.DATE,1);}}
 void calendar(){Calendar cal=Calendar.getInstance();try{cal.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(day));}catch(Exception e){}cal.set(Calendar.DAY_OF_MONTH,1);final Calendar month=(Calendar)cal.clone();LinearLayout c=card(body);LinearLayout controls=new LinearLayout(this);c.addView(controls);controls.addView(pill("‹",false,()->moveMonth(-1)),new LinearLayout.LayoutParams(0,dp(48),1));TextView title=new TextView(this);title.setText(new SimpleDateFormat("MMMM yyyy",Locale.US).format(cal.getTime()));title.setTextColor(fg);title.setGravity(17);controls.addView(title,new LinearLayout.LayoutParams(0,dp(48),4));controls.addView(pill("›",false,()->moveMonth(1)),new LinearLayout.LayoutParams(0,dp(48),1));LinearLayout labels=new LinearLayout(this);c.addView(labels);for(String w:new String[]{"S","M","T","W","T","F","S"}){TextView t=new TextView(this);t.setText(w);t.setTextColor(muted);t.setGravity(17);labels.addView(t,new LinearLayout.LayoutParams(0,dp(32),1));}int offset=cal.get(Calendar.DAY_OF_WEEK)-1,max=cal.getActualMaximum(Calendar.DAY_OF_MONTH);for(int row=0;row<6;row++){LinearLayout line=new LinearLayout(this);c.addView(line);for(int col=0;col<7;col++){int num=row*7+col-offset+1;if(num<1||num>max){line.addView(new View(this),new LinearLayout.LayoutParams(0,dp(42),1));continue;}String d=String.format(Locale.US,"%04d-%02d-%02d",month.get(Calendar.YEAR),month.get(Calendar.MONTH)+1,num);Button b=pill(""+num,records.has(d),()->{day=d;tab=0;show();});line.addView(b,new LinearLayout.LayoutParams(0,dp(42),1));}}text(c,"Violet dates contain attendance records. Tap a date to open attendance.",14);button(body,"Back to overview",()->{tab=4;show();});}
 void moveMonth(int delta){Calendar c=Calendar.getInstance();try{c.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(day));}catch(Exception e){}c.set(Calendar.DAY_OF_MONTH,1);c.add(Calendar.MONTH,delta);day=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());show();}
 void profile(JSONObject s){ScrollView scroll=new ScrollView(this);LinearLayout box=column();box.setPadding(dp(16),dp(12),dp(16),dp(12));box.setBackgroundColor(bg);scroll.addView(box);text(box,s.optString("name"),26);text(box,"Roll "+s.optString("roll")+"  •  "+s.optString("class"),14);int[] r=report(s.optString("id"));ring(box,r[0]+r[2],r[0]+r[1]+r[2]);text(box,"Present "+r[0]+"   Absent "+r[1]+"   Late "+r[2],14);text(box,"Attendance history",20);ArrayList<String> dates=new ArrayList<>();Iterator<String> it=records.keys();while(it.hasNext())dates.add(it.next());Collections.sort(dates,Collections.reverseOrder());for(String d:dates){String st=status(s.optString("id"),d);if(!st.isEmpty())text(box,d+"   •   "+(st.equals("P")?"Present":st.equals("A")?"Absent":"Late"),14);}new AlertDialog.Builder(this).setView(scroll).setPositiveButton("Close",null).show();}
 void edit(JSONObject s){LinearLayout box=column();EditText name=new EditText(this),roll=new EditText(this),cl=new EditText(this);name.setHint("Full name");roll.setHint("Roll number");cl.setHint("Class / division");box.addView(name);box.addView(roll);box.addView(cl);if(s!=null){name.setText(s.optString("name"));roll.setText(s.optString("roll"));cl.setText(s.optString("class"));}AlertDialog d=new AlertDialog.Builder(this).setTitle("Student details").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();d.show();d.getButton(-1).setOnClickListener(v->{String n=name.getText().toString().trim(),r=roll.getText().toString().trim(),c=cl.getText().toString().trim();if(n.isEmpty()||r.isEmpty()||c.isEmpty()){toast("Complete all fields");return;}for(int i=0;i<students.length();i++){JSONObject x=students.optJSONObject(i);if(x!=s&&x.optString("roll").equals(r)&&x.optString("class").equals(c)){toast("Duplicate roll number");return;}}try{JSONObject x=s==null?new JSONObject():s;if(s==null)x.put("id",UUID.randomUUID().toString());x.put("name",n);x.put("roll",r);x.put("class",c);if(s==null)students.put(x);previous=null;save();filter="All classes";d.dismiss();show();}catch(Exception e){toast(e.toString());}});}
 int[] report(String id){int[] r=new int[3];Iterator<String> it=records.keys();while(it.hasNext()){String d=it.next();if(!d.startsWith(day.substring(0,7)))continue;switch(status(id,d)){case "P":r[0]++;break;case "A":r[1]++;break;case "L":r[2]++;break;}}return r;}
 String csv(String s){if(s.matches("^[=+@\\-\\t\\r].*"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 String csvData(){StringBuilder b=new StringBuilder("Name,Roll,Class,Month,Present,Absent,Late,Attendance %\n");for(int i=0;i<students.length();i++){JSONObject s=students.optJSONObject(i);if(!visible(s))continue;int[] r=report(s.optString("id"));int n=r[0]+r[1]+r[2];b.append(csv(s.optString("name"))+","+csv(s.optString("roll"))+","+csv(s.optString("class"))+","+day.substring(0,7)+","+r[0]+","+r[1]+","+r[2]+","+(n==0?"":String.format(Locale.US,"%.1f",100.0*(r[0]+r[2])/n))+"\n");}return b.toString();}
 void export(){Intent in=new Intent(Intent.ACTION_CREATE_DOCUMENT);in.setType("text/csv");in.addCategory(Intent.CATEGORY_OPENABLE);in.putExtra(Intent.EXTRA_TITLE,"attendance-"+day.substring(0,7)+".csv");startActivityForResult(in,42);}

 static final int BACKUP=43, RESTORE=44, PDF=45, EXCEL=46;
 static final int LIMIT=20000000;

 protected void onSaveInstanceState(Bundle b){
   super.onSaveInstanceState(b);
   b.putString("day",day);
   b.putString("filter",filter);
   b.putString("search",search);
   b.putInt("tab",tab);
 }

 void document(int code){
   String ext=code==PDF?"pdf":code==EXCEL?"xlsx":"json";
   String mime=code==PDF?"application/pdf":code==EXCEL?
     "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":"application/json";
   Intent i=new Intent(code==RESTORE?Intent.ACTION_OPEN_DOCUMENT:Intent.ACTION_CREATE_DOCUMENT);
   i.addCategory(Intent.CATEGORY_OPENABLE);
   i.setType(mime);
   if(code!=RESTORE)i.putExtra(Intent.EXTRA_TITLE,code==BACKUP?"attendance-backup.json":
     "attendance-"+day.substring(0,7)+"."+ext);
   startActivityForResult(i,code);
 }

 String field(JSONObject x,String key)throws Exception{
   Object value=x.get(key);
   if(!(value instanceof String)||((String)value).trim().isEmpty())throw new IOException();
   return (String)value;
 }

 void restore(android.net.Uri uri)throws Exception{
   ByteArrayOutputStream buffer=new ByteArrayOutputStream();
   try(InputStream in=getContentResolver().openInputStream(uri)){
     byte[] block=new byte[8192];
     int count;
     while((count=in.read(block))!=-1){
       if(buffer.size()+count>LIMIT)throw new IOException();
       buffer.write(block,0,count);
     }
   }
   JSONObject data=new JSONObject(buffer.toString("UTF-8"));
   if(data.getInt("version")!=1)throw new IOException();
   JSONArray roster=data.getJSONArray("students");
   JSONObject history=data.getJSONObject("records");
   int target=data.getInt("minRate");
   if(target<0||target>100)throw new IOException();
   Set<String> ids=new HashSet<>();
   Set<List<String>> rolls=new HashSet<>();
   for(int i=0;i<roster.length();i++){
     JSONObject x=roster.getJSONObject(i);
     field(x,"name");
     if(!ids.add(field(x,"id"))||!rolls.add(Arrays.asList(field(x,"class"),field(x,"roll"))))
       throw new IOException();
   }
   SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
   format.setLenient(false);
   Iterator<String> days=history.keys();
   while(days.hasNext()){
     String date=days.next();
     if(!date.equals(format.format(format.parse(date))))throw new IOException();
     JSONObject row=history.getJSONObject(date);
     Iterator<String> keys=row.keys();
     while(keys.hasNext()){
       String id=keys.next();
       if(!ids.contains(id)||!field(row,id).matches("[PAL]"))throw new IOException();
     }
   }
   new AlertDialog.Builder(this).setTitle("Replace local records?")
     .setMessage("Restore "+roster.length()+" students and "+history.length()+" dates. This replaces your current roster, attendance and target. Save a backup first.")
     .setNegativeButton("Cancel",null).setPositiveButton("Replace",(dialog,which)->{
       getPreferences(0).edit().putString("students",roster.toString())
         .putString("records",history.toString()).putInt("minRate",target).apply();
       students=roster;
       records=history;
       previous=null;
       filter="All classes";
       search="";
       show();
       toast("Backup restored");
     }).show();
 }

 List<String[]> reportRows(){
   List<String[]> rows=new ArrayList<>();
   rows.add(new String[]{"Student","Roll","Class","Month","Present","Absent","Late","Rate %"});
   for(int i=0;i<students.length();i++){
     JSONObject s=students.optJSONObject(i);
     if(!visible(s))continue;
     int[] r=report(s.optString("id"));
     int n=r[0]+r[1]+r[2];
     rows.add(new String[]{s.optString("name"),s.optString("roll"),s.optString("class"),
       day.substring(0,7),""+r[0],""+r[1],""+r[2],
       n==0?"":String.format(Locale.US,"%.1f",100.0*(r[0]+r[2])/n)});
   }
   return rows;
 }

 void pdf(OutputStream out)throws Exception{
   List<String[]> rows=reportRows();
   int[] x={30,235,320,425,512,590,663,720,812};
   android.graphics.Paint paint=new android.graphics.Paint(1);
   android.graphics.pdf.PdfDocument doc=new android.graphics.pdf.PdfDocument();
   try{
     for(int start=1,page=1;start<Math.max(2,rows.size());start+=17,page++){
       android.graphics.pdf.PdfDocument.Page sheet=doc.startPage(
         new android.graphics.pdf.PdfDocument.PageInfo.Builder(842,595,page).create());
       android.graphics.Canvas canvas=sheet.getCanvas();
       paint.setColor(0xff5145c8);
       paint.setTextSize(22);
       canvas.drawText("AttendanceTracker    /    "+day.substring(0,7),30,42,paint);
       paint.setTextSize(12);
       canvas.drawText("Page "+page,745,42,paint);
       for(int k=0;k<=17;k++){
         int index=k==0?0:start+k-1;
         if(index>=rows.size())break;
         int top=66+k*26;
         paint.setColor(k==0?0xff5145c8:k%2==1?0xfff3f2ff:0xffffffff);
         canvas.drawRect(24,top,818,top+26,paint);
         paint.setColor(k==0?Color.WHITE:0xff202538);
         for(int j=0;j<8;j++){
           String value=rows.get(index)[j].replaceAll("[\\r\\n]"," ");
           int width=x[j+1]-x[j]-6;
           if(paint.measureText(value)>width)value=value.substring(0,paint.breakText(value,true,width-14,null))+"…";
           canvas.drawText(value,x[j],top+17,paint);
         }
       }
       paint.setColor(0xff5145c8);canvas.drawText("Late arrivals count as present. Unmarked dates are excluded.",30,565,paint);
       doc.finishPage(sheet);
     }
     doc.writeTo(out);
   }finally{doc.close();}
 }

 protected void onActivityResult(int req,int result,Intent data){
   super.onActivityResult(req,result,data);
   if(result!=RESULT_OK||data==null||data.getData()==null||req<42||req>EXCEL)return;
   try{
     if(req==RESTORE){restore(data.getData());return;}
     byte[] backup=null;
     if(req==BACKUP){
       backup=new JSONObject().put("version",1).put("students",students)
         .put("records",records).put("minRate",minRate).toString().getBytes("UTF-8");
       if(backup.length>LIMIT){toast("Backup exceeds 20 MB");return;}
     }
     try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
       if(req==BACKUP)out.write(backup);
       else if(req==PDF)pdf(out);
       else if(req==EXCEL)Workbook.write(out,reportRows());
       else out.write(csvData().getBytes("UTF-8"));
     }
     toast(req==BACKUP?"Backup saved":"Report saved");
   }catch(Exception e){
     toast(req==RESTORE?"Cannot read backup. Check the format and 20 MB limit.":"Could not save file");
   }
 }
}

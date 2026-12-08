package com.studybloom.app;

import android.app.*;
import android.os.*;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    final int BG=Color.rgb(250,247,250); int GREEN=Color.rgb(65,157,177); final int DARK=Color.rgb(48,57,76);
    final int LGREEN=Color.rgb(218,243,239), LAV=Color.rgb(239,229,249), BLUE=Color.rgb(222,240,250), GOLD=Color.rgb(255,237,216);
    LinearLayout base, content, nav;
    JSONArray tasks = new JSONArray();
    android.content.SharedPreferences prefs;
    CountDownTimer timer;
    TextView timerText;
    long remaining=25*60*1000L;
    boolean running=false;
    boolean breakMode=false;
    String selectedDate;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        prefs=getSharedPreferences("studybloom",MODE_PRIVATE);
        GREEN=prefs.getInt("accent",GREEN);
        try { tasks=new JSONArray(prefs.getString("tasks","[]")); } catch(Exception e) { tasks=new JSONArray(); }
       selectedDate=today();

if (Build.VERSION.SDK_INT >= 33 &&
    checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

    requestPermissions(
        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
        1001
    );
}

show("Inicio");
    }
    String today(){ return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()); }
    void save(){ prefs.edit().putString("tasks",tasks.toString()).apply(); }
    int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density+.5f); }

    TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    void pad(View v,int a){ v.setPadding(dp(a),dp(a),dp(a),dp(a)); }
    void gap(LinearLayout l,int h){ View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    Button button(String label,int color){
        Button b=new Button(this); b.setText(label); b.setTextColor(DARK); b.setAllCaps(false);
        b.setTextSize(14); b.setBackground(bg(color,16)); return b;
    }
    void show(String page){
        base=column(); base.setBackgroundColor(BG);
        setContentView(base);
        LinearLayout header=column(); pad(header,20);
        TextView brand=text("StudyBloom  ✿",25,DARK,true); header.addView(brand);
        TextView sub=text("Organiza tus días, alcanza tus metas",13,Color.GRAY,false); header.addView(sub);
        base.addView(header);
        ScrollView sc=new ScrollView(this); content=column(); pad(content,16); sc.addView(content);
        base.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        nav=row(); nav.setPadding(dp(5),dp(8),dp(5),dp(8)); nav.setBackgroundColor(Color.WHITE);
        String[] labels={"⌂\nInicio","☷\nTareas","▦\nCalendario","◉\nEstudiar","✿\nPerfil"};
        String[] pages={"Inicio","Tareas","Calendario","Estudiar","Perfil"};
        for(int i=0;i<labels.length;i++){
            final String p=pages[i]; TextView n=text(labels[i],12,p.equals(page)?GREEN:Color.DKGRAY,true);
            n.setGravity(Gravity.CENTER); nav.addView(n,new LinearLayout.LayoutParams(0,dp(55),1));
            n.setOnClickListener(v->show(p));
        }
        base.addView(nav);
        if(page.equals("Inicio")) home(); else if(page.equals("Tareas")) taskPage(); else if(page.equals("Calendario")) calendarPage(); else if(page.equals("Estudiar")) studyPage(); else profilePage();
    }
    void card(LinearLayout parent,String title,String body,int color){
        LinearLayout c=column(); c.setBackground(bg(color,20)); c.setPadding(dp(16),dp(14),dp(16),dp(14));
        c.addView(text(title,17,DARK,true)); gap(c,5); c.addView(text(body,14,DARK,false));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(12); parent.addView(c,lp);
    }
    int completed(){ int n=0; for(int i=0;i<tasks.length();i++) if(tasks.optJSONObject(i)!=null && tasks.optJSONObject(i).optBoolean("done"))n++; return n; }
    void home(){
        card(content,"¡Hola, Grecia! 🌺","Tu rincón de estudio, ideas y pequeños grandes logros.",LAV);
        int total=tasks.length(), done=completed(), pending=total-done;
        LinearLayout stats=row();
        statTile(stats,""+done,"Completadas",LGREEN); statTile(stats,""+pending,"Pendientes",BLUE);
        statTile(stats,(total==0?"0":(done*100/total)+"%"),"Avance",GOLD);
        content.addView(stats); gap(content,14);
        content.addView(text("Tu progreso semanal",19,DARK,true)); gap(content,6);
        content.addView(weeklyChart(),new LinearLayout.LayoutParams(-1,dp(155))); gap(content,12);
        card(content,"Un paso a la vez ✨","Organiza tus pendientes, prepara tus clases y celebra cada tarea terminada.",BLUE);
        Button b=button("+ Agregar una tarea",GOLD); content.addView(b); b.setOnClickListener(v->addTask());
        gap(content,8); content.addView(text("Tu espacio",19,DARK,true)); gap(content,6);
        card(content,"☷ Tareas","Consulta tus pendientes y recordatorios.",LGREEN);
        card(content,"▦ Calendario","Revisa tus actividades por fecha.",LAV);
        card(content,"◷ Zona de estudio","Pomodoro con bloques de concentración y descanso.",BLUE);
    }
    void statTile(LinearLayout parent,String value,String label,int color){
        LinearLayout tile=column(); tile.setGravity(Gravity.CENTER); tile.setPadding(dp(8),dp(12),dp(8),dp(12)); tile.setBackground(bg(color,18));
        TextView number=text(value,22,DARK,true); number.setGravity(Gravity.CENTER); tile.addView(number);
        TextView caption=text(label,11,DARK,false); caption.setGravity(Gravity.CENTER); tile.addView(caption);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(dp(3),0,dp(3),0); parent.addView(tile,lp);
    }
    View weeklyChart(){
        return new View(this){
            Paint p=new Paint(3);
            protected void onDraw(Canvas c){
                super.onDraw(c); float w=getWidth(), h=getHeight(), bottom=h-dp(25), top=dp(12);
                p.setColor(Color.rgb(226,220,235)); p.setStrokeWidth(dp(1)); c.drawLine(dp(8),bottom,w-dp(8),bottom,p);
                Calendar cal=Calendar.getInstance(); cal.set(Calendar.DAY_OF_WEEK,cal.getFirstDayOfWeek());
                int[] counts=new int[7]; String[] labels={"D","L","M","X","J","V","S"};
                for(int i=0;i<7;i++){String day=new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(cal.getTime());
                    for(int j=0;j<tasks.length();j++){JSONObject o=tasks.optJSONObject(j);if(o!=null&&o.optBoolean("done")&&day.equals(o.optString("date")))counts[i]++;}
                    cal.add(Calendar.DAY_OF_MONTH,1);}
                int max=1;for(int n:counts)max=Math.max(max,n);float slot=(w-dp(24))/7f,bar=slot*.48f;
                for(int i=0;i<7;i++){float x=dp(12)+i*slot+(slot-bar)/2,bh=(bottom-top)*counts[i]/max;
                    p.setColor(i==6?Color.rgb(190,163,222):Color.rgb(92,180,190));c.drawRoundRect(x,bottom-bh,x+bar,bottom,dp(7),dp(7),p);
                    p.setColor(Color.DKGRAY);p.setTextSize(dp(11));c.drawText(labels[i],x+bar/2-dp(3),h-dp(7),p);}
            }
        };
    }
    void taskPage(){
        content.addView(text("Mis tareas",23,DARK,true)); gap(content,8);
        Button add=button("+ Nueva tarea",LGREEN); content.addView(add); add.setOnClickListener(v->addTask());
        gap(content,12);
        if(tasks.length()==0) card(content,"Aún no hay tareas","Presiona “Nueva tarea” para agregar tu primer pendiente.",LAV);
        for(int i=0;i<tasks.length();i++){
            JSONObject o=tasks.optJSONObject(i); if(o==null)continue;
            final int idx=i;
            LinearLayout c=column(); c.setPadding(dp(14),dp(10),dp(14),dp(10)); c.setBackground(bg(Color.WHITE,16));
            LinearLayout r=row(); CheckBox cb=new CheckBox(this); cb.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
            cb.setChecked(o.optBoolean("done")); r.addView(cb);
            LinearLayout info=column(); info.addView(text(o.optString("title"),16,DARK,true));
            info.addView(text("Fecha: "+o.optString("date","Sin fecha"),12,Color.GRAY,false));
            r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            Button del=button("✕",LAV); r.addView(del,new LinearLayout.LayoutParams(dp(48),dp(44)));
            c.addView(r); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); content.addView(c,lp);
            cb.setOnCheckedChangeListener((v,checked)->{
    try {
        JSONObject task = tasks.getJSONObject(idx);
        task.put("done",checked);

        int id = task.optInt("id",-1);

        if(id != -1) {
            if(checked) {
                AlarmScheduler.cancel(this,id);
            } else {
                long reminderTime = task.optLong("reminderTime",0);

                if(reminderTime > System.currentTimeMillis()) {
                    AlarmScheduler.schedule(
                        this,id,reminderTime,
                        task.optString("title")
                    );
                }
            }
        }

        save();
        show("Tareas");

    } catch(Exception e) {
        e.printStackTrace();
    }
});
           del.setOnClickListener(v->{
    JSONObject task = tasks.optJSONObject(idx);

    if(task != null) {
        int id = task.optInt("id",-1);

        if(id != -1) {
            AlarmScheduler.cancel(this,id);
        }
    }

    JSONArray a = new JSONArray();

    for(int j=0;j<tasks.length();j++) {
        if(j != idx) {
            a.put(tasks.opt(j));
        }
    }

    tasks = a;
    save();
    show("Tareas");
});
        }
    }
   
void addTask() {
    EditText input = new EditText(this);
    input.setHint("Ej. Estudiar matemáticas");

    DatePickerDialog dateDialog = new DatePickerDialog(this,
        (view, y, m, d) -> {

            String date = String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d",
                y, m + 1, d
            );

            String title = input.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this,
                    "Escribe el nombre de la tarea",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar reminder = Calendar.getInstance();
            reminder.set(y, m, d);
            reminder.add(Calendar.DAY_OF_MONTH, -1);

            new TimePickerDialog(this,
                (timeView, hour, minute) -> {

                    reminder.set(Calendar.HOUR_OF_DAY, hour);
                    reminder.set(Calendar.MINUTE, minute);
                    reminder.set(Calendar.SECOND, 0);
                    reminder.set(Calendar.MILLISECOND, 0);

                    int id = (int)(System.currentTimeMillis()
                        & 0x7fffffff);

                    long reminderTime = reminder.getTimeInMillis();

                    JSONObject o = new JSONObject();

                    try {
                        o.put("title", title);
                        o.put("date", date);
                        o.put("done", false);
                        o.put("id", id);
                        o.put("reminderTime", reminderTime);

                        tasks.put(o);
                        save();

                        AlarmScheduler.schedule(
                            this, id, reminderTime, title
                        );

                        show("Tareas");

                        Toast.makeText(this,
                            "Tarea y recordatorio guardados 🌸",
                            Toast.LENGTH_LONG).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                },
                9, 0, false
            ).show();

        },
        Calendar.getInstance().get(Calendar.YEAR),
        Calendar.getInstance().get(Calendar.MONTH),
        Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    );

    new AlertDialog.Builder(this)
        .setTitle("Nueva tarea")
        .setView(input)
        .setPositiveButton("Elegir fecha",
            (dialog, which) -> dateDialog.show())
        .setNegativeButton("Cancelar", null)
        .show();
}

    void calendarPage(){
        content.addView(text("Calendario académico",23,DARK,true)); gap(content,8);
        Button choose=button("Elegir fecha: "+selectedDate,LAV); content.addView(choose);
        choose.setOnClickListener(v->new DatePickerDialog(this,(dpv,y,m,d)->{selectedDate=String.format(Locale.getDefault(),"%04d-%02d-%02d",y,m+1,d);show("Calendario");},Calendar.getInstance().get(Calendar.YEAR),Calendar.getInstance().get(Calendar.MONTH),Calendar.getInstance().get(Calendar.DAY_OF_MONTH)).show());
        gap(content,12); content.addView(text("Pendientes para "+selectedDate,17,DARK,true)); gap(content,8);
        boolean any=false;
        for(int i=0;i<tasks.length();i++){JSONObject o=tasks.optJSONObject(i);if(o!=null&&selectedDate.equals(o.optString("date"))){any=true;card(content,(o.optBoolean("done")?"✓ ":"• ")+o.optString("title"),o.optBoolean("done")?"Completada":"Pendiente",o.optBoolean("done")?LGREEN:BLUE);}}
        if(!any)card(content,"Día libre","No tienes tareas registradas para esta fecha.",LGREEN);
        Button add=button("+ Agregar tarea para otra fecha",GOLD);content.addView(add);add.setOnClickListener(v->addTask());
    }
    void studyPage(){
        content.addView(text("Zona de estudio ✨",23,DARK,true)); gap(content,8);
        card(content,"Pomodoro","Un bloque para concentrarte y otro para recargar energía.",LAV);
        Button mode=button(breakMode?"Modo descanso · 5 min":"Modo enfoque · 25 min",BLUE); content.addView(mode);
        mode.setOnClickListener(v->{if(timer!=null)timer.cancel();running=false;breakMode=!breakMode;remaining=(breakMode?5:25)*60*1000L;show("Estudiar");});
        timerText=text(format(remaining),48,GREEN,true);timerText.setGravity(Gravity.CENTER);content.addView(timerText,new LinearLayout.LayoutParams(-1,dp(100)));
        LinearLayout controls=row(); Button start=button(running?"En marcha":"Iniciar",LGREEN), pause=button("Pausar",BLUE), reset=button("Reiniciar",GOLD);
        controls.addView(start,new LinearLayout.LayoutParams(0,dp(52),1));controls.addView(pause,new LinearLayout.LayoutParams(0,dp(52),1));controls.addView(reset,new LinearLayout.LayoutParams(0,dp(52),1));
        content.addView(controls);gap(content,14);
        start.setOnClickListener(v->{if(!running)runTimer();});
        pause.setOnClickListener(v->{if(timer!=null)timer.cancel();running=false;show("Estudiar");});
        reset.setOnClickListener(v->{if(timer!=null)timer.cancel();running=false;remaining=(breakMode?5:25)*60*1000L;show("Estudiar");});
        card(content,"Tu avance","Has completado "+completed()+" de "+tasks.length()+" tareas ("+(tasks.length()==0?0:(completed()*100/tasks.length()))+"%).",LGREEN);
        content.addView(text("Horario de clases",19,DARK,true));gap(content,6);
        String saved=prefs.getString("class_schedule","Lunes: Matemáticas · 08:00–09:00\nMartes: Ciencias · 09:00–10:00\nMiércoles: Historia · 08:00–09:00\nJueves: Inglés · 10:00–11:00\nViernes: Proyecto · 09:00–11:00");
        for(String line:saved.split("\\n"))if(!line.trim().isEmpty())card(content,"📚 "+line,"Horario personal",BLUE);
        Button edit=button("Editar mi horario",GOLD);content.addView(edit);
        edit.setOnClickListener(v->{EditText input=new EditText(this);input.setMinLines(5);input.setGravity(Gravity.TOP);input.setText(saved);
            new AlertDialog.Builder(this).setTitle("Mi horario de clases").setMessage("Escribe una clase por línea.").setView(input)
            .setPositiveButton("Guardar",(d,w)->{prefs.edit().putString("class_schedule",input.getText().toString()).apply();show("Estudiar");}).setNegativeButton("Cancelar",null).show();});
    }
    void runTimer(){
        running=true;
        timer=new CountDownTimer(remaining,1000){public void onTick(long ms){remaining=ms;if(timerText!=null)timerText.setText(format(ms));}
            public void onFinish(){running=false;breakMode=!breakMode;remaining=(breakMode?5:25)*60*1000L;if(timerText!=null)timerText.setText(format(remaining));new AlertDialog.Builder(MainActivity.this).setTitle("¡Buen trabajo! 🌼").setMessage(breakMode?"Terminaste un bloque de enfoque. ¡Toma un descanso!":"Descanso terminado. ¡Lista para otro bloque!").setPositiveButton("Continuar",(dialog, which)->show("Estudiar")).show();}}.start();
    }
    String format(long ms){return String.format(Locale.getDefault(),"%02d:%02d",(ms/60000),(ms/1000)%60);}
    void profilePage(){
        content.addView(text("Mi perfil 🌸",23,DARK,true));gap(content,10);
        card(content,"Grecia Mellado Juárez","StudyBloom · Tu espacio personal de estudio.",LAV);
        card(content,"Tu avance","Tareas completadas: "+completed()+"\nTareas registradas: "+tasks.length()+"\nPorcentaje: "+(tasks.length()==0?0:completed()*100/tasks.length())+"%",LGREEN);
        content.addView(text("Personaliza tu espacio",19,DARK,true));gap(content,6);
        Button theme=button("Cambiar estilo de colores",BLUE);content.addView(theme);
        theme.setOnClickListener(v->{String[] options={"Turquesa tropical","Lila suave","Rosa pastel"};
            new AlertDialog.Builder(this).setTitle("Elige tu estilo").setItems(options,(d,which)->{
                int c=which==0?Color.rgb(65,157,177):(which==1?Color.rgb(151,121,190):Color.rgb(211,133,166));
                prefs.edit().putInt("accent",c).apply();Toast.makeText(this,"Estilo guardado.",Toast.LENGTH_SHORT).show();show("Perfil");}).show();});
        card(content,"Acerca de StudyBloom","Organiza tareas, calendario académico, horario de clases, progreso y sesiones Pomodoro.",BLUE);
    }

}

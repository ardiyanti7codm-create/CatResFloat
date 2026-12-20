package com.example.resfloat;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class FloatService extends Service {
    WindowManager wm; View panel; WindowManager.LayoutParams params;
    String originalSize = "", originalDensity = "";
    EditText width, height, dpi;
    TextView status;

    @Override public void onCreate() { super.onCreate(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); captureOriginal(); buildPanel(); }
    private String runRoot(String command) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", command});
            BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream())); StringBuilder s=new StringBuilder(); String line;
            while((line=r.readLine())!=null) s.append(line).append("\\n");
            BufferedReader e=new BufferedReader(new InputStreamReader(p.getErrorStream())); while((line=e.readLine())!=null) s.append(line).append("\\n");
            p.waitFor(); return s.toString().trim();
        } catch(Exception e){ return "ERROR: "+e.getMessage(); }
    }
    private void captureOriginal() {
        String a=runRoot("wm size"); String b=runRoot("wm density");
        originalSize=findLast(a); originalDensity=findLast(b);
    }
    private String findLast(String s) {
        String found=""; for(String line:s.split("\\n")) if(line.contains(": ")) found=line.substring(line.lastIndexOf(": ")+2).trim();
        return found;
    }
    private void buildPanel() {
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(16,12,16,12); box.setBackgroundColor(Color.argb(235,28,32,40));
        TextView title=new TextView(this); title.setText("CATRES FLOAT  •  ROOT"); title.setTextColor(Color.WHITE); title.setTextSize(16); box.addView(title);
        width=field("Width", "1080"); height=field("Height", "2400"); dpi=field("DPI", "480");
        box.addView(width); box.addView(height); box.addView(dpi);
        Button apply=new Button(this); apply.setText("APPLY"); apply.setOnClickListener(v -> applySettings()); box.addView(apply);
        Button restore=new Button(this); restore.setText("RESTORE ORIGINAL"); restore.setOnClickListener(v -> restoreSettings()); box.addView(restore);
        Button hide=new Button(this); hide.setText("MINIMIZE / CLOSE"); hide.setOnClickListener(v -> stopSelf()); box.addView(hide);
        status=new TextView(this); status.setTextColor(Color.WHITE); status.setText("Ready. Drag the title area to move panel."); box.addView(status);
        panel=box; params=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.LEFT; params.x=30; params.y=180;
        title.setOnTouchListener(new View.OnTouchListener(){float sx,sy; int ox,oy; public boolean onTouch(View v,MotionEvent e){ if(e.getAction()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;return true;} if(e.getAction()==MotionEvent.ACTION_MOVE){params.x=ox+(int)(e.getRawX()-sx);params.y=oy+(int)(e.getRawY()-sy);wm.updateViewLayout(panel,params);return true;} return true; }});
        try { wm.addView(panel,params); } catch(Exception e){ Toast.makeText(this,"Overlay permission required",Toast.LENGTH_LONG).show(); stopSelf(); }
    }
    private EditText field(String label,String value){ EditText e=new EditText(this); e.setSingleLine(true); e.setText(value); e.setHint(label); e.setTextColor(Color.WHITE); e.setHintTextColor(Color.LTGRAY); e.setBackgroundColor(Color.argb(100,255,255,255)); return e; }
    private void applySettings(){
        try { int w=Integer.parseInt(width.getText().toString()), h=Integer.parseInt(height.getText().toString()), d=Integer.parseInt(dpi.getText().toString()); if(w<320||h<320||d<80||d>1000) throw new Exception("Value out of range");
            String out=runRoot("wm size "+w+"x"+h+" && wm density "+d); status.setText(out); Toast.makeText(this,"Apply command sent",Toast.LENGTH_SHORT).show();
        } catch(Exception e){ status.setText("Input invalid: "+e.getMessage()); }
    }
    private void restoreSettings(){
        if(originalSize.isEmpty()||originalDensity.isEmpty()){ status.setText("Original values not detected. Restart app/service to recapture."); return; }
        String out=runRoot("wm size "+originalSize+" && wm density "+originalDensity); status.setText("Restore: "+out); Toast.makeText(this,"Restore command sent",Toast.LENGTH_SHORT).show();
    }
    @Override public int onStartCommand(Intent i,int f,int id){return START_STICKY;}
    @Override public void onDestroy(){if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){} super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}

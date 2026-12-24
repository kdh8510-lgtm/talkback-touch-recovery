package kr.donghyun.touchrecovery;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ScrollView;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import rikka.shizuku.Shizuku;

public final class MainActivity extends Activity {
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private TextView status;
    private Button retry;
    private boolean busy, bound, requesting, destroyed, started;
    private final Runnable finishTask=()-> { if(!busy && !destroyed) finish(); };
    private final Shizuku.UserServiceArgs args=new Shizuku.UserServiceArgs(new ComponentName("kr.donghyun.touchrecovery",RecoveryService.class.getName()))
        .daemon(false).processNameSuffix("recovery").tag("touch-recovery").version(2);
    private final Runnable timeout=()-> { if (busy) { busy=false; release(); showError("연결 시간이 초과됐습니다. Shizuku 실행 상태를 확인해 주세요."); } };
    private final Shizuku.OnBinderReceivedListener received=()->main.post(()-> { if(!started) begin(); });
    private final Shizuku.OnBinderDeadListener dead=()->main.post(()-> { if(!destroyed) { busy=false; release(); showError("Shizuku 연결이 끊어졌습니다. Shizuku를 시작한 뒤 다시 시도해 주세요."); } });
    private final Shizuku.OnRequestPermissionResultListener permission=(request,result)->main.post(()-> {
        requesting=false;
        if(request!=100 || destroyed) return;
        if(result==PackageManager.PERMISSION_GRANTED) begin();
        else showError("Shizuku 권한이 필요합니다. Shizuku의 애플리케이션 관리에서 터치 탐색 복구를 허용해 주세요.");
    });
    private final ServiceConnection connection=new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            if(!busy || destroyed) return;
            IRecoveryService service=IRecoveryService.Stub.asInterface(binder);
            worker.execute(()-> {
                String result;
                try { result=service.recover(); } catch(Exception e) { result="ERROR|복구 서비스 연결에 실패했습니다. 다시 시도해 주세요."; }
                final String value=result;
                main.post(()->complete(value));
            });
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            if(busy && !destroyed) { busy=false; main.removeCallbacks(timeout); showError("복구 서비스가 종료됐습니다. 다시 시도해 주세요."); }
        }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(24*getResources().getDisplayMetrics().density); layout.setPadding(pad,pad,pad,pad);
        TextView title=new TextView(this); title.setText("터치 탐색 복구"); title.setTextSize(26); title.setAccessibilityHeading(true); layout.addView(title);
        status=new TextView(this); status.setTextSize(20); status.setPadding(0,pad,0,pad); status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE); layout.addView(status);
        retry=new Button(this); retry.setText("다시 시도"); retry.setMinHeight((int)(56*getResources().getDisplayMetrics().density)); retry.setOnClickListener(v->begin()); layout.addView(retry);
        Button shizuku=new Button(this); shizuku.setText("Shizuku 열기"); shizuku.setOnClickListener(v->{ Intent intent=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api"); if(intent!=null) startActivity(intent); else showError("Shizuku가 설치되어 있지 않습니다."); }); layout.addView(shizuku);
        Button close=new Button(this); close.setText("닫기"); close.setOnClickListener(v->finish()); layout.addView(close);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.addView(layout);
        scroll.setOnApplyWindowInsetsListener((view,insets)-> {
            android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
            layout.setPadding(pad+bars.left,pad+bars.top,pad+bars.right,pad+bars.bottom); return insets;
        });
        setContentView(scroll);
        if(getWindow().getInsetsController()!=null) getWindow().getInsetsController().setSystemBarsAppearance(
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        Shizuku.addRequestPermissionResultListener(permission); Shizuku.addBinderDeadListener(dead); Shizuku.addBinderReceivedListenerSticky(received);
        main.postDelayed(()-> { if(!started && !destroyed) begin(); },600);
    }
    private void begin() {
        if(destroyed || busy || requesting) return;
        main.removeCallbacks(finishTask);
        started=true;
        try {
            if(!Shizuku.pingBinder()) { showError("Shizuku가 실행 중이 아닙니다. USB 디버깅으로 Shizuku를 시작한 뒤 다시 시도해 주세요."); return; }
            if(Shizuku.isPreV11()) { showError("Shizuku 11 이상이 필요합니다."); return; }
            if(Shizuku.checkSelfPermission()!=PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku 권한을 허용하면 자동으로 검사를 시작합니다."); requesting=true; Shizuku.requestPermission(100); return;
            }
            busy=true; retry.setEnabled(false); status.setText("화면에서 손을 떼 주세요. 잠시 후 남아 있는 포인터를 검사합니다.");
            main.postDelayed(()-> {
                if(!busy || destroyed) return;
                try { bound=true; Shizuku.bindUserService(args,connection); main.postDelayed(timeout,15000); }
                catch(Exception e) { busy=false; release(); showError("복구 서비스 시작에 실패했습니다. Shizuku 상태를 확인해 주세요."); }
            },1800);
        } catch(Exception e) { requesting=false; busy=false; showError("Shizuku에 연결하지 못했습니다. 다시 시도해 주세요."); }
    }
    private void complete(String result) {
        if(destroyed || !busy) return;
        busy=false; main.removeCallbacks(timeout); release();
        if(result.startsWith("ERROR|")) { showError(result.substring(6)); return; }
        String message=result.substring(result.indexOf('|')+1);
        status.setText(message); retry.setEnabled(true);
        Toast.makeText(this,message,Toast.LENGTH_LONG).show();
        AccessibilityManager am=(AccessibilityManager)getSystemService(ACCESSIBILITY_SERVICE);
        int delay=6000;
        if(android.os.Build.VERSION.SDK_INT>=29 && am!=null) delay=am.getRecommendedTimeoutMillis(delay,AccessibilityManager.FLAG_CONTENT_TEXT|AccessibilityManager.FLAG_CONTENT_CONTROLS);
        main.postDelayed(finishTask,delay);
    }
    private void showError(String message) { status.setText(message); retry.setEnabled(true); }
    private void release() { if(bound) { bound=false; try { Shizuku.unbindUserService(args,connection,true); } catch(Exception ignored) {} } }
    @Override protected void onDestroy() {
        destroyed=true; main.removeCallbacksAndMessages(null); release(); worker.shutdownNow();
        Shizuku.removeBinderReceivedListener(received); Shizuku.removeBinderDeadListener(dead); Shizuku.removeRequestPermissionResultListener(permission); super.onDestroy();
    }
}

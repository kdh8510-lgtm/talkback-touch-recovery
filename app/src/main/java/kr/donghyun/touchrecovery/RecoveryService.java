package kr.donghyun.touchrecovery;

import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.InputEvent;
import android.view.MotionEvent;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class RecoveryService extends IRecoveryService.Stub {
    public RecoveryService() {}
    private String dump() throws Exception {
        Process process = new ProcessBuilder("/system/bin/dumpsys", "input").redirectErrorStream(true).start();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        AtomicReference<Exception> error = new AtomicReference<>();
        Thread reader = new Thread(() -> {
            try (java.io.InputStream in=process.getInputStream()) {
                byte[] b=new byte[8192]; int n;
                while ((n=in.read(b)) != -1) {
                    if (out.size()+n > 4*1024*1024) throw new java.io.IOException("입력 상태가 너무 큽니다.");
                    out.write(b,0,n);
                }
            } catch(Exception e) { error.set(e); process.destroy(); }
        });
        reader.start();
        if (!process.waitFor(4, TimeUnit.SECONDS)) { process.destroyForcibly(); throw new java.io.IOException("입력 상태 조회 시간이 초과됐습니다."); }
        reader.join(1000);
        if (reader.isAlive()) throw new java.io.IOException("입력 상태 읽기를 완료하지 못했습니다.");
        if (error.get()!=null) throw error.get();
        if (process.exitValue()!=0) throw new java.io.IOException("입력 상태 조회 권한을 확인하세요.");
        return out.toString("UTF-8");
    }
    @Override public synchronized String recover() {
        try {
            InputSnapshot first=InputSnapshot.parse(dump());
            if (first.physicalTouch) return "ERROR|화면에서 손을 뗀 뒤 다시 시도해 주세요.";
            if (first.ids.isEmpty()) { Log.i("TouchRecovery","CLEAR: no stale pointers; no event injected"); return "CLEAR|해제할 잔류 포인터가 없습니다. 탐색이 계속 안 되면 다른 원인일 수 있습니다."; }
            SystemClock.sleep(300);
            InputSnapshot current=InputSnapshot.parse(dump());
            if (current.physicalTouch || !current.ids.equals(first.ids)) return "ERROR|입력 상태가 바뀌었습니다. 화면에서 손을 떼고 다시 시도해 주세요.";
            int count=current.ids.size();
            MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[count];
            MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[count];
            for(int i=0;i<count;i++) {
                props[i]=new MotionEvent.PointerProperties(); props[i].id=current.ids.get(i); props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;
                coords[i]=new MotionEvent.PointerCoords();
            }
            long now=SystemClock.uptimeMillis();
            MotionEvent cancel=MotionEvent.obtain(now,now,MotionEvent.ACTION_CANCEL,count,props,coords,0,0,1f,1f,-1,0,InputDevice.SOURCE_TOUCHSCREEN,0x20);
            Object injection;
            try {
                MotionEvent.class.getMethod("setDisplayId",int.class).invoke(cancel,0);
                Class<?> cls=Class.forName("android.hardware.input.InputManagerGlobal");
                Object manager=cls.getMethod("getInstance").invoke(null);
                injection=cls.getMethod("injectInputEvent",InputEvent.class,int.class).invoke(manager,cancel,2);
            } finally { cancel.recycle(); }
            SystemClock.sleep(200);
            InputSnapshot after=InputSnapshot.parse(dump());
            Log.i("TouchRecovery","cancel count="+count+" injection="+injection+" remaining="+after.ids.size());
            if (!after.ids.isEmpty()) return "ERROR|포인터가 남아 있어 복구를 확인하지 못했습니다. 다시 시도해 주세요.";
            return "RESET|남아 있던 포인터 "+count+"개를 해제했습니다. 이전 화면에서 터치 탐색을 확인해 주세요.";
        } catch(Exception e) {
            Log.e("TouchRecovery","Recovery failed",e);
            Throwable root=e; while(root.getCause()!=null) root=root.getCause();
            return "ERROR|복구하지 못했습니다. "+root.getClass().getSimpleName()+": "+root.getMessage();
        }
    }
    @Override public void destroy() { System.exit(0); }
}

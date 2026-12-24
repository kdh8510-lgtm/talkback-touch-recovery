package kr.donghyun.touchrecovery;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strict parser for the current display-0 injected-input verifier, never archived ANR state. */
public final class InputSnapshot {
    public final List<Integer> ids;
    public final boolean physicalTouch;
    private InputSnapshot(List<Integer> ids, boolean physicalTouch) { this.ids=ids; this.physicalTouch=physicalTouch; }
    public static InputSnapshot parse(String raw) {
        int archive = raw.indexOf("Input Dispatcher State at time of last ANR");
        String text = archive < 0 ? raw : raw.substring(0, archive);
        Matcher m = Pattern.compile("(?m)^\\s*Filter verifier on display 0:\\s*\\r?\\n\\s*Touching pointer IDs by device: ([^\\r\\n]+)").matcher(text);
        if (!m.find()) throw new IllegalArgumentException("지원하지 않는 입력 상태 형식입니다.");
        String map = m.group(1).trim();
        if (m.find()) throw new IllegalArgumentException("입력 상태를 하나로 판별할 수 없습니다.");
        List<Integer> ids = new ArrayList<>();
        if (!map.equals("{}")) {
            Matcher entry = Pattern.compile("\\{DeviceId\\(-1\\): \\{([0-9, ]+)\\}\\}").matcher(map);
            if (!entry.matches()) throw new IllegalArgumentException("예상과 다른 입력 장치 상태입니다. 이벤트를 보내지 않았습니다.");
            for (String token : entry.group(1).split(",", -1)) {
                int id = Integer.parseInt(token.trim());
                if (id < 0 || id > 31 || ids.contains(id) || ids.size() >= 10) throw new IllegalArgumentException("유효하지 않은 포인터 상태입니다.");
                ids.add(id);
            }
            java.util.Collections.sort(ids);
        }
        int dispatcher = text.indexOf("Input Dispatcher State:");
        if (dispatcher < 0) throw new IllegalArgumentException("현재 입력 전달 상태를 확인할 수 없습니다.");
        String reader = text.substring(0, dispatcher);
        if (!Pattern.compile("Last Cooked Touch: pointerCount=[0-9]+\\b").matcher(reader).find())
            throw new IllegalArgumentException("실제 접촉 상태를 확인할 수 없어 이벤트를 보내지 않았습니다.");
        boolean down = Pattern.compile("Last Cooked Touch: pointerCount=[1-9][0-9]*\\b").matcher(reader).find();
        return new InputSnapshot(ids, down);
    }
}

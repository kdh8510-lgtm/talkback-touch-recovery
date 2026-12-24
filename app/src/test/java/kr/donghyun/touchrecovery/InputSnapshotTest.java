package kr.donghyun.touchrecovery;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
public class InputSnapshotTest {
    private String dump(String map) { return "Input Reader State:\n Last Cooked Touch: pointerCount=0\nInput Dispatcher State:\n  Filter verifier on display 0:\n    Touching pointer IDs by device: "+map+"\n    Hovering pointer IDs by device: {}\n"; }
    @Test public void currentDeviceIds() { assertEquals(Arrays.asList(0,1,2),InputSnapshot.parse(dump("{DeviceId(-1): {0, 2, 1}}")).ids); }
    @Test public void emptyIsRecognized() { assertTrue(InputSnapshot.parse(dump("{}")).ids.isEmpty()); }
    @Test public void ignoresArchivedAnr() { assertTrue(InputSnapshot.parse(dump("{}")+"Input Dispatcher State at time of last ANR\n"+dump("{DeviceId(-1): {3}}" )).ids.isEmpty()); }
    @Test(expected=IllegalArgumentException.class) public void archiveAloneIsNotCurrent() { InputSnapshot.parse("Input Dispatcher State at time of last ANR\n"+dump("{}")); }
    @Test(expected=IllegalArgumentException.class) public void unknownIsNotHealthy() { InputSnapshot.parse("unrecognized dump"); }
    @Test(expected=IllegalArgumentException.class) public void otherDeviceIsNotReset() { InputSnapshot.parse(dump("{DeviceId(6): {0}}")); }
    @Test(expected=IllegalArgumentException.class) public void duplicateIdsFail() { InputSnapshot.parse(dump("{DeviceId(-1): {0, 0}}")); }
    @Test(expected=IllegalArgumentException.class) public void outOfRangeFails() { InputSnapshot.parse(dump("{DeviceId(-1): {32}}")); }
    @Test public void physicalFingerDetected() { assertTrue(InputSnapshot.parse("Last Cooked Touch: pointerCount=1\n"+dump("{}")).physicalTouch); }
    @Test(expected=IllegalArgumentException.class) public void missingPhysicalStateFails() { InputSnapshot.parse(dump("{DeviceId(-1): {1}}").replace("Last Cooked Touch: pointerCount=0", "Unknown device state")); }
    @Test(expected=IllegalArgumentException.class) public void missingDispatcherFails() { InputSnapshot.parse(dump("{}").replace("Input Dispatcher State:","Unknown dispatcher:")); }
    @Test(expected=IllegalArgumentException.class) public void tooManyPointersFail() { InputSnapshot.parse(dump("{DeviceId(-1): {0,1,2,3,4,5,6,7,8,9,10}}")); }
    @Test(expected=IllegalArgumentException.class) public void multipleVerifierBlocksFail() { InputSnapshot.parse(dump("{}")+dump("{}")); }
    @Test(expected=IllegalArgumentException.class) public void emptyIdTokenFails() { InputSnapshot.parse(dump("{DeviceId(-1): {1, }}")); }
}

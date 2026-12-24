"""Host-only tests. No ADB, phone or real Shizuku server is invoked."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
BASH = shutil.which("bash")
if not BASH and Path(r"C:\Program Files\Git\bin\bash.exe").exists():
    BASH = r"C:\Program Files\Git\bin\bash.exe"


def shell_path(path):
    if os.name != "nt":
        return str(path)
    return subprocess.check_output([BASH, "-c", 'cygpath -u "$1"', "-", str(path)], text=True).strip()


@unittest.skipUnless(BASH, "bash required (Git Bash is supported on Windows)")
class StarterTest(unittest.TestCase):
    def run_fixture(self, installed=True, executable=True):
        with tempfile.TemporaryDirectory(prefix="shizuku-test-") as tmp:
            app = Path(tmp) / "app with spaces" / "lib" / "arm64"
            app.mkdir(parents=True)
            if executable:
                starter = app / "libshizuku.so"
                starter.write_text("#!/bin/sh\necho MOCK_SHIZUKU_STARTED\n", encoding="utf-8")
                starter.chmod(0o755)
            env = os.environ.copy()
            env["MOCK_APK"] = shell_path(app.parent.parent / "base.apk") if installed else ""
            env["STARTER_SCRIPT"] = shell_path(ROOT / "scripts/start-shizuku-device.sh")
            return subprocess.run([
                BASH, "-c",
                'pm() { if [ -n "$MOCK_APK" ]; then printf "package:%s\\n" "$MOCK_APK"; fi; }; '
                'export -f pm; exec bash "$STARTER_SCRIPT"'
            ], env=env, text=True, capture_output=True)

    def test_installed_path_with_spaces(self):
        result = self.run_fixture()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn("MOCK_SHIZUKU_STARTED", result.stdout)

    def test_missing_package(self):
        result = self.run_fixture(installed=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("not installed", result.stderr)

    def test_missing_native_starter(self):
        result = self.run_fixture(executable=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("No executable", result.stderr)


if __name__ == "__main__":
    unittest.main()

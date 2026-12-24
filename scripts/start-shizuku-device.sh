#!/system/bin/sh
set -eu
apk_path="$(pm path moe.shizuku.privileged.api | sed -n 's/^package://p' | head -n 1 | tr -d '\r')"
if [ -z "$apk_path" ]; then
    echo 'Shizuku is not installed for the current ADB user.' >&2
    exit 1
fi
app_dir="${apk_path%/*}"
for starter in "$app_dir"/lib/*/libshizuku.so; do
    if [ -f "$starter" ] && [ -x "$starter" ]; then
        exec "$starter"
    fi
done
echo 'No executable libshizuku.so found. Use the command shown in the Shizuku app.' >&2
exit 1

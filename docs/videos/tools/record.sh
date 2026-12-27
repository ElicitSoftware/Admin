#!/bin/sh
# Makes videos: speaks the narration, records the pictures, joins them.
#   record.sh            every video, in the order they are recorded: 2 to 15, then 1
#   record.sh 6 7        only these; the snapshot the first of them starts from is restored
# A video starts where the one before it ended, so a full run wants a new installation (see
# ../README.md), and a snapshot of the site's database is kept after each video. Video 1 tours
# the console the others set up, so it is recorded last, from the snapshot after video 15.
# WORK (default ../work) takes the takes and snapshots, PYTHON a Python with the packages of
# requirements.txt, KOKORO_MODEL the folder with the voice model (default ./model).
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
WORK="${WORK:-$HERE/../work}"
PYTHON="${PYTHON:-python3}"
BUILD="$HERE/../build"
SCRIPT="$HERE/../tutorial_scripts.md"
ORDER="2 3 4 5 6 7 8 9 10 11 12 13 14 15 1"

slug() {
  case "$1" in
    1) echo the-console-at-a-glance ;;   2) echo sign-in-and-first-department ;;
    3) echo message-template ;;          4) echo install-a-survey ;;
    5) echo users-and-roles ;;           6) echo register-a-subject ;;
    7) echo register-with-csv ;;         8) echo find-subjects ;;
    9) echo invite-and-remind ;;         10) echo print-reports ;;
    11) echo participation ;;            12) echo move-a-respondent ;;
    13) echo export-and-rename-schema ;; 14) echo system-screens ;;
    15) echo language ;;
    *) echo "there is no video $1" >&2; exit 2 ;;
  esac
}

# The snapshot a video starts from: the new installation for 2, the end of 15 for 1.
before() {
  case "$1" in
    2) echo fresh ;;
    1) echo after-15 ;;
    *) printf 'after-%02d' $(( $1 - 1 )) ;;
  esac
}

mkdir -p "$WORK/snapshots" "$BUILD"
[ -e "$HERE/node_modules" ] || npm --prefix "$HERE" install --silent
if [ $# -gt 0 ]; then
  ORDER="$*"
  "$HERE/snapshot.sh" restore "$(before "$1")" "$WORK/snapshots"
else
  # A full run starts from the installation as it stands, and keeps it as `fresh`.
  "$HERE/snapshot.sh" save fresh "$WORK/snapshots"
fi
for n in $ORDER; do
  nn=$(printf %02d "$n")
  name="$nn-$(slug "$n")"
  "$PYTHON" "$HERE/narrate.py" "$SCRIPT" "$n" "$WORK/$nn"
  if node "$HERE/record.mjs" "$WORK" "$n"; then
    "$HERE/snapshot.sh" save "after-$nn" "$WORK/snapshots"
    "$PYTHON" "$HERE/assemble.py" "$WORK/$nn" "$BUILD/$name.mp4"
  else
    echo "video $n failed; the videos after it start from its end, so the run stops here" >&2
    exit 1
  fi
done

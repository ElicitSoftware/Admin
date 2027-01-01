# Admin's video tutorials

Fifteen short screencasts with voice-over, made from the administrator's manual
(`../manual/elicit-admin-manual.tex`): a new console set up, a survey installed, people registered,
invited and followed to their reports. Each is under five minutes; they run about a minute.

| Path | What it is |
| --- | --- |
| `tutorial_scripts.md` | the scripts: for each video, what the screen does and what is said |
| `youtube.md` | the title and description to paste into YouTube Studio for each video |
| `tools/videos.mjs` | each video's pointer moves, clicks and keys, line by line of its script |
| `tools/recorder.mjs`, `tools/record.mjs` | drive a real Chromium against a running console and photograph every frame |
| `tools/respondent.mjs` | answers the survey as a respondent, off camera, so that there are people in progress and finished to show |
| `tools/narrate.py` | speaks a video's narration, a sound file per line |
| `tools/assemble.py` | draws the pointer on the frames and joins them with the voice into an MP4 |
| `tools/record.sh` | does all three for every video, or for the ones named |
| `tools/snapshot.sh` | keeps and brings back the site's database between videos |
| `fixtures/` | the survey definition the series installs and the CSV file video 7 uploads |
| `build/` | the videos, `NN-name.mp4`, 1920 by 1080 |
| `work/` | **not committed**: the takes (frames, sound, cues) and the database snapshots |

## How a video is made

1. `narrate.py` reads the right column of the video's table in `tutorial_scripts.md` and speaks
   each row with the series' voice, **`female-nova`**: Kokoro's `af_nova` at 0.95 of its own pace.
   It writes `line<N>.wav` and `durations.txt`.
2. `record.mjs` runs the video's function in `videos.mjs`. Every `say(n)` begins line *n* once the
   line before it has ended, so the picture waits for the voice; `until` and `rest` hold the
   picture while a line is spoken. Nothing is a still drawn by hand: each frame is a screenshot
   of the page, 1536 by 864 photographed at 5/4.
3. `assemble.py` draws the pointer and the ring a click leaves, lays each line of the voice at
   its cue, and encodes the MP4.

A row of a script and a `say` block of its function belong together: change one and change the
other. `narrate.py` and the function must agree on the number of lines, or the take fails.

## Making them

The videos are recorded on a stack of their own, so the console holds nothing but what the series
puts there and your own database is left alone. From the umbrella, with the images built
(`./buildDockerImages.sh` after a change to Admin or Survey), and with the translations mounted
into `survey` and `admin` (the two commented mounts and `i18n.file.system.path` in
`docker-compose.yml`), which video 15 needs:

```bash
export RELEASE_TAG=latest SURVEY_AUTHORIZATION=DATABASE
docker compose -p esurvey-videos down -v                 # a new installation
docker compose -p esurvey-videos up -d db keycloak survey admin mailpit pedigree
```

`DATABASE` authorization is what puts the Role field on the Edit User screen (video 5). The stack
uses the usual ports, so the everyday stack is stopped meanwhile. Then, once:

```bash
python3 -m venv ~/.venvs/elicit-videos                                  # Python 3.10 or later
~/.venvs/elicit-videos/bin/pip install -r Admin/docs/videos/tools/requirements.txt
npm --prefix Admin/docs/videos/tools install && npm --prefix Admin/docs/videos/tools run browser
```

and the voice model, two files of the `kokoro-onnx` project's `model-files-v1.0` release
(`kokoro-v1.0.onnx`, `voices-v1.0.bin`), in `tools/model/` or wherever `KOKORO_MODEL` points.

```bash
export PYTHON=~/.venvs/elicit-videos/bin/python
Admin/docs/videos/tools/record.sh          # all fifteen, about 35 minutes
Admin/docs/videos/tools/record.sh 6 7      # only these two
```

**A video starts where the one before it ended.** Video 2 creates the first department on a new
installation and each later video adds to the console, so a full run starts from a new
installation, keeps it as the snapshot `fresh`, and keeps a snapshot of the site's database after
each video (`work/snapshots/after-NN.dump`). Naming videos restores the snapshot the first of them
starts from, which restarts Admin and Survey; the videos named are then recorded in the order
given, so name a run of neighbors.

**Video 1 is recorded last.** It tours the console the others set up, so it starts from the
snapshot after video 15.

**Before video 8**, off camera, `respondent.mjs` signs in to Survey with the access codes of eight
of the CSV subjects: six answer the Census Household Survey to the end and two stop part-way, about
three minutes in all. That is what gives the later videos a Finished row, a report and
participation counts. It looks for that survey's wording, so another survey needs its own answers.

**Video 9 shows the invitation in Mailpit** (`MAILPIT_URL`, default `http://localhost:8025`), the
development mailbox of the compose stack.

To try a video's steps without the voice, `node tools/record.mjs <work folder> <number> --dry`
walks it and leaves a screenshot for each line in `<work folder>/<NN>/dry/`. A dry walk changes
the console as a take does, so restore the snapshot before the real one.

## When the voice misreads a word

`PHONEMES=1 python tools/narrate.py tutorial_scripts.md <number> /tmp/x` prints what will be
said. Respell a word written for the eye in `RESPELL` (".esurvey" is said "dot e survey"), or
correct the phonemes in `SAID`.

Check every new line that holds a word spelled one way and said two: use, close, read, live,
record, progress, export. The voice picks one reading without the sentence ("Close" came out as
the opposite of far, "lives here" as in nine lives), and `SAID` holds the corrections.

A line that ends by naming the next video ("Next: users.") is spoken in two parts with a
one-second pause between them (`NEXT` and `PAUSE` in `narrate.py`).

## When a screen changes

A take that cannot find a control stops with the control's name and leaves
`work/failed-<number>.png`. Correct the step in `videos.mjs` and the row in
`tutorial_scripts.md`, then record that video and those after it that show the change.

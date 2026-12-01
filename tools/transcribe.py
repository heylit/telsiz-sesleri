import glob, subprocess, numpy as np, sys
from faster_whisper import WhisperModel
model = sys.argv[1]
m = WhisperModel(model, device="cpu", compute_type="int8")
V = {"ham": "anull", "filtreli": "highpass=f=250,lowpass=3600,dynaudnorm"}
out = []
for f in sorted(glob.glob("app/src/main/assets/mp3/*.mp3")):
    n = f.split("/")[-1][:2]
    r = []
    for af in V.values():
        a = np.frombuffer(subprocess.run(["ffmpeg", "-v", "error", "-i", f, "-af", af + ",apad=pad_dur=0.6",
                                          "-ac", "1", "-ar", "16000", "-f", "f32le", "-"], capture_output=True).stdout, np.float32)
        segs, _ = m.transcribe(a, language="tr", beam_size=5, vad_filter=False,
                               condition_on_previous_text=False, without_timestamps=True)
        r.append(" ".join(s.text.strip() for s in segs))
    line = n + " | " + " | ".join(r)
    print(line, flush=True)
    out.append(line)
open(f"transcripts/{model}.txt", "w").write("\n".join(out) + "\n")

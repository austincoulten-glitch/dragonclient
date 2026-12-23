sudo apt-get install -y -q xvfb libgl1-mesa-dri > /dev/null
export LIBGL_ALWAYS_SOFTWARE=1
mkdir -p out
{ gradle build -q && timeout 1500 xvfb-run -a -s '-screen 0 1280x720x24' gradle runClientGameTest; } > run.log 2>&1
find . -path '*screenshots*' -name '*.png' -exec cp {} out/ \;
grep -E -B2 -A8 'error:|went wrong|AUDIT|EVERYTHING|JUMPDEBUG|PACKS|Exception|Caused by|/ERROR|FAILED|crash' run.log | grep -vE 'narrator|flite|Realms|ALSA|OpenAL|SoundSystem' | head -150 | cut -c1-260 > out/log.txt
tail -30 run.log | cut -c1-200 >> out/log.txt
cd out && git init -q && git add . && git -c user.name=ci -c user.email=ci@localhost commit -qm shots
git push -qf "https://x-access-token:$TOKEN@github.com/$GITHUB_REPOSITORY" HEAD:refs/heads/shots

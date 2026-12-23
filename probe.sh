gradle build -q >/dev/null 2>&1 || true
J=""
for j in $(find ~/.gradle .gradle -name '*.jar' 2>/dev/null); do
  if unzip -l "$j" 2>/dev/null | grep -q 'assets/minecraft/post_effect/'; then J="$j"; break; fi
done
{
echo "JAR $J"
unzip -l "$J" | grep -E 'post_effect/|shaders/post/|shaders/core/screenquad|shaders/include/' | awk '{print $4}'
for f in assets/minecraft/post_effect/invert.json assets/minecraft/post_effect/blur.json assets/minecraft/shaders/post/invert.fsh assets/minecraft/shaders/post/blit.fsh assets/minecraft/shaders/core/screenquad.vsh assets/minecraft/shaders/post/blur.fsh assets/minecraft/post_effect/transparency.json; do
  echo "=== $f"; unzip -p "$J" "$f" 2>/dev/null
done
} > sig.txt 2>&1
mkdir out && cp sig.txt out/ && cd out && git init -q && git add . && git -c user.name=ci -c user.email=ci@localhost commit -qm sig
git push -qf "https://x-access-token:$TOKEN@github.com/$GITHUB_REPOSITORY" HEAD:refs/heads/shots

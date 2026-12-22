# Temporary: report compile errors and Minecraft method signatures as annotations.
emit() { printf '::notice title=%s::%s\n' "$1" "$(head -c 60000 "$2" | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}')"; }
grep -E -A4 'error:|warning:|What went wrong' build.log > errors.txt || true
emit errors errors.txt
JAR=$(find ~/.gradle .gradle -name '*.jar' -path '*1.21.11*' -name 'minecraft*' ! -name '*sources*' 2>/dev/null | head -20)
: > sig.txt
for c in client.render.GameRenderer client.render.fog.FogRenderer client.gui.hud.InGameOverlayRenderer client.gui.hud.InGameHud client.render.item.HeldItemRenderer client.network.AbstractClientPlayerEntity 'client.world.ClientWorld$Properties' entity.LivingEntity client.gui.hud.debug.DebugHudEntryList client.gui.hud.debug.DebugHudProfile client.gui.hud.debug.DebugHudEntries; do
  for j in $JAR; do
    if unzip -l "$j" | grep -q "net/minecraft/$(echo "$c" | tr . /).class"; then
      echo "== $c" >> sig.txt
      javap -p -cp "$j" "net.minecraft.$c" | grep -E 'getFov|bobView|tiltView|applyFog|UnderwaterOverlay|renderCrosshair|renderFirstPersonItem|getFovMultiplier|getTimeOfDay|getHandSwingDuration|DebugHud|isEntryVisible|toggleVisibility|CHUNK' >> sig.txt
      break
    fi
  done
done
emit signatures sig.txt
grep -E -A6 'AUDIT|Mixin apply|InvalidInjection|Exception|Caused by|/ERROR|/FATAL' run.log | head -150 > run.txt || true
emit launch run.txt

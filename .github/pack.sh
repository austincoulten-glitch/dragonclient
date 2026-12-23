# Builds dragonclient.mrpack (Minecraft + Fabric + Fabric API + this mod) and publishes it.
set -euo pipefail
mkdir -p pack/overrides/mods out
JAR=build/libs/dragonclient-0.6.1.jar
cp "$JAR" pack/overrides/mods/
cp "$JAR" out/dragonclient.jar
curl -sfG https://api.modrinth.com/v2/project/fabric-api/version --data-urlencode 'game_versions=["1.21.11"]' |
  jq '[.[] | select(.version_number=="0.141.6+1.21.11")][0].files[0]
      | {path:("mods/"+.filename), hashes:{sha1:.hashes.sha1, sha512:.hashes.sha512}, downloads:[.url], fileSize:.size}' > api.json
jq -e '.fileSize > 0' api.json > /dev/null
jq -n --slurpfile f api.json '{formatVersion:1, game:"minecraft", versionId:"0.6.1", name:"dragonclient",
  files:$f, dependencies:{minecraft:"1.21.11", "fabric-loader":"0.18.1"}}' > pack/modrinth.index.json
(cd pack && zip -qr ../out/dragonclient.mrpack .)
unzip -l out/dragonclient.mrpack
gh release view v0.6.1 >/dev/null 2>&1 && gh release upload v0.6.1 out/dragonclient.mrpack out/dragonclient.jar --clobber ||
gh release create v0.6.1 out/dragonclient.mrpack out/dragonclient.jar --title "dragonclient 0.6.1" --notes "Import dragonclient.mrpack in the Modrinth App." --latest

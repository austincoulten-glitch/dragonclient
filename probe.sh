gradle build -q >/dev/null 2>&1 || true
CP=$(find ~/.gradle .gradle -name '*.jar' \( -path '*1.21.11*' -o -path '*fabric-api*' \) ! -name '*sources*' | grep -E 'minecraft|fabric-' | tr '\n' ':')
d() { echo "## $1"; javap -p -cp "$CP" "$1" 2>/dev/null | grep -E "${2:-.}" | grep -vE 'lambda\$' | sed 's/net\.minecraft\./m./g;s/public //g'; }
{
d net.minecraft.client.render.GameRenderer 'ost|ffect|Shader|overlay|Overlay'
d net.minecraft.client.gl.PostEffectProcessor
d net.minecraft.client.render.OverlayTexture
d net.minecraft.client.texture.NativeImageBackedTexture 'Image|upload|Pixel'
d net.minecraft.client.render.entity.ItemEntityRenderer
d net.minecraft.client.render.entity.state.ItemEntityRenderState
d net.minecraft.client.gui.DrawContext 'drawGuiTexture|drawTexture\(|drawSprite'
d net.minecraft.client.render.entity.LivingEntityRenderer 'getRenderLayer|Alpha|alpha|translucent|updateRenderState|render\('
d net.minecraft.client.render.entity.state.LivingEntityRenderState 'invisible|Alpha|alpha|flip|hurt'
d net.minecraft.world.World 'Time|Star|Rain|Thunder'
d net.minecraft.client.world.ClientWorld 'Time|Star|Rain'
d net.minecraft.client.render.Camera 'Yaw|Pitch|getRotation|Pos'
d net.minecraft.client.render.state.CameraRenderState
d net.minecraft.client.particle.ParticleManager 'addParticle|Particle\('
d net.minecraft.client.MinecraftClient 'getFramebuffer|getCurrentFps|getRenderTickCounter'
d net.minecraft.client.gui.hud.InGameHud 'renderHotbar|renderStatus|renderCrosshair|renderMainHud'
d net.minecraft.client.render.entity.PlayerEntityRenderer 'updateRenderState|renderLabel|renderArm'
d net.minecraft.client.render.entity.EntityRenderer 'render\(|renderLabelIfPresent|hasLabel|updateRenderState'
d net.minecraft.client.render.WorldRenderer 'Chunk|chunk|BuiltChunk'
d net.minecraft.client.render.chunk.ChunkBuilder 'Section|build'
d net.minecraft.client.resource.server.ServerResourcePackLoader
d net.minecraft.client.gui.screen.pack.PackScreen
} > sig.txt 2>&1
mkdir out && cp sig.txt out/ && cd out && git init -q && git add . && git -c user.name=ci -c user.email=ci@localhost commit -qm sig
git push -qf "https://x-access-token:$TOKEN@github.com/$GITHUB_REPOSITORY" HEAD:refs/heads/shots

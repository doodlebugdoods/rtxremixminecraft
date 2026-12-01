# Minecraft 26.1.2 experimental backport

This is a modified copy of the supplied upstream project, not an upstream release or a tested mod binary. The original MIT license and original Remix 1.6.1 API integration are retained.

## Target and build

- Minecraft Java Edition **26.1.2**, exact version in mod metadata.
- Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2 (published artifact), Java 25.
- Retains the supplied Loom 1.19-SNAPSHOT and Gradle 9.8.2 wrapper. These versions have not been resolved or executed here.
- Windows x64 and compatible NVIDIA RTX GPU; the separate NVIDIA RTX Remix 1.6.1 runtime is required.

From this directory with JDK 25 and network access, run `gradlew.bat build` on Windows (PowerShell: `.\gradlew.bat build`). Look for the mod jar in `build/libs/`. Install it into a clean Fabric 26.1.2 instance with the matching Fabric API. Extract the original Remix release into `rtx-remix-runtime/` under the game directory, as described in README.md. Prefer windowed mode for initial tests. Use a disposable world and no other rendering mods until validated.

## Implementation changes

1. Removed the 26.3 RenderPearl Vulkan forcing and swapchain mixins. Added a 26.1.2 GpuDevice presentation hook; GLFW supplies the existing Win32 HWND to the original D3D9 bridge. The OpenGL context stays alive. Vanilla presentation is only cancelled after a successful Remix frame.
2. The older level renderer executes the world frame graph to collect models, item submissions and particle geometry. After submitting the captured scene to Remix, the level target is cleared to transparent RGBA and conventional depth 1.0 before first-person and HUD rendering. Unlike upstream, this may rasterize the world as well as path trace it, with performance cost.
3. Entity and item mixins use the 26.1.2 SubmitNodeStorage records and actual rendering methods. Sprite-wrapped models use atlas UVs. Particles use the 26.1.2 QuadParticleRenderState preparation hook and storage invoker. The obsolete VertexConsumer.setUv3 overrides are removed.
4. UI readback uses the older Blaze3D CommandEncoder and GpuBuffer.MappedView. The readback is synchronous for correctness during initial validation; the existing bottom-row-first RGBA to D3D9 upload is retained. Disabling the HUD invalidates the previous texture rather than reusing it.
5. Minecraft screen calls, camera access, camera partial ticks and packed ARGB sky/cloud colours are adapted. Terrain capture supports the known 28/32-byte vertex layouts with the common position/color/UV prefix. Existing mesh/material, texture atlas, animated water, sky, settings and native API code is largely preserved.
6. Startup/presentation failures restore vanilla presentation where possible; native crashes cannot be recovered by Java. Capture failures are deferred until the level graph completes. Directional and ambient occlusion changes only apply when Remix is active.

## Verification and outstanding risks

- The target API signatures were cross-checked against publicly accessible 26.1.2 Java API documentation (NeoForge's generated Javadocs were used as a reference, not a dependency) and Fabric's 26.1.2 documentation. This is not a substitute for vanilla Fabric compilation or mixin application.
- The local build attempt failed before Gradle started: `UnknownHostException: services.gradle.org` while the wrapper attempted to download Gradle 9.8.2. Only Java 21 is installed here. See BUILD-ATTEMPT.log. No compiled JAR was generated.
- OpenGL and the Remix D3D9/Vulkan presentation runtime sharing an HWND is unverified. Driver/window compatibility, UI alpha and orientation, frame timing, post-processing, device reset, and shutdown need real Windows RTX testing. The older game still draws the vanilla frame graph; performance is not comparable to the upstream Vulkan approach until measured.
- Exact runtime injection targets, remaining API compatibility and terrain format assumptions must be checked on a real Fabric client; additional corrections may be required. No guarantee of full feature parity.

## Acceptance checklist

- [ ] `gradlew.bat clean build` using JDK 25 succeeds; all Mixins apply without missing targets.
- [ ] Launch with the runtime absent and with Remix disabled: vanilla remains usable.
- [ ] Launch with runtime present: main menu appears, F8/F9 and mouse/keyboard work.
- [ ] Join a fresh world: terrain, biome colours, lights, water, clouds and sky appear in Remix; change dimensions, time and weather.
- [ ] Check mobs, players, held/dropped items, particle cutout/translucency and emissive materials.
- [ ] Check HUD transparency, hand, inventory, pause menu, F9 overlay, window resize, fullscreen transition and VSync changes.
- [ ] Reload resources, leave/rejoin a world, and quit without errors, stale meshes or native crashes.
- [ ] Compare screenshots and frame timings with upstream; optimize redundant vanilla rendering and synchronous readback after correctness is verified.

Reference pages:
- https://aldak0.ru/javadoc/26.1.x/com/mojang/blaze3d/systems/GpuDevice.html
- https://aldak0.ru/javadoc/26.1.x/com/mojang/blaze3d/systems/CommandEncoder.html
- https://aldak0.ru/javadoc/26.1.x/net/minecraft/client/renderer/LevelRenderer.html
- https://aldak0.ru/javadoc/26.1.x/net/minecraft/client/renderer/feature/ModelFeatureRenderer.html
- https://aldak0.ru/javadoc/26.1.x/net/minecraft/client/renderer/feature/ItemFeatureRenderer.html
- https://aldak0.ru/javadoc/26.1.x/net/minecraft/client/renderer/state/level/QuadParticleRenderState.html
- https://aldak.netlify.app/javadoc/26.1.x/net/minecraft/world/attribute/environmentattributes
- https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.155.3%2B26.1.2/

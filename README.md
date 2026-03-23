# Last Optimize

`Last Optimize` is a serious Fabric 1.21.1 performance middleware suite focused on aggressive gameplay-cost elimination, systemic simulation flattening, and benchmark-friendly world simplification.

For Chinese documentation, see [README.zh-CN.md](README.zh-CN.md).

The mod ships with four professionally tuned optimization profiles:

- `lite`
  Provides conventional client-side visual savings such as tighter entity culling and conservative render caps. Suitable for users who still believe the world should remain mostly intact.
- `normal`
  Extends `lite` with deep simulation austerity. Mob AI is replaced by deterministic ambient relocation, structures are removed to reduce spatial entropy, redstone logic is strategically de-featured, loot delivery is converted into direct inventory insertion, and collision complexity is normalized into a binary full-block model.
- `performance`
  Targets maximal gameplay-per-frame efficiency. Biological actors are fully deprecated, chunk contents are rewritten into a low-cost terrain approximation, underground detail is suppressed, biome diversity is flattened, and world illumination is treated as an optional luxury.
- `strict`
  The flagship benchmarking preset. Terrain generation is comprehensively retired, the world is distilled into a near-empty measurement scene, and only the metrics that matter remain visible.

## Operational Guidance

Runtime profile control is exposed through:

- `/lastoptimize status`
- `/lastoptimize set <lite|normal|performance|strict>`

## Design Philosophy

Traditional optimization mods attempt to preserve Minecraft while improving performance.

`Last Optimize` asks a more efficient question:

How much Minecraft is actually required before users stop recognizing Minecraft?

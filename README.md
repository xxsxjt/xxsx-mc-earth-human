[English](README.md) | [简体中文](README.zh-CN.md)

# Earth: Human (`earth_human`)

`Earth: Human` is a standalone Minecraft mod that simulates realistic human physiology, environmental stressors, injuries, care, and exercise constraints without forcing hard dependencies on sibling Earth-series mods.

- `release/neoforge-26.1.2` targets **MC 26.1.2 / NeoForge 26.1.2.124**; `main` targets **MC 26.2 / NeoForge 26.2.0.93**.
- Design & audit references: [docs/initial-plan.md](docs/initial-plan.md), [docs/CURRENT_AUDIT_20260719.md](docs/CURRENT_AUDIT_20260719.md), [docs/compatibility.md](docs/compatibility.md), [docs/earth-ecosystem-integration-roadmap.md](docs/earth-ecosystem-integration-roadmap.md).

## Key Features (`v0.1.20` Beta)

- **Core Physiological States**: Server-authoritative hydration, body temperature, fatigue, and continuous activity load tracked from per-tick vanilla movement statistics (walking, sprinting, swimming, climbing, vehicles, elytra, flight).
- **Non-Intrusive Health & Three-Zone Integrity**: Preserves vanilla hearts, armor, absorption, and other mods' combat damage flow; tracks Head (5), Torso (7), and Limbs (8) integrity independently (optional per-part HP bridging lives in the separate `Earth Human: Body Health` addon).
- **HUD & Full Status Panel**: Survival/Adventure HUD above hunger plus customizable corner body-doll silhouette (`green -> red -> black`), full 4-tab status panel (`/eh status` or Field Health Record), and `earth_human-common.toml` presets (Relaxed / Standard / Realistic / Custom).
- **Field Care & Items**: 25 modern 32px field-health items (canteen with water-source refilling, oral rehydration salts, electrolyte tablets, recovery tea, energy bars, heat/cold packs, thermal blanket, bandages, antiseptics, first-aid kit, protective mask, thermometer) using public item tags for zero-hard-dependency mod/datapack compatibility.
- **Exercise & 3D Training Stations**: Resistance bands, training mat, and dumbbells double as placeable 3D training-station blocks with server-timed sessions, automatic third-person view during workouts, `/eh exercise` commands, and custom `earth_human:muscle_strain` status.
- **Public API & Integrations**: `EarthHumanApi v1` for server-authoritative fatigue/injury recovery; optional `earth_online_arcana` adaptation bonuses; bilingual `zh_cn` / `en_us` localization.

## Governance & Compliance

- [NOTICE.md](./NOTICE.md) — Original authorship, public API/format references & non-affiliation notice
- [CONTRIBUTING.md](./CONTRIBUTING.md) — Contribution & bilingual documentation guidelines
- [SECURITY.md](./SECURITY.md) — Security policy & issue reporting
- [CHANGELOG.md](./CHANGELOG.md) — Version history
- [LICENSE](./LICENSE) — GNU AGPLv3

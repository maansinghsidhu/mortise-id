# MortiseID — Design Identity & Visual Craft

## 1. Design Archetype: Organic Calm (Archival Collector Workshop)
MortiseID replaces generic sterile utility templates with a warm, tactile **Archival Collector Workshop** aesthetic designed for estate sales, dimly lit barns, and antique booths. Every surface echoes aged linen archival cards, rubbed walnut, and verdigris brass patina.

## 2. Verified Brand Color System (`>= 4.5:1` WCAG AA Contrast)
Material You dynamic color is exposed as an **optional** Settings toggle (default **OFF**) so MortiseID's signature palette defines every first launch and storefront screenshot.

### Light Theme (Daylight Estate & Porch Inspection)
| Token | Hex | Contrast Pairing | Ratio |
|---|---|---|---|
| `Surface` / `Background` | `#F7F2EB` (Warm Raw Linen) | `OnSurface` `#1E1712` | `15.4:1` |
| `SurfaceContainer` | `#EFE8DD` (Archival Card) | `OnSurfaceVariant` `#57483B` | `6.7:1` |
| `Primary` | `#8C4A27` (Burnished Walnut Rust) | `OnPrimary` `#FFFFFF` | `6.3:1` |
| `Secondary` | `#4E6E58` (Verdigris Patina) | `OnSecondary` `#FFFFFF` | `5.7:1` |
| `Tertiary` | `#7A5B26` (Aged Foundry Brass) | `OnTertiary` `#FFFFFF` | `6.0:1` |
| `Error` | `#9E2A2B` (Oxblood Seal) | `OnError` `#FFFFFF` | `6.8:1` |

### Dark Theme (Attic & Barn Inspection)
| Token | Hex | Contrast Pairing | Ratio |
|---|---|---|---|
| `Surface` / `Background` | `#18130F` (Charred Oak) | `OnSurface` `#F3ECE3` | `15.2:1` |
| `SurfaceContainer` | `#221B15` (Smoked Walnut) | `OnSurfaceVariant` `#CBBDAE` | `8.9:1` |
| `Primary` | `#E4A882` (Warm Cherry Heartwood) | `OnPrimary` `#3D1905` | `7.5:1` |
| `Secondary` | `#A5C7AF` (Sage Verdigris) | `OnSecondary` `#142B1C` | `8.7:1` |
| `Tertiary` | `#DFC186` (Polished Brass) | `OnTertiary` `#342304` | `9.6:1` |
| `Error` | `#F29B9B` (Soft Oxblood) | `OnError` `#4B0E0E` | `7.4:1` |

## 3. Typography & Tabular Numerals
- **Display & Editorial Headings (`Display`, `Headline`, `Title`)**: **Libre Baskerville** (`Regular 400`, `Bold 700`) — authoritative auction-catalog serif.
- **UI Body, Labels & Metrics (`Body`, `Label`)**: **Inter** (`Regular 400`, `Medium 500`, `SemiBold 600`, `Bold 700`).
- **Tabular Numerals (`fontFeatureSettings = "tnum"`)**: Applied to every era range (`1870–1895`), caliper pitch (`1:6.5`), saw kerf (`1.1 mm`), cost breakdown (`$42.50`), and confidence percentage (`92%`) so numbers never jitter during slider interaction.
- **150% Font Scale Resilience**: All cards use intrinsic/scrollable layouts with `minHeight` (never fixed tight heights) and `maxLines = 3` + ellipsis only where secondary metadata wraps safely.

## 4. Signature Interactive Control & Motion
- **Interactive Joinery Cross-Section Comparator (`JoineryComparatorCanvas`)**:
  - Custom Compose `Canvas` rendering real-time geometric pin-and-tail cross sections for **Hand-Cut Dovetail**, **Knapp Scallop-and-Dowel**, and **Router Machine Dovetail**.
  - **Live Caliper-Pin Overlay**: Draggable/slider-driven brass caliper jaws measuring tail pitch (`1:4.0` to `1:9.0`) and saw kerf width (`0.4 mm` to `2.4 mm`) with `HapticFeedbackType.TextHandleMove` detents.
  - **Flip-Card Era Timeline (`EraTimelineFlipCard`)**: 3D `graphicsLayer { rotationY }` flip card switching between the structural joint callout diagram and the historical era window + dealer valuation multiplier.

## 5. UX Navigation Paradigm: Multi-Angle Inspection Checklist & Joinery Tree Wizard
- **Inspect**: 3-step guided structural wizard (`1. Drawer Joinery` -> `2. Saw & Mill Marks` -> `3. Hardware & Veneer`) + live Canvas Comparator + Era Verdict Flip-Card + Save to Estate Ledger.
- **Species**: Hardwood grain & patina reference deck (Walnut, Teak, Tiger Oak, Mahogany, Cherry) with interactive UV/ammonia aging & pore/ray comparison.
- **Estimate**: Offline antique flip & restoration material estimator (stripper, shellac flakes, veneer patch, period brass pulls) + Estate Piece Ledger with Photo Picker, CSV export, and walkthrough filtering.
- **Studio**: Pro Gemini 2.5 Flash macro joint/stencil inspector, Gallery Hang-Tag PDF generator, Booth ROI analytics, optional tenant-scoped Google Sync, and Settings (Dynamic Color, Pro Preview toggle, Plan upgrade).

## 6. Native Android Superpowers
- **Static & Dynamic App Shortcuts (`res/xml/shortcuts.xml` + `ShortcutManagerCompat`)**:
  - *"Date a Drawer Joint"* -> deep-links straight into the Joinery Tree Wizard.
  - *"New Estate Walkthrough"* -> opens the Estimate/Ledger tab with the New Walkthrough modal ready.
- **Share-Sheet Intake (`ACTION_SEND` image/* & text/plain)**:
  - Shares close-up antique photos or listing snippets from Gallery/Marketplace apps straight into MortiseID's Macro Inspector.

## 7. Accessibility & Testing Contract
- Minimum `48.dp` touch targets on every icon button, chip, step pill, and card CTA.
- `Modifier.semantics { testTagsAsResourceId = true }` on root `Scaffold` AND every `ModalBottomSheet` / `AlertDialog` root content node.
- `statusBarsPadding()` on custom top bar; edge-to-edge `enableEdgeToEdge()` enabled cleanly.

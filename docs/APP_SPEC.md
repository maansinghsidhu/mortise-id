# MortiseID (`mortise-id`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #74 of 150 (Wave 3 · Position #14/30)
- **Package ID:** `com.northfield.mortiseid`
- **Google Play Title (`<= 30` chars):** `MortiseID: Antique Wood Guide`
- **Cluster & Pillar:** `B2` — Collector, Vintage, Numismatic, Horology & Thrift Appraisal Studios (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **89/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `mortise-id-hiheb`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `mortise-id`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mortise-id`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Date antique joinery, hardware & wood patina.
- **Competitor Gap Verified:** Antique dealers and estate pickers complain that photo-only antique identifiers give useless generic labels ("wooden dresser") because they ignore structural construction tells like hand-cut vs Knapp/machine dovetails, saw marks, and period hardware screws.
- **Primary ASO Keyword:** `antique furniture identifier`
- **Secondary ASO Keywords:** `dovetail joint dating`, `mid century furniture id`, `wood grain identifier`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Multi-Angle Inspection Checklist & Joinery Tree Wizard**
- **Design Archetype:** Organic Calm
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F2EB` · Dark Surface: `#18130F`
  - Primary Accent: `#8C4A27` · Secondary Accent: `#4E6E58`
- **Typography Pairing:** Libre Baskerville + Inter (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Joinery Cross-Section Comparator (hand-cut vs Knapp scallop vs router machine dovetail) with live caliper-pin overlay and flip-card era timeline
- **Native Android Superpower:** Static & Dynamic App Shortcuts ("Date a Drawer Joint", "New Estate Walkthrough") + Share-Sheet intake
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Deterministic antique & mid-century furniture dating engine using structural evidence inputs (dovetail geometry, kerf/circular-vs-pit saw marks, veneer thickness, slotted-vs-Phillips hardware, caster/pull motifs, and wood patina/grain taxonomy) with restoration/refinishing cost estimator.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Offline interactive Dovetail, Saw-Mark & Hardware Era Dating Wizard (1750-1980) with annotated diagrams
- Hardwood grain & patina visual comparison deck (walnut, teak, tiger oak, mahogany, cherry)
- Antique flip & restoration material estimator (stripper, shellac, veneer patch, hardware) offline
- Local Piece Ledger with Android Photo Picker galleries and CSV/text share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`mortiseid_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`mortiseid_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`mortiseid_pro_lifetime`): `$54.99`
- **Pro Features:**
- Gemini 2.5 Flash macro drawer-joint, wood-grain, and burnt-in maker stamp analyzer
- Multi-device Cloud Firestore estate walkthrough & showroom inventory sync via Google Sign-In
- Printable gallery-style Hang-Tag & Provenance PDF sheet with era proof checklist for antique booths
- Booth inventory turnover analytics & restoration ROI comparison across furniture periods
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash joinery, wood-grain & maker-stencil inspector: analyzes close-up photos of drawer sides, under-seat stencils, and brass hardware to narrow construction era, wood species, and workshop origin in JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`furniture_pieces`, `estate_walkthroughs`, `restoration_estimates`, `dealer_tags`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-dovetail-hardware-era-wizard.yaml`
- `.maestro/02-wood-species-deck-and-flip-calc.yaml`
- `.maestro/03-pro-ai-joinery-scan-and-tag-pdf.yaml`

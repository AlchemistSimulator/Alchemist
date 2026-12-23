# Compose UI: road to Swing parity

Working plan for PR #5554 (`compose-ui`). The goal is to make `alchemist-composeui` a full replacement for `alchemist-swingui`, running both stand-alone (desktop) and in the browser, with an effect system built from toggleable effect groups and support for map environments.

Each checkbox is a commit-sized step. Work one step at a time and commit before starting the next.

## Next steps

1. [ ] **Revise and refactor together** (next): go through the current classes of the project as a whole, for duplicated logic, names and responsibilities that drifted, misplaced helpers, and members out of the AGENTS.md order, and refactor them together.
   - [x] `effect` → `canvas`: the effect system (interfaces, parameters, groups, configuration, catalog, files, DSL, scene, values and colours) in `canvas`; the effects themselves in `canvas.effects`, a package that effects written elsewhere can mirror.
   - [x] `canvas` keeps only the API (`Effect`, `NodeEffect`, `SceneEffect`, `EffectParameter`, `ScreenScene`, `ScreenCorner`, `ScreenLink`, `TrailPoint`, `CornerDrawing`, `Stackable`); the rest goes to `canvas.values` (`ValueSource`, formerly `NodeValue`, and the settings following it), `canvas.coloring`, `canvas.grouping`, `canvas.dsl` and `canvas.effectcatalog`.
   - [x] `discovery`: `registryOf(kind)` gives every `Discoverable` of a `DiscoverableKind` that the discoverers of the platform find (`PlatformDiscoverers`, an actual object), discovered once, the first time it is asked for. Everywhere the resources (`files/discovery/<Type>.json`, each entry tagged by its `type`), on the JVM the classpath too; the web preloads the files in `main`, as it reads them only while suspending. `ColorMode` is an interface (`Blend`, `Hue`, `Brightness`), and modes and colour maps are `Palette`s (`Palette.KIND`), so new ones can be added without changing the UI; `ColorByValue` finds them through `registryOf`.
   - [x] Effects as `Discoverable`s too: the discoverers find each effect with its defaults (`EffectCatalog.KIND`, `files/discovery/Effect.json` for the built-in ones), and "+ Effect" adds them; `EffectType`, `ClassPathEffects` and `EffectCatalog.BUILT_IN` are gone. Effects from the classpath are saved through `EffectSerializers`, an actual object.
2. [x] **No rotation for round shapes:** shapes that look the same at any rotation (disc, ring; `NodeShape.rotationMatters`) neither show the rotation setting and its key nor read its value; the setting is kept for shapes that turn.
3. [ ] **Values written by the nodes:** each setting by value of `Nodes` (color, size, rotation) gets a toggle that writes the value next to each node.
   - The text has a configurable offset, computed from the node's current size (mind size by value), and sits at the top right by default.
   - Its color is selectable, defaulting to the node's color when the color is by value.
   - A slider sets the most characters to write. Numbers are shortened by dropping precision, not by cutting the text: with at most 3 or 4 characters, 1.234567e5 is `1e5`; with 5, `1.2e5`; below 3, nothing fits and it is `😵`.
4. [ ] **Node values:** an effect that writes, next to each node, the value of a molecule, or of a property the incarnation reads from it (Swing's "write the value"), reusing `ValueSource`.

---

## Phase 0: Cleanup

Make the module consistent with the rest of the repository before building on it.

### Build

- [x] Replace the hard-coded `kotlinx-coroutines-swing:1.10.2` with a catalog entry tied to `kotlinx-coroutines` (currently 1.11.0).
- [x] Use `jvmMain { }` instead of `val jvmMain by getting`, matching master (#5465).
- [x] Check that the `js` target from `kotlin-multiplatform-convention` and the `wasmJs` target both build. Drop either target only after a deliberate decision.

### Repository hygiene

- [x] Remove `SPEC.md` from the repository root.
- [x] Remove `alchemist-composeui/AI_CONTEXT.md`, which is out of date and lists files at old paths. Keep its still-valid invariants by moving them into KDoc or a short module README.
- [x] Remove commented-out code: the event-rate slider leftovers in `model/UiModel.kt` and `UiStore.kt`.
- [ ] Fix the 4 CodeFactor issues and the Sonar "new issues" on the PR.

### Code conventions

- [x] Remove `break`/`continue`:
  - `adapter/AlchemistNodeAdapter.kt`, `collectEdgeSnapshot`
  - `view/viewport/ViewportRendering.kt`
  - Use pipelines or `tailrec` instead.
- [x] Move shared helpers into internal plural `util` objects:
  - formatting (`formatFixed`, readable counts)
  - edge-key packing
  - geometry helpers
- [x] Split `UiStore.kt` (516 lines) into:
  - the store
  - the demo controller
  - selection/inspector reducers
- [x] Split `ViewportSurface.kt` (745 lines) into:
  - camera state
  - gesture handling (select / pan / drag)
  - keyboard handling
  - drawing
- [x] One non-private `@Composable` per file, named after it; private helpers stay with it. Split `ControlDock.kt` into `view/controls/`.
- [x] Reorder members according to `AGENTS.md`, in a separate `style` commit.
- [x] KDoc on every public declaration. Reduce visibility to `internal` wherever possible; the public API should be `ComposeMonitor` plus the effect/extension SPI.

### Behaviour fixes

- [x] Enter in the viewport selects "the first node". Remove it, or replace it with a meaningful action.
- [x] Nodes are all drawn with the same default accent. Until effects land, keep a neutral default.
- [x] `ComposeMonitor` on a headless JVM must not crash. Add `failOnHeadless` (default `false`) as in `SwingGUI`: log a warning and do nothing.
- [x] Closing the window calls `exitApplication()` only, so the simulation keeps running. Decide the close semantics, matching Swing's `EXIT_ON_CLOSE` default: terminate the simulation, then exit.
- [x] Check that the terminated/finished state is displayed when the simulation ends.
- [x] `throttleSimulation` sleeps on the simulation thread on every step. Keep it, but make sure pausing or terminating the simulation never waits on that sleep.

### Look and controls

Direction: a simulation-first sandbox, in the style of Universe Sandbox: a full-window viewport with small floating controls. From RTS games, keep box selection, shortcuts for everything, and group summaries.

- [x] Use the Alchemist icon (`site/static/images/logo.svg`, shipped as a resource of the module) as the application/window icon. The top left shows no icon or name: the window title is "Alchemist Simulator (<scenario>)".
- [x] `ComposeMonitor` takes the scenario name as `scenario`, shown in the window title. The loader does not pass it on its own: the scenario sets it, if wanted.
- [x] "To Step" defaults to the current step + 1; "To Time" defaults to the current time + 1. Keep them in sync while the simulation runs, unless the user is editing the field.
- [x] All controls in the bottom bar have the same height, and sit in one row.
- [x] Scale the whole UI (bottom bar included) with the window size, so it looks right at any screen size and density. Sizes come from the window, not from fixed `dp` values tuned on one screen.
- [x] Shortcuts help (bottom left): shown or hidden by the **?** button at the right end of the bottom bar, or by pressing H. Beside it, ✦ or G shows or hides the effect groups, and ⚙ the settings.
- [x] The viewport fills the window: no card frame or outer margins. The other controls float over it as translucent panels.
- [x] A handle line above the bottom bar, or the C key, hides it, leaving only the line, and shows it again. It starts visible.
- [x] Replace the bottom bar with one thin strip (about 48 dp), centred at the bottom, with the same height for every control:
  - [x] one Play/Pause toggle whose icon shows the state, replacing the Play and Pause buttons and the status pill;
  - [x] Step;
  - [x] time and step readouts;
  - [x] "To Time" and "To Step" boxes, kept separate because they use different scales;
  - [x] quick jumps: time +10, +100, +1000; step +N, +2N, +10N, where N is the node count; "to time" and "to step" are buttons, whose box defaults to +1, split by a line;
  - [x] the latest command wins: Play and Pause drop pending jumps, of several jumps the first one reached wins, and every jump ends paused;
  - [x] the pacing control (see [Pacing](#pacing));
  - [x] a ⚙ menu with the FPS and the links toggle, at the right end of the bar;
- [x] Let the monitor configure the quick jumps (`timeJumps`, `stepJumps`).
- [x] Make the inspector (right side bar) resizable by dragging its edge (240 dp to 70% of the window).
- [x] Let the inspector edit the contents of the selected nodes: change, add and remove molecules and their concentrations, for one node or for the whole selection. Values are parsed by the incarnation, and edits run on the simulation thread.
- [x] Selection actions overlay: hovering the bounding box of the selected nodes shows a small translucent control, near a corner so it neither hides nodes nor blocks box-selecting next to the selection, with three buttons:
  - [x] **Move**: the same drag as Ctrl+drag, keeping the grabbed point under the pointer while panning or zooming.
  - [x] **Clone**: the same drag, drawing the original nodes plus a translucent copy under the pointer; on release, the copies are added at the new positions, through `nodes.clone`: on the engine, `Node.cloneNode` and `addNode` between two steps.
  - [x] **Delete**: removes the selection at once, through `nodes.delete`. There is no undo: the engine disposes removed nodes, so bringing them back would only create new nodes.
  - [x] Keyboard shortcuts: Ctrl+D clones the selection a little down and right, Delete deletes it; both listed in the help.
- [x] Show the reactions of the selected nodes, read-only, between their concentrations and their position, as the Swing node tracker does. Their text is costly, so frames carry it only for the selected nodes; a newly selected node gets it through `display.inspect`, read on the simulation thread.
- [x] Material 3 (Compose 1.13), with a look closer to the heads-up display of a game than to an office application: dark translucent panels with a thin glowing border, cyan accent and amber highlights, glowing transport buttons, numbers in fixed-width digits. The panels read their colors from the theme (`Hud.colors`, provided by `AlchemistTheme`); the canvas keeps its own light colors (`Background`, `GridLine`, `CanvasAccent`).
- [x] Color the canvas through the effect system: a background scene effect (flat color or gradient), light by default, so that screenshots and image sequences choose it. `Backdrop` is a vertical gradient, flat if its two colors match, in a group of its own drawn first.
- [x] Panels that follow the canvas: a scene effect may tell the color it covers the canvas with (`SceneEffect.backdrop`, set by `Backdrop`), `EffectConfiguration.canvasOver` composes those shown, and `HudColors.over` picks dark glass over a light canvas, lighter glass over a dark one. The accent on the canvas (selection, dragging, halos) and the text on it follow too.
- [x] Show the capabilities of the nodes in the inspector, as a "Capabilities" section: each by its type, with its description when it says more; for a group, each type with how many of the nodes have it. In the model view, `CapabilitySnapshot(type, text)` and `NodeSnapshot.capabilities` replace the `properties` text, and `NodeRequest.properties` becomes `capabilities`: nothing on our side is called "properties".
- [x] Give the main capabilities a `toString` with their parameters, as for time distributions (`Type[name=value, …]`): those delegating with `by` and the data classes, which printed an identity hash or the whole node, the pedestrians, the social groups, the fields of view and the AIS vessels. `ProtelisDevice` still prints `PtDevice<id>`.

### Pacing

- [x] Replace the event-rate slider with explicit pacing modes:
  - events per second;
  - simulated time units per second (real-time with a speed multiplier; covers Swing's `R`);
  - maximum speed.
  One button per mode, plus a box for the rate, applied as it is typed.
- [x] Unlink the UI frame rate from the simulation pacing. The FPS cap (1 to 120, default 30, set live from a slider or a box in the ⚙ menu) only limits how often the UI redraws, so the simulation can run fast without the UI eating CPU. It must never slow down or speed up the simulation.
  Snapshots are built on the simulation thread, so they still cost it some time: at most one per frame, never more time than they leave to the simulation, and always one before a wait of a frame or more, so a slow pace never shows a stale step.

### Tests

- [x] Build JVM test scenarios through the Kotlin script DSL / generated factories instead of hand-made stubs:
  - `EngineUiCallbacksTest`
  - `EngineUiNodeMoveTest`
- [x] Use backtick test names and `kotlin.test` throughout; no timing-based assertions.

---

## Phase 1: Visual feedback loop

A way to look at the UI while developing, for both the developer and the agent.

- [x] **Snapshot renderer (JVM, headless).** A Gradle task, e.g. `alchemist-composeui:renderSnapshots`, that:
  - loads a set of scenario files from `src/jvmSnapshots/scenarios/*.alchemist.kts`, in a compilation of its own, so changing the tests does not run it again; it is not part of `check`, and renders each snapshot only until the UI stops changing;
  - runs each for a fixed number of steps with a fixed seed;
  - renders the full UI offscreen (`ImageComposeScene`) at a few sizes: wide, compact, and an inspector/effects panel open;
  - writes PNGs to `alchemist-composeui/build/ui-snapshots/<scenario>-<size>.png`.

  These are review images, not assertions, so they cannot become flaky tests. The agent can open the PNGs directly; the user can open the folder.
- [ ] **Canvas image sequences** (after the effect system, Phase 3). The same renderer writes a sequence of images of the canvas alone, without panels, at a chosen resolution: one image every chosen number of steps or amount of simulated time, numbered so they can be turned into a video. The canvas is drawn with the configured effects.
- [x] **Scripted UI states.** Each snapshot can declare UI actions to apply before rendering: select nodes, toggle groups, set zoom/pan, open panels. This lets one image show one specific feature.
  Done as a list per scenario in `SnapshotSpec`: size, selection, value editor, zoom, pan and keys, replayed as real input. Toggling effect groups comes with Phase 3.
- [x] **Live desktop run.** `alchemist-composeui:runScenario` launches the desktop UI on a chosen scenario (`-Pscenario=...`, from the repository root; the gradient test scenario by default) for hands-on inspection.
- [ ] **Live browser run.**
  - [x] `wasmJsBrowserDevelopmentRun` on the demo controller.
  - [ ] On an ongoing simulation, once Phase 4 serves one to the browser: a task like `runScenario` that starts the simulation with the server and opens the browser on it.
- [ ] **Browser snapshots (optional, later).** Headless Chromium screenshots of the wasm build, so both targets can be compared visually.
- [ ] **Scenarios.** Add `snapshots/` scenarios covering:
  - [x] a plain 2D grid (`grid.alchemist.kts`)
  - [x] a dense random deployment with links (`dense.alchemist.kts`, with many links)
  - obstacles
  - a map environment
  - a layer
  - navigation graph / cognitive agents
  - smartcam

  Phases 5–7 grow this set as their features land: the UI draws nodes and links only, so the others wait for the
  features that draw them, together with the modules and data files they need on the test classpath.

---

## Phase 2: Core architecture (prerequisite for effects and the browser)

Five layers, each depending only on those above it:

1. **The Alchemist model**, unchanged.
2. **`alchemist-immutable-model-view`**: a multiplatform, serializable, immutable view of the model.
3. **A GraphQL service** on layer 2, replacing the live surrogates of `alchemist-graphql-surrogates`.
4. **A WebSocket service** on layer 2, only if measurably faster than GraphQL for the browser UI.
5. **The Compose UI**, reading layer 2 in memory on the JVM, and through a service otherwise.

### Layer 2: `alchemist-immutable-model-view`

- [x] **Module.** Kotlin Multiplatform (JVM, JS, wasm), `@Serializable` types in `commonMain`, depending on nothing of Alchemist there; the snapshot builder in `jvmMain`, depending on `alchemist-api`.
- [ ] **Types**: a snapshot holding
  - [x] time, step, status (mirrored until Phase 8);
  - [x] nodes: id and position, plus what was asked for them (`NodeRequest`): some or all of their molecules with their concentrations, the numbers the incarnation reads from a molecule given a property (`PropertyRequest`, through `Incarnation.readConcentration`), the properties as text, and the reactions with their type, next occurrence, whether they can run, mean delay, time distribution, and their conditions and actions as text;
  - [x] the links of the nodes asking for them;
  - [x] the environment's own reactions (`Environment` is a `ReactionHost`), as `ReactionSnapshot`s, `null` unless asked for;
  - [ ] environment-level primitives: layers, obstacles, polygons, polylines, raster grids, markers, with the effects that draw them (Phase 3 and 6);
  - [ ] the coordinate system (Euclidean or geographic), with maps (Phase 5).

  Concentrations (`ConcentrationSnapshot`) keep their structure: numbers, booleans, collections (items, whether a set) and maps, each with its text; anything else is text. They are sent whole: the request bounds the cost, asking only for the molecules needed. A collection holding itself shows the cycle. Edits go back as text, parsed by the incarnation.
  Names: `XSnapshot` pictures one model thing X, the root being `Snapshot`; `XRequest` says what goes in an `XSnapshot`, or which Xs; plural names are kept for helper objects (`SnapshotFormats`, `EnvironmentSnapshots`).
  It is a description, not a checkpoint: no simulation can be rebuilt from it.
  JSON through `SnapshotFormats.json`, which keeps infinite and NaN values; ProtoBuf through `SnapshotFormats.protoBuf`, with fields numbered in declaration order. The ProtoBuf layout is not part of the Alchemist API: it may change in any release, so both ends must run the same version.
- [x] **Time distributions describe themselves.** Only `DiracComb` overrides `toString`; the others print `Class@hash`, which is what a reaction's time distribution shows. Give each one a `toString` with its parameters, and `SAPEREExponentialTime` its rate equation, which today only `SAPERENodeReaction.schedulingAsString` (protected) shows.
- [x] **Complete types, partial instances.** A snapshot holds only what its consumer asked for: GraphQL, the selection set of the query; the UI, every node with what its effects need (Phase 3), and everything about the selected nodes. Whatever was not asked is absent, never empty, so absent and empty stay distinct. A `SnapshotRequest` holds the nodes within a region (`RegionRequest`, a `BoundingBox`, or all the space), some nodes by id wherever they are (`NodeIdsRequest`), and parts of the environment (`EnvironmentRequest`); each node carries what the region and its id ask for (`NodeRequest`: molecules through `MoleculeRequest`, reactions, properties, links), and its position. Links go with the nodes asking for them; the other end of a link leaving the region comes with its position only. ProtoBuf reads an empty collection back as `null`, so only JSON keeps the two apart.
- [x] **Snapshot builder** (JVM): builds a snapshot from an `Environment` and a `SnapshotRequest`, merged with `SnapshotRequest.plus`, on the simulation thread, in one go, so that every part refers to the same step. Links are not sampled: the region bounds their number.
- [ ] **Freshness and cost.**
  - [x] Latest snapshot wins (conflated `StateFlow`): a slow consumer skips snapshots, but never shows an old one; the last one after pause or termination is always sent. `SnapshotMonitor` publishes once initialized, at the steps its consumer marks as due, when the request changes, on `refresh()` (called after pausing), and at the end.
  - [x] **Global figures.** A snapshot counts every node (`Snapshot.nodeCount`), sent or not: quick jumps and the viewport description use it.
  - [ ] The bounds of all nodes, for a "fit everything in view" command: the view is framed once, on the first snapshot, which holds every node.
  - [ ] Over the network (Phase 4), node data may go as changes against the last snapshot received, keyed by node id, with a full snapshot on (re)connection.

### Layer 5: the UI on layer 2

- [x] **Session abstraction** in `commonMain`: a `SimulationSession` with `snapshots: StateFlow<…>`, what to include (selection, effect requirements), commands (play, pause, step, go to time/step, move/clone/delete nodes, set concentrations, set pacing), and the active effect configuration (Phase 3). The UI derives its `SnapshotRequest` from the selection, the effects shown, and the inspector, and folds each snapshot into its state (`ComposeUiController.sync`). Dialogs and the pace still go to the UI store: `RemoteSession` will need them as results or state of their own.
  - [x] `LocalSession` (JVM): in memory, on the engine commands and a `SnapshotMonitor`, fed by `ComposeMonitor` at the steps its frame schedule picks.
  - `RemoteSession` (common): through a service, in Phase 4.
- [x] **Environment inspector.** Show the environment's reactions, read-only, like those of a node: in an inspector panel opened when no node is selected, or from a control in the bottom bar. The snapshot carries them only while the panel is open. A small see-through "Inspect Environment" button, right of the scale legend, opens it in place of any selected nodes, or closes it if shown; so does Z. The environment inspector has no subtitle. While the inspector is open, the legend and the button move left of it and above the dock, so neither covers them.
- [x] The engine monitor and the demo produce snapshots; the view reads them. Commands wait for a fresh snapshot, so a jump or Step shows the nodes where it paused. composeui's own link sampling (`EdgeSnapshot`, `EdgeKey`) and adapters are gone; the inspector shows the node properties.
- [x] The UI state keeps the last snapshot as it came, beside its own state (selection, links shown, summary): `ViewportScene` and `ViewportNode` are gone, and the viewport, the inspector and the value editor read the nodes of the snapshot. `compose-stability.conf` tells Compose that snapshots never change.
- [x] **Projection abstraction**: `WorldProjection` maps world positions to the screen, with no pan and no zoom; `EuclideanProjection` now, Web Mercator in Phase 5. Drawing, hit-testing and selection work on the positions it gives; drags move nodes through it, and the scale legend measures a grid step at the viewport center through it, since on maps the scale changes from place to place.
- [x] Move the demo controller onto a `FakeSession` so the browser demo exercises the same code paths: `DemoSession` keeps a full snapshot, and publishes what the request asks for.

---

## Phase 3: Effect system with effect groups

### Model (`commonMain`, `@Serializable`)

- [x] `Effect`: `name`, `enabled`, plus the parameters of its type, as properties. Ids come with the effects panel, if editing needs them.
  - [x] **Node effects** are applied to each visible node. `Nodes` draws each node as a disc, a ring, a square, a diamond, a triangle or a cross, of one color or colored by a molecule.
  - [ ] **Scene effects** are drawn once per frame: obstacles, layers, graphs. `PlainLinks` is the first: links are a scene effect, and `ScreenScene` gives scene effects the links on screen, worked out only if one draws them.
  - [x] **Effects fixed on screen.** Scene effects already draw over the whole viewport in screen pixels, but `ScreenScene` gives them only the links and the zoom. Give it the distance in the world between two points on screen (through the projection, so it holds on maps too), and a `TextMeasurer` created once by the viewport, since `draw` is not composable.
  - [x] **Scale bar as an effect.** `ScaleBar` replaces the `ViewportGridLegend` panel: a bar with its world length, in a corner of the canvas, with configurable color, corner and size. Drawn on the canvas, it follows its colors and shows in screenshots and image sequences.
  - [x] **Grid as an effect.** The background grid (`drawGrid`) becomes a `Grid` effect, with lines one world unit apart by default, or at round world coordinates at least some dp apart, and the axes through the world origin. It has a group of its own, drawn first, under the nodes, while the scale bar has its own group, drawn last, over them.
- [x] `EffectGroup`: `name`, `enabled`, `opacity`, and an ordered list of effects. The UI shows an ordered list of groups. Toggling a group shows or hides a whole visualisation in one click; toggling an effect within a group fine-tunes it.
- [ ] **Data requirements.** So far, each effect declares what each node drawn carries (`Effect.nodeRequest`), and the UI asks the region drawn for the sum of those of the effects shown. Each effect declares what it needs, for example "concentration of molecule `x`", "property `p` of molecule `x`" (DrawShape semantics through `Incarnation.getProperty`), "obstacles", "layer `L` sampled at N×N", "navigation graph". The requirements are part of the snapshot request (layer 2): the builder collects only the union of those of enabled effects. Disabled groups cost nothing.
- [x] **Rendering.** A common renderer draws effects through `DrawScope`, in group order and effect order within a group, applying group opacity. The UI state holds the configuration, `EffectConfiguration.DEFAULT` until one can be given; the selection halo stays with the viewport, under the effects.
- [ ] **Parameter descriptors.** Each effect type exposes typed parameter descriptors: number with range, colour, enum, molecule name, boolean. The editor UI is generated from these, with no reflection.
  - [x] `EffectParameter`: numbers with a range, colors and choices, each with the effect changed; the effects bar tunes every group (shown, opacity) and effect (shown, parameters), applied as they change.
  - [x] Booleans: `Toggle`, first used by the grid, whose spacing and thickness are in world units or in dp.
  - [x] Molecule names and text: `EffectParameter.Molecule`, typed for now, and `EffectParameter.Text`, first used by `Nodes` for the molecule and the property coloring the nodes.
- [x] **Extensibility.** `EffectCatalog` holds the effects that can be added and their polymorphic serializers. On the JVM, `ComposeMonitor` adds to the built-in effects every public, `@Serializable` effect on the classpath that can be made without arguments, so the users of the simulator write effects in their own code, with the public effect API.
- [ ] Browser: a public entry point taking the effects of the user, once the browser UI shows real simulations.

### Configuration

- [x] JSON format (kotlinx.serialization) usable on all targets. `EffectCatalog.read` and `write` turn configurations into text and back, as an `EffectFile`: the `version` of the format and the groups, each effect tagged by its `effectType` (not `type`, which simulation files take for a class to build), colors as `#RRGGBBAA`. Newer versions are refused; older ones will be migrated when there are any.
- [x] `ComposeMonitor` parameter `effects: <path or classpath resource>`, mirroring `SwingGUI`'s `graphics`: a file, if one has that path, or else a classpath resource, read while loading, so a missing or broken one stops the simulation at once.
- [x] Inline definition in the simulation YAML / Kotlin DSL under the monitor's parameters: `effects` also takes the content of a file as maps and lists, or, in Kotlin, `effectGroups { group("Night") { +Backdrop(…); +PlainNodes(…) } }`, with the built-in effects public. Colors are quoted in YAML, where `#` starts a comment.
- [x] Default configuration when none is given: one group, "Nodes", with a plain node effect, plus a "Links" group that is off by default, drawn under the nodes.
- [x] Once links are an effect, remove the ad-hoc link state from the UI model. `AlchemistUiState.showLinks` is gone: the settings show a switch per group, until the effects panel. Links are no longer sampled, so the notice of sampled links is gone.
- [x] Ask only for the region in view (`regionInView`): the view widened by a quarter on each side, rounded outwards to a grid finer than the view, so that small pans and zooms keep the same request. The whole space is asked for until the view is framed. A box bounds only the coordinates that are drawn.
- [ ] A link crossing the region between two nodes outside it is not sent: the margin hides it while panning, but a long link can cross the whole view. The producer would have to test every link against the region.
- [x] Fix the culling of links: a link is drawn if its segment crosses the view, even between two nodes out of it, which get screen positions too.

### UI

- [ ] Effects panel (side drawer; bottom sheet on compact layouts):
  - [x] a drawer at the left edge, as tall as the window like the inspector, opened by a thin bar and closed by another on its left: "Effect groups", the one drawn last on top, each with its switch, and the effects of the group chosen beside them, with its name, typed, and its opacity;
  - [x] groups and effects added on top with +, removed with ×, moved up and down with ▲ and ▼, or dragged by ⠿: a group onto another goes over it, an effect onto a group goes on top of it, onto an effect over it; Ctrl or Alt held copies;
  - [x] one group by default, "Default look": background, grid, links (shown), nodes, scale bar, colored after the panels: the canvas accent and translucent cyan;
  - [ ] bottom sheet on compact layouts.
- [x] Effect editor generated from the parameter descriptors. Edits apply live. Numbers have a slider and a box to type them: a number typed beyond the slider widens it, within the hard limits of the parameter. Colors are chosen in a chooser like KColorChooser: hue and saturation in a field, value and alpha in strips, basic colors, and the code typed.
- [x] Effects of the users offered too (see Extensibility).
- [ ] Molecule pickers populated from molecules observed in the simulation.
- [ ] Save/load the configuration, at the bottom of the list of the groups: the path of the file, typed or chosen in a dialog, and **Load** and **Save**; errors in a dialog. `EffectFiles` names files by path:
  - [x] desktop: the file dialog of the system (`DialogEffectFiles`), shown off the UI thread, from anywhere to anywhere. The path starts as the file given to `ComposeMonitor`, if any; otherwise as a new file in `~/.alchemist`, named after the scenario, or `alchemist-effects-<date>` without one, with `-1`, `-2`, … if the name is taken. Saving makes the folders missing;
  - [ ] browser: download/upload, once the browser UI shows real simulations.
- [x] Keyboard toggles for the first 9 groups (`1`–`9`, also on the keypad), listed in the shortcuts.
- [ ] Legend: per group, a colour summary of each effect (Swing's colour chips, but readable). `Nodes` and `Trajectories` already draw their own keys on the canvas.

### Tools

- [ ] **Measure distance**, as in Google Maps: click points on the viewport to draw a path, and see the length of each segment and the total, in simulator units (metres on maps). Points can be dragged or removed; Esc or the tool button clears the path.

---

## Phase 4: Stand-alone and browser

- [ ] **GraphQL service on layer 2** (layer 3): `alchemist-graphql` serves snapshots instead of the live surrogates, resolving every query against a snapshot built on the simulation thread.
  - The selection set of a query becomes the snapshot request; effect requirements travel as field arguments.
  - Adds what the surrogates lack: reactions as text, link sampling, node details, a snapshot subscription, and the commands of the session.
  - `alchemist-graphql-surrogates` is published: replacing it is a breaking change. Check its users, such as `alchemist-web-renderer`.
- [ ] **Server** (JVM, Ktor): `ComposeMonitor` gains a mode parameter: `desktop` (default), `browser`, or `both`.
  - In browser mode it serves the wasm bundle and the GraphQL endpoint.
  - It works on headless machines; print the URL at startup.
- [ ] **Bundle packaging.** Copy the `wasmJsBrowserDistribution` output into the JVM jar's resources at build time, so `alchemist run sim.yml` with `mode: browser` needs nothing else.
- [ ] **`RemoteSession`** (common, Apollo client): snapshots through the subscription, commands through mutations.
- [ ] **Remove the demo** once `RemoteSession` works: drop `DemoSession` and the rest of `demo/` from `commonMain`, so the browser connects to a simulation or says that none is attached, and move a small fake session into `commonTest` for the tests that drive the UI loop without an engine.
  - reconnect handling;
  - snapshots throttled to the FPS the client asks for;
  - effect configuration changes sent to the server, so it extracts the right data.
  - On the JVM too, to test the remote path from the desktop UI.
- [ ] **Render modes**, switchable in real time from the UI:
  - **in memory**: the UI runs in the JVM of the simulation and reads snapshots as objects (JVM only, for now);
  - **client**: the UI runs in the browser (wasm) or in another JVM, and draws the snapshots it receives;
  - **server**: the UI runs offscreen on the server (`ImageComposeScene`, as the snapshot renderer does), streams its frames (WebP or JPEG while moving, PNG when still), and receives pointer and key events. The browser only needs a thin client, a canvas plus input capture, without wasm, so weak devices can follow heavy simulations;
  - **auto**: picks client or server from the device (cores, as `alchemist-web-renderer` did), the bandwidth, and the frame rate achieved.

  Switching hands over the UI state (selection, camera, panels, open editor), so `AlchemistUiState` without the scene must be serializable too.
  Later, server mode may stream only the canvas, rendered with the effects on the JVM as image-sequence export does, with the panels drawn by the client; and video encoding (H.264 over WebRTC) for smooth frame rates.
- [ ] **Multiple clients.** Several browsers can watch the same simulation. Control commands are shared; effect configuration is per client.
- [ ] **Benchmark** on the dense scenario, in the browser: snapshots per second and bytes per snapshot through GraphQL.
- [ ] **WebSocket service on layer 2** (layer 4), only if the benchmark shows GraphQL clearly slower: GraphQL subscriptions already travel on WebSockets, so the gain could only come from a compact encoding (`SnapshotFormats.protoBuf`) and from sending changes only.
- [ ] Tests: snapshot round-trips (JSON, and the compact encoding if adopted) in `commonTest`; queries, subscriptions and commands against a running simulation in `jvmTest`.

---

## Phase 5: Maps

- [ ] **Coordinate system.** Detect `GeoPosition` environments (`MapEnvironment`). Frames carry lat/lon, and the viewport uses Web Mercator through `WorldProjection`.
- [ ] **Tile layer** (common, so it works on desktop and in the browser):
  - slippy-map tiles fetched with the Ktor client;
  - decoded to `ImageBitmap`;
  - in-memory LRU cache on all targets, plus a disk cache on the JVM, matching Swing's 256/2048 split;
  - integer zoom levels with scaled tiles in between for smooth zoom;
  - parent-tile fallback while tiles load.
- [ ] **Tile source configuration:** URL template and attribution, OSM by default. Follow the OSM tile usage policy: a meaningful User-Agent, as in `InitMapsForge.kt`, and a visible "© OpenStreetMap contributors" attribution.
- [x] **Scale bar.** The `ScaleBar` effect (Phase 3) measures at its own place on screen, since on maps the scale changes from place to place.
- [ ] **Browser:** tiles are fetched by the client directly, or proxied by the server when CORS or offline use requires it.
- [ ] **Map as an effect group.** The base map is the bottom group, "Map", toggleable like any other.
- [ ] **Snapshot scenario** with a small map environment from `alchemist-maps` test resources. Snapshots use a local tile fixture to avoid network access.

---

## Phase 6: Domain effects (Swing parity)

One step per effect: extractor (JVM), renderer (common), descriptor, snapshot scenario.

- [ ] **Node shape** (`DrawShape` parity), in `Nodes`:
  - [x] filled or outlined shapes: disc, ring, square, diamond, triangle, cross; RGBA and size;
  - [ ] aspect ratio, for ellipses and rectangles;
  - [x] "only nodes containing molecule": once anything follows the value, the nodes without one are not drawn;
  - [x] colour, size and rotation, each fixed or following a value of its own read from the nodes, with a key of its own (`ValueSource` inside `ColorByValue` and `NumberByValue`, through `FollowsValue`, shared with `Trajectories`), each reversible; the nodes without a value are not drawn;
  - [x] the value: a molecule, or a property the incarnation reads from it; linear, logarithmic, square-root or square scale; range set by hand or following the finite values shown; colours from a start to an end colour (blended, around the hue wheel, or by brightness) or along the matplotlib maps viridis, plasma, inferno, magma, cividis, turbo, rainbow and coolwarm, listed in `composeResources/files/color-maps.json` (`ColorMaps`, loaded at startup), where a new map needs no code;
  - [x] key (`ValueKey`): the colours, sizes and values, in a corner of the canvas (bottom right by default), with a shift; what effects draw in a corner (`CornerDrawing`) is stacked there, below the controls in the top corners;
  - [ ] "write the value": its own effect, see **Node values** in the next steps.
- [x] **Links:** colour and width (`PlainLinks`); drawn whole, the region bounding their number.
- [ ] **Animated links:** bidirectional arrows moving along each link. `ScreenScene` needs the frame time, and the viewport must keep redrawing while an animated effect is shown, even when paused.
- [ ] **Obstacles** (`Environment2DWithObstacles`): actual shapes rather than Swing's bounding boxes; refreshed only when obstacles move.
- [ ] **Navigation graph** (`ImageEnvironmentWithGraph`): rooms, passages, centroid links.
- [ ] **Cognitive map** of the selected node (`OrientingCapability`).
- [x] **Trails** (`DrawPedestrianPath` / trajectory part of `DrawDirectedNode`): `Trajectories` draws where each node shown has been, in the last stretch of simulation time, through the moments the UI saw (`TrailRecorder`, at most 1000 a node, kept as far back as the effects shown look); duration and width fixed or by value; colour fixed or a range (start/end or a colour map) along the age of each stretch (default) or the value; fading; 1000 time units back by default, through at most `samples` moments a node (100 by default), spread evenly over the duration.
- [ ] **Directed node:** heading from a molecule or from physics, hue from a molecule.
- [ ] **Smartcam:** physical shape with heading, and camera field-of-view arc.
- [ ] **Layers:** gradient (sampled N×N) and isolines (move the CONREC finder into a shared module or port it), with linear/log distribution and value labels. Generalise beyond `BidimensionalGaussianLayer` where layers expose sampling.
- [ ] **Image background** for `ImageEnvironment`, if used by scenarios.
- [ ] **Recent changes** ([#19](https://github.com/AlchemistSimulator/Alchemist/issues/19)): highlight the nodes whose value of a molecule (by default, the output of their program) changed in the last N rounds, and leave stable ones as they are. Each node needs the history of that value, kept by the UI across snapshots or sent with them. Close #19 when it ships.

---

## Phase 7: Documentation and transition

- [ ] Reference page for the Compose UI, alongside `site/content/reference/swing/`: launch options, modes, shortcuts, effects and groups, maps.
- [ ] Write the "swing-effects" how-to that is currently a stub, as a Compose effects how-to, including conversion of legacy effect files.
- [ ] Switch site examples and `src/test/resources/*.alchemist.kts` samples to `ComposeMonitor` where appropriate.
- [ ] Decide when `SwingGUI` is removed. It is already `@Deprecated`.
- [ ] Retire `alchemist-web-renderer`: the browser and server render modes replace it, and its surrogates duplicate `alchemist-immutable-model-view`.

---

## Phase 8: Multiplatform simulation core

Use the simulation primitives directly in the UI instead of mirroring them: `SimulationState` instead of `SimulationStatus`, and then `Time`, positions, and the other types that the snapshots of `alchemist-immutable-model-view` copy.
This requires `alchemist-api` and `alchemist-engine` to be Kotlin Multiplatform (pure Kotlin, no JVM-only API in `commonMain`).
It is a change to the core of the simulator, independent of the Compose work, and can be developed in parallel.

- [ ] Convert `alchemist-api` to Kotlin Multiplatform. Today it has no Java sources, but it uses JVM-only API:
  - `java.util` and `java.util.concurrent` (`CompletableFuture` in `Simulation`), to be replaced with common types (e.g. coroutines `Deferred`, or a minimal common future);
  - `apache-commons-math3` and `jool` as `api` dependencies, to be moved out of the public API or replaced;
  - `kotlin-reflect` and `kotlinx-collections-immutable-jvm` (switch to the multiplatform artifact).
- [ ] Convert `alchemist-engine` to Kotlin Multiplatform. Its JVM-only parts are the threading model in `AbstractEngine` (locks, `BlockingQueue`, `Thread`, `@Synchronized`), `slf4j`, `guava`, `trove4j`, and `jgrapht`. The thread-based runner can stay in `jvmMain`, behind a common engine core.
- [ ] Make `alchemist-observables` multiplatform (it is JVM-only today). `alchemist-maintenance-tooling` and `arrow-core` already are.
- [ ] Depend on `alchemist-api` from `alchemist-immutable-model-view` `commonMain`, then remove `SimulationStatus` and the other mirrored types, using the core types directly in snapshots where they are serializable.

---

## Open decisions

- Transport for browser mode: GraphQL, with a dedicated WebSocket service only if the Phase 4 benchmark asks for it.
- Keep both `js` and `wasmJs` targets, or wasm only.
- Effect configuration: JSON only, or also YAML on the JVM.
- Where domain-effect extractors live: in `alchemist-composeui` `jvmMain` (simplest, as Swing does) or contributed through `ServiceLoader` by domain modules (cleaner dependencies).

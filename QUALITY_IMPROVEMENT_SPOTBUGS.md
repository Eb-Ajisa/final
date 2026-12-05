# Task 5: SpotBugs Warning Review (Issue #3)

The initial SpotBugs scan reported **47 medium-priority warnings**. I reviewed the reported locations and addressed four warnings with changes that preserve normal gameplay. The same `spotbugs:check` command now reports **43 warnings** and succeeds.

| Warning | What I found | Change |
|---|---|---|
| `DCN_NULLPOINTER_EXCEPTION` in `CommandCodec` | The saved-action decoder caught `NullPointerException` to handle missing arguments. This could also hide an unrelated programming error. | Check for a null token or missing argument directly, then catch only `IllegalArgumentException`. |
| Three `MS_PKGPROTECT` warnings in `FixedLayouts` | Floor layouts were public arrays, so code outside the generation package could change their contents. Their callers are all in the generation package. | Make the arrays package-private. |

I added JUnit tests for valid saved-action tokens, missing arguments, and a null token. The full suite passed with **23 tests**. The existing replay test also passed, showing that recorded actions still decode during normal replay.

## Assessment of the remaining 43 warnings

| Warning group | Count | Assessment and priority |
|---|---:|---|
| Constructors that can throw (`CT_CONSTRUCTOR_THROW`) | 23 | Some constructors reject invalid arguments, such as a room with zero width or an inventory with an invalid capacity; others call code that can throw. The warning describes a possible subclass/finalizer attack because the classes are not final. No such attack or gameplay failure was found in this review. **Low practical priority for this local game**; do not remove useful input checks just to silence the warning. Base classes such as `Creature` and `Item` must remain extensible. |
| Exposed mutable references (`EI_EXPOSE_REP` and `EI_EXPOSE_REP2`) | 18 | SpotBugs correctly notes that callers can hold or change live objects. Many are deliberate game APIs: commands need the live player, floor, inventory, effects, and equipment; JavaFX screens need their live stage, scene graph, or session. Copying these objects without redesigning the API could break gameplay. **Review individual cases before changing them.** |
| Odd-number check (`IM_BAD_CHECK_FOR_ODD`) | 1 | In `RoomDecorator.paintPillars`, `ix` and `iy` are offsets from `Room.interior()` positions and cannot be negative. The reported negative-number problem is not reachable here. **No code change needed.** |
| Integer division before a `double` calculation (`ICAST_IDIV_CAST_TO_DOUBLE`) | 1 | In `SymbolLegend.draw`, `i / perColumn` deliberately selects a whole-number column. Fractional division would put symbols between columns. **No code change needed.** |

### Best follow-up candidates

1. `GameSession.currentFloor()` promises a read-only `FloorView`, but returns the actual mutable `Floor`. A caller could cast it back to `Floor` and change terrain without using game rules. Current callers only read it, so this is a **design risk**, not a reproduced gameplay bug. A true read-only wrapper would be a meaningful improvement, but it needs regression tests for rendering and replay.
2. `TitleScreen` stores the mutable achievements set received from `SaveStore.loadAchievements()`. The title screen only reads the set, so making a defensive copy is likely a small, safe improvement. Its high-score table is also mutable, but it is freshly loaded for that screen and only read there; its immediate risk is lower.

The other exposed references mostly support deliberate live-state updates and should be changed only with a larger API plan. The constructor warnings deserve a separate review if the project later accepts untrusted subclasses or plugins. The scan found **potential risks**, not 43 confirmed bugs. Issue #3 should stay open while the follow-up candidates are considered and verified.

Warning definitions: [SpotBugs bug descriptions](https://spotbugs.readthedocs.io/en/stable/bugDescriptions.html).

# Task 4: Duplicate-Code Analysis with PMD CPD

## Why I selected it

The initial baseline measured tests, coverage, mutation results, and SpotBugs warnings, but did not examine repeated source code. Repeated logic can make a later change inconsistent across similar paths. PMD's Copy/Paste Detector (CPD) adds that perspective by finding matching token sequences in Java source files. It was not required in earlier course work and complements the existing checks. It is especially relevant before adding Throwable Potions, which must extend the existing Throw command without changing darts or wands.

## How I used it

I first ran CPD on the inherited production Java source with its default 100-token minimum. It found no matches at that threshold. I then tried 50 tokens to reveal smaller repeated methods and checked the reported code fragments against the source. I pinned the Maven PMD Plugin to version 3.28.0 and configured the 50-token threshold so the result is reproducible. Run `./mvnw pmd:cpd` (or `.\mvnw.cmd pmd:cpd` in Windows PowerShell); it writes `target/cpd.xml` and `target/reports/cpd.html`. The Quality workflow runs the same goal on pushes and pull requests and uploads both reports as the `cpd-report` artifact. CPD is report-only: a match prompts investigation and does not fail the build by itself.

## Initial findings

On the inherited project, CPD found **7 matching groups** at the 50-token threshold. The sum of the group lengths was 80 lines; overlapping matches mean this is not a count of unique duplicated lines. At the plugin's default 100-token threshold, it found no groups.

| Candidate match | Group length | Initial assessment |
|---|---:|---|
| `Food.java` and `ThrownWeapon.java` | 25 lines, 68 tokens | Mostly similar item naming and stacking methods; review before treating this as a design problem. |
| `Armor.java` and `Weapon.java` | 18 lines, 63 tokens | Similar item metadata methods; may be intentional symmetry. |
| `DropCommand.java`, `ThrowCommand.java`, and `UseItemCommand.java` | 11 lines, 51 tokens | Shared inventory lookup and rejection behavior may deserve a common helper if future changes diverge. |
| `ThrowCommand.java` and `WandZapper.java` | Overlapping 9-line and 7-line groups | Both select a visible target using range and line of sight. This is the most relevant match for the selected Throwable Potions feature because its targeting must match thrown darts. |

The remaining matches occur within `TitleScreen.java` and between `GameView.java` and `SymbolLegend.java`.

## Value added to the quality process

The scan identified a specific change-impact risk that the previous metrics did not show: `ThrowCommand` and `WandZapper` both select the nearest visible monster using distance and line of sight, but they intentionally use different ranges. When implementing [Throwable Potions](https://github.com/Eb-Ajisa/final/issues/9), tests should establish that potions follow the existing dart range and targeting rules while wand behavior remains unchanged. The shared inventory lookup in Drop, Throw, and Use Item is another place to watch for inconsistent rejection or stack handling. These findings guide test design and code review; they are not confirmed defects.

The report also supplies a repeatable starting measurement: seven groups at 50 tokens. Re-run CPD after changes and review the affected fragments. A lower group count alone is not proof of improved quality, because some duplication is intentional and moving code can change the count without improving behavior. No refactor is justified solely by a CPD match.

Sources: [Apache Maven PMD Plugin](https://maven.apache.org/plugins/maven-pmd-plugin/) and [CPD goal configuration](https://maven.apache.org/plugins/maven-pmd-plugin/cpd-mojo.html).

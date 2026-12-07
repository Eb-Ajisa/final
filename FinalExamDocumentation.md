# First Looks

At FIRST LOOK THE QUALITY.YML FILE NEEDED FIXING
- Added PIT TEST
- Spot Bugs

It seems like all 14 Basic test given to us pass with no fail but the quality is definately trash. I got that from pulling the jacoco report

![alt text](image.png)

Over 740 methods missed, thats a lot over the span of:

146 Classes, 14 Test, 30% Coverage

[Initial PIT Run failed so running PIT in increments]

# Issues Found - Github Issues explains in more detail

- Improvement on test coverage
- Combat testing is lacking
- 47 Potnetial quality problems found by SPOTBUGS

Count Name                     
----- ----                     
   23 CT_CONSTRUCTOR_THROW     
   12 EI_EXPOSE_REP            
    6 EI_EXPOSE_REP2           
    3 MS_PKGPROTECT            
    1 ICAST_IDIV_CAST_TO_DOUBLE
    1 IM_BAD_CHECK_FOR_ODD     
    1 DCN_NULLPOINTER_EXCEPTION

# Inital Baseline and Risk Assesment Full v.

The initial assessment of *The Halls of 7800* revealed significant weaknesses in automated testing and potential software reliability risks.

Although all 14 existing JUnit tests passed, JaCoCo reported only **30% instruction coverage** and **20% branch coverage**. Much of the application's behavior therefore remains untested by the current suite.

PIT mutation testing of the combat package reported **20% mutation coverage** and **52% test strength**, suggesting limited test effectiveness. SpotBugs also identified **47 medium-priority warnings** requiring investigation.

### Risk Prioritization

| Risk | Supporting Evidence | Priority |
|---|---|---|
| Potential code-quality problems | 47 SpotBugs warnings | Medium |
| Untested UI and audio behavior | 0% automated instruction coverage in both packages | Medium |

These are preliminary risk ratings. Reported defects have not all been independently reproduced, and priorities may change after investigation.

### Beta-Reported Bugs

The five beta-reported bugs behind the initial quality assessment are listed in [BUGS.md](https://github.com/Eb-Ajisa/final/blob/main/BUGS.md):

| Reported bug | What the player reported |
|---|---|
| **Shield doesn't stop poison** | A poison bite applied poison even though shielding absorbed the entire hit. |
| **Lost my gold buying from Conover** | Buying armor with a full pack deducted gold and removed the armor from the shop, but did not give the player the item. |
| **Archivist only counts one requirements page** | Three torn requirements pages appeared as a stack, but the Archivist and quest log counted only one. |
| **"Continue" puts me somewhere else** | After saving, the player resumed in a different position with different health and a previously killed monster alive. The player mentioned an earlier snare, but its connection to the problem is unknown. |
| **Fell past a guardian** | A hidden trapdoor let the player descend from a guardian floor without defeating the guardian. |

These reports have not yet been confirmed or investigated. Individual GitHub Issues will be created during **Task 3**.

### Planned Quality Improvements

- [ ] Add targeted JUnit 5 tests for high-risk gameplay systems.
- [ ] Investigate and fix selected beta-reported defects.
- [ ] Improve instruction, branch, and mutation coverage.
- [ ] Investigate and resolve significant SpotBugs findings.
- [ ] Improve GitHub Actions continuous integration checks.
- [ ] Introduce at least one additional SQA tool or technique not previously required in the course.
- [ ] Verify improvements and compare final metrics against the initial baseline.

### Assessment Limitations

Passing tests do not guarantee that the game is defect-free. Likewise, SpotBugs warnings are potential problems rather than confirmed bugs.

The initial full-project PIT run encountered repeated worker timeouts. The recorded **20% mutation coverage applies only to the combat package** and must not be presented as the project's overall mutation score.

### Initial Conclusion

The Halls of 7800 successfully compiles and passes its existing automated tests, but the available testing evidence is insufficient to establish strong reliability. Improvements should prioritize core gameplay correctness, regression protection, test effectiveness, and maintainability.

Final measurements will be compared with this baseline to evaluate the impact of the changes.

# Task 4 Documentation

I decided to go with PMD CPD (Duplicate Code Detection and code analysis)

This tool finds repeated code among the entire project that are not generally checked. The way its being used is that its being added to Maven and is also connected to Quality_tool_cpd.md to continually inspect duplicated groups. 

The value being added is that it saw similar targetting logic in our throwing and wand code. However they do have seperate ranges but for the most part it allows for me to understand what isnt needed or what could i use from other places in the code to make adding stuff easier. I am new to this tool so not sure how well I can integrate it it should get better use as more test and things are added or removed.
  


# Fixes

- Starting with Issue #2 lets go ahead and add test for missed attacks, hit chances, critical hits, armor and immunity, which will expand the text coverage for something major. By adding 6 test in this spot we get more coverage!

- Issue #3 now im going to send the AI to analyze those spotbugs findings. it pointed out the CommandCodec, NullPointer and Fixed layouts so its going to try and fix that. The worst one is the NullPointer since it can break everything. After fixing the AI saw we still had 43 more warnings so we are going to pinpoint that 

- Issue #8 After review CombatResolver. In this code we see that poison gets applied on the original hit even if the shield absorbs the damage. In order to test this, new test were added to understand how the sield is suppose to react after poison, and the gameplay code was changed to work. the code change to CombatResolver wasn't much just a small change that would allow tis logic to work

- Issue #5 the shop takes gold and removes the item before checking if it is acceptable, so to avoid this i will do the check first before any transfer occurs. Therefore i fixed that specific bug by simply putting the check before and then added test concerning it

- issue #6 the cause is the stairs check blocks descent while a guardian lives however a trapdoor can still send players down which is not correct use case. To fix this we will not alow trap door descent while guardian lives and adding the necessary test to cover this

- Issue #7 Questlog has the issue here, it counts the inventory stacks however 3 pages merge into one stack resulting in one qeust page. The change is simple and its that I change the count to add the quantity in the stack. 

- Issue #4 apparently a snare stuns players it does indeed use the turn but the Gamesession doesnt recognize it, so i am going to fix that part of the code and add test.

- Issue #1 was mainly about coverage requirement but throughout all these issues it ahs been gradually getting better So I will close that

- Issue #9 Throwing potions need some backtesting and some enchancing, to do so ill add some test so that after the potion shatters, I should be able to see the status effect take place. It will be a decent amount of Code to add.


# Second Review

- My AI searched throughout the code and found some issues labeled in git issues #11-13, ill review and confirm if it should be fixed

- The main focal point of this section will be to add test where deemed recommended, which also fufills #issue 1

- I am now running a FINAL full code review

- AI found a butlload of issues, will analyze them

- issue 16 and 15 will be dealt with together, they deal with the flooring and victory scoring. Will add test to check these bugs after the refactoring of the code. these two issues mainly dealt with adding test but issue 15 I added the speed points before applying the multiplyer

- Issue #17 ill skip over this because i dont see a problem with a player being able to move while reading

- Issue 14 seems like a fair quality of life update but for now doesnt seem necessary will skip

- Issue 18 is major, apparently if saving fails when returning to home page the progress is lost forever, Ill add something to prevent that

- Issue #19 is simple, just shows a ? when having a stack so its a quality of life issue

# Easter Egg

- the easter egg added is that if anyone types the name Josh, Tiger, Software or quality you permantly lose 50% of your hp for the run and a message appears called "Suffering Mode activate." I added this to mimic the suffering from the entire semester!. I will add this through a new issue, issue #20

# One last overview

- the goal isnt to add test just because coverage is low but only when its meaningfull so I am doing a full review to find where test would be reasonable. 

- I forgot to solve the CPD findings which are the 7 duplicate code groups, apparently only one loks good to refactor which is ThrowCommand and WandZappers logic while everything else is small adds so I am going to combine the logic and add test 

# After all the review here is the final coverage

- I now have

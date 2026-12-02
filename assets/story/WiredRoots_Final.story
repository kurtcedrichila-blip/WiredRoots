# WIRED ROOTS — FINAL STORY
# Format: one speaker per scene; choices use [CHOICE] blocks with a separate protagonist response.
# Each NODE contains one speaker's dialogue. A choice has a short label and a separate spoken response.
# Presentation metadata (optional): expression=neutral|happy|sad|angry|surprised|thinking.
# onstage=Character A|Character B lists visible sprites from left to right; Protagonist is the selected player sprite.
# Narrator scenes omit presentation metadata because the narrator is not shown as a character sprite.
# Dialogue animation may temporarily use a talking sprite; talking is a runtime state, not a base expression.
# Four chapters | Short visual novel | Three endings
# Main route: S01 -> S02 -> ... -> S20 -> one ending
# Trap routes: S13 -> S_TRAP_OFFICE -> S_TRAP_02 -> E03; S20 -> S_TRAP_HEARING -> S_TRAP_02 -> E03
#
# Choices mostly converge. Important choices test judgment, evidence handling,
# environmental literacy, and respect for proper process.

# ============================================================
# CHAPTER 1 — RETURNING HOME
# ============================================================

[NODE]
id=S01
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
A new story begins.
>>DIALOGUE
next=S01_LINE2
[/NODE]

[NODE]
id=S01_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
After a semester away, you return to San Isidro, a small town surrounded by forests, farms, and familiar faces.
>>DIALOGUE
next=S01_LINE3
[/NODE]

[NODE]
id=S01_LINE3
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The town has changed less than expected. But a proposal on the outskirts may change its future.
>>DIALOGUE
next=S01_SELECT
[/NODE]

[NODE]
id=S01_SELECT
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Before the journey begins, decide how I will be presented.
>>DIALOGUE

[CHOICE]
label=Male protagonist
destination=S01_MALE
dialogue<<
I would like to play as the male protagonist.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Female protagonist
destination=S01_FEMALE
dialogue<<
I would like to play as the female protagonist.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S01_MALE
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=happy
onstage=Protagonist
dialogue<<
I step off the bus, adjust my backpack, and look towards the familiar road leading into town.
>>DIALOGUE
next=S01_MALE_LINE2
[/NODE]

[NODE]
id=S01_MALE_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=happy
onstage=Protagonist
dialogue<<
San Isidro. Home, at last.
>>DIALOGUE
next=S02
[/NODE]

[NODE]
id=S01_FEMALE
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=happy
onstage=Protagonist
dialogue<<
I step off the bus, adjust my backpack, and look towards the familiar road leading into town.
>>DIALOGUE
next=S01_FEMALE_LINE2
[/NODE]

[NODE]
id=S01_FEMALE_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=happy
onstage=Protagonist
dialogue<<
San Isidro. Home, at last.
>>DIALOGUE
next=S02
[/NODE]

[NODE]
id=S02
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The afternoon is warm. Small stores line the road, motorcycles pass by, and residents continue their routines.
>>DIALOGUE
next=S02_LINE2
[/NODE]

[NODE]
id=S02_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
A familiar voice calls from across the street.
>>DIALOGUE

[CHOICE]
label=Comment on the town
destination=S02_P2
dialogue<<
Everything looks almost the same.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S02_P2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=happy
onstage=Protagonist|Mika Reyes
dialogue<<
Wait... Is that you? You're finally back!
>>DIALOGUE

[CHOICE]
label=Greet Mika
destination=S02_P4
dialogue<<
Mika! It's been a while.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S02_P4
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=happy
onstage=Protagonist|Mika Reyes
dialogue<<
An entire semester away. I was beginning to think you had forgotten San Isidro.
>>DIALOGUE

[CHOICE]
label=Ask about the town
destination=S02_P6
dialogue<<
College has been keeping me busy. What's been happening here?
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S02_P6
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Quite a lot, actually. A company wants to build a data center near the forest.
>>DIALOGUE

[CHOICE]
label=React to the proposal
destination=S03
dialogue<<
A data center? Here?
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S03
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Some people see jobs and better infrastructure. Others worry about water, electricity, and the land around it.
>>DIALOGUE

[CHOICE]
label=Ask about residents' concerns
destination=S04
dialogue<<
What's worrying the residents most?
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Ask about promised benefits
destination=S04
dialogue<<
What does the company promise to bring to town?
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Ask about approval status
destination=S04
dialogue<<
Has the project already been approved?
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S04
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
The town is holding a public meeting tomorrow. The company will explain its proposal, and residents can ask questions.
>>DIALOGUE
next=S04_LINE2
[/NODE]

[NODE]
id=S04_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
That's what the mayor promised. Whether the answers will satisfy everyone is another matter.
>>DIALOGUE

[CHOICE]
label=Hear the discussion first
destination=S04_M2
dialogue<<
I should hear the discussion before forming an opinion.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S04_M2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Good. Come with me. You can decide what you think after listening to both sides.
>>DIALOGUE
next=S05
[/NODE]

[NODE]
id=S05
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
The following afternoon, residents gather inside the San Isidro Community Hall.
>>DIALOGUE
next=S05_LINE2
[/NODE]

[NODE]
id=S05_LINE2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
At the front stands Adrian Cruz, the company's representative.
>>DIALOGUE
next=S05_LINE3
[/NODE]

[NODE]
id=S05_LINE3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
Beside the officials is Mayor Roberto Salcedo.
>>DIALOGUE
next=S05_LINE4
[/NODE]

[NODE]
id=S05_LINE4
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
Elias Navarro, a local environmental advocate, sits among the residents.
>>DIALOGUE
next=S05_LINE5
[/NODE]

[NODE]
id=S05_LINE5
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
Mika finds two empty seats near the aisle.
>>DIALOGUE
next=S06
[/NODE]

[NODE]
id=S06
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
Thank you for giving us the opportunity to present our proposal.
>>DIALOGUE
next=S06_LINE2
[/NODE]

[NODE]
id=S06_LINE2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
Our data center would store and process digital information used by online services, businesses, and institutions.
>>DIALOGUE
next=S06_LINE3
[/NODE]

[NODE]
id=S06_LINE3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
The project could create construction and technical jobs, increase local investment, and improve supporting infrastructure.
>>DIALOGUE
next=S06_LINE4
[/NODE]

[NODE]
id=S06_LINE4
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
We also recognize that a facility like this requires substantial resources.
>>DIALOGUE
next=S06_LINE5
[/NODE]

[NODE]
id=S06_LINE5
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
Our proposal includes cooling systems, a reliable electricity supply, and environmental management measures.
>>DIALOGUE
next=S06_D2
[/NODE]

[NODE]
id=S06_D2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Protagonist (Thought)
expression=thinking
onstage=Protagonist|Adrian Cruz
dialogue<<
The benefits sound significant. But the resource requirements could be significant too.
>>DIALOGUE
next=S07
[/NODE]

[NODE]
id=S07
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Nobody here is saying that technology has no value. We use it every day.
>>DIALOGUE
next=S07_LINE2
[/NODE]

[NODE]
id=S07_LINE2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
But a data center does not exist in the cloud. It occupies land, consumes electricity, produces heat, and may require water for cooling.
>>DIALOGUE
next=S07_LINE3
[/NODE]

[NODE]
id=S07_LINE3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Our town already experiences dry periods. Before we welcome a project of this scale, we need to know what it will demand from the resources we share.
>>DIALOGUE
next=S07_D2
[/NODE]

[NODE]
id=S07_D2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
Those are reasonable questions. The company is prepared to discuss its plans.
>>DIALOGUE
next=S07_D3
[/NODE]

[NODE]
id=S07_D3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Then let's discuss actual figures and enforceable safeguards, not promises alone.
>>DIALOGUE
next=S08
[/NODE]

[NODE]
id=S08
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
Both the potential benefits and the concerns deserve serious consideration.
>>DIALOGUE
next=S08_LINE2
[/NODE]

[NODE]
id=S08_LINE2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
The proposal has not received final approval. The local government must evaluate the available documents and hear from the community.
>>DIALOGUE
next=S08_D2
[/NODE]

[NODE]
id=S08_D2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
What information should we ask for first?
>>DIALOGUE
next=S08_D3
[/NODE]

[NODE]
id=S08_D3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
That depends on what matters most to you. But don't settle for a confident presentation. Ask how the claims can be checked.
>>DIALOGUE

[CHOICE]
label=Ask about water demand
destination=S09
dialogue<<
I'd like to know how much water the facility is expected to use and where that water will come from.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Ask about electricity demand
destination=S09
dialogue<<
I'd like to understand how much electricity the facility will need and how that demand could affect the local power grid.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Ask about environmental safeguards
destination=S09
dialogue<<
I'd like to know how the company plans to protect the forest, nearby habitats, and the people living around the proposed site.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S09
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Narrator
dialogue<<
The meeting ends with more questions than answers.
>>DIALOGUE
next=S09_D2
[/NODE]

[NODE]
id=S09_D2
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
I noticed something in the project summary. It refers to a supplementary technical report, but I didn't see it in the documents handed out.
>>DIALOGUE
next=S09_D3
[/NODE]

[NODE]
id=S09_D3
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Protagonist
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Could it have been a separate attachment?
>>DIALOGUE
next=S09_D4
[/NODE]

[NODE]
id=S09_D4
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Possibly. Or perhaps it hasn't been released with the public summary.
>>DIALOGUE
next=S09_D5
[/NODE]

[NODE]
id=S09_D5
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mika Reyes
dialogue<<
Then we shouldn't assume it was deliberately hidden. But we should find out whether it exists and what it says.
>>DIALOGUE
next=S09_D6
[/NODE]

[NODE]
id=S09_D6
background=assets/backgrounds/Sunlit Community Hall Assembly Room.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
There's a public records desk at the municipal office. We can start there tomorrow.
>>DIALOGUE
next=S10
[/NODE]

[NODE]
id=S10
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
That evening, you review the public project summary.
>>DIALOGUE
next=S10_LINE2
[/NODE]

[NODE]
id=S10_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
The document describes the facility and its expected benefits. It also refers to technical appendices that are not attached.
>>DIALOGUE
next=S10_D2
[/NODE]

[NODE]
id=S10_D2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
I have a summary, but not enough detail to evaluate the claims.
>>DIALOGUE
next=S10_D2_LINE2
[/NODE]

[NODE]
id=S10_D2_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Before I decide whether this project is good or bad, I need to understand what the numbers actually mean.
>>DIALOGUE
next=S11
[/NODE]

[NODE]
id=S11
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
A data center houses computer servers that store, process, and transmit information.
>>DIALOGUE
next=S11_LINE2
[/NODE]

[NODE]
id=S11_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
Those servers use electricity and generate heat. Cooling systems help keep equipment within safe operating temperatures.
>>DIALOGUE
next=S11_LINE3
[/NODE]

[NODE]
id=S11_LINE3
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
Different designs have different resource requirements. The impact cannot be judged from the words "data center" alone.
>>DIALOGUE

[CHOICE]
label=Investigate water and cooling
destination=S12_WATER
dialogue<<
I want to investigate the facility's cooling design, its expected water consumption, and the source of that water.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Investigate electricity and backup power
destination=S12_POWER
dialogue<<
I want to investigate the facility's electricity demand, its effect on the local grid, and its backup power systems.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Investigate land and ecosystems
destination=S12_ECO
dialogue<<
I want to investigate how the proposed site could affect land, habitats, drainage, and nearby communities.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S12_WATER
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
You read about cooling systems.
>>DIALOGUE
next=S12_WATER_LINE2
[/NODE]

[NODE]
id=S12_WATER_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
Some facilities use air-based cooling. Others use water-based systems, and some use a combination depending on climate and design.
>>DIALOGUE
next=S12_WATER_D2
[/NODE]

[NODE]
id=S12_WATER_D2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Water use isn't just one number. I need to know the cooling design, the source of the water, and how much is consumed rather than returned.
>>DIALOGUE
next=S12_WATER_D2_LINE2
[/NODE]

[NODE]
id=S12_WATER_D2_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
A useful measure is water usage effectiveness, or WUE. It relates water consumption to the facility's IT energy use.
>>DIALOGUE
next=S12_WATER_D2_LINE3
[/NODE]

[NODE]
id=S12_WATER_D2_LINE3
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
A credible assessment should explain its assumptions, expected seasonal demand, and whether the source competes with household or agricultural needs.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S12_POWER
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
You examine the facility's projected electricity demand.
>>DIALOGUE
next=S12_POWER_LINE2
[/NODE]

[NODE]
id=S12_POWER_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
Servers need a continuous power supply. Cooling equipment also uses electricity, and backup generators may operate during outages or testing.
>>DIALOGUE
next=S12_POWER_D2
[/NODE]

[NODE]
id=S12_POWER_D2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
I should ask how much power the facility needs, where that power comes from, and what happens during peak demand.
>>DIALOGUE
next=S12_POWER_D2_LINE2
[/NODE]

[NODE]
id=S12_POWER_D2_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
Power usage effectiveness, or PUE, compares a data center's total energy use with the energy used by its IT equipment.
>>DIALOGUE
next=S12_POWER_D2_LINE3
[/NODE]

[NODE]
id=S12_POWER_D2_LINE3
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
It can help describe efficiency, but it does not by itself reveal the facility's total impact on the local grid.
>>DIALOGUE
next=S12_POWER_D2_LINE4
[/NODE]

[NODE]
id=S12_POWER_D2_LINE4
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
The assessment should also explain backup systems, emissions controls, and expected demand over time.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S12_ECO
background=assets/backgrounds/Sunlit Tropical Forest Clearing.png
character=Narrator
dialogue<<
The proposed site is near a forested area.
>>DIALOGUE
next=S12_ECO_LINE2
[/NODE]

[NODE]
id=S12_ECO_LINE2
background=assets/backgrounds/Sunlit Tropical Forest Clearing.png
character=Narrator
dialogue<<
You read about environmental impact assessments and baseline studies.
>>DIALOGUE
next=S12_ECO_D2
[/NODE]

[NODE]
id=S12_ECO_D2
background=assets/backgrounds/Sunlit Tropical Forest Clearing.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
To measure change, we need to know what the site is like before construction.
>>DIALOGUE
next=S12_ECO_D2_LINE2
[/NODE]

[NODE]
id=S12_ECO_D2_LINE2
background=assets/backgrounds/Sunlit Tropical Forest Clearing.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
A proper review should consider habitats, drainage, noise, construction traffic, vegetation removal, and nearby residents.
>>DIALOGUE
next=S12_ECO_D2_LINE3
[/NODE]

[NODE]
id=S12_ECO_D2_LINE3
background=assets/backgrounds/Sunlit Tropical Forest Clearing.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Mitigation measures matter, but they should be specific and measurable. A promise to "protect nature" is difficult to evaluate without clear standards and monitoring.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S13
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Narrator
dialogue<<
At the municipal office, Mika speaks with a records clerk. The clerk confirms that a supplementary annex exists.
>>DIALOGUE
next=S13_D2
[/NODE]

[NODE]
id=S13_D2
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Records Clerk
expression=neutral
onstage=Protagonist|Records Clerk
dialogue<<
The public version can be requested through the records process. Some internal working materials are restricted because they contain preliminary figures and personal information.
>>DIALOGUE
next=S13_D3
[/NODE]

[NODE]
id=S13_D3
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
So there is more information. We just need to obtain the version we're allowed to review.
>>DIALOGUE
next=S13_D4
[/NODE]

[NODE]
id=S13_D4
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
That may take time. The hearing is approaching.
>>DIALOGUE
next=S13_D5
[/NODE]

[NODE]
id=S13_D5
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
We have to decide how to handle this.
>>DIALOGUE

[CHOICE]
label=Request the public annex
destination=S14
dialogue<<
I think we should submit a formal request for the public, redacted annex and follow the records process.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Use available public documents
destination=S14
dialogue<<
I think we should work with the documents already available and clearly explain which information is still missing.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Copy the restricted annex
destination=S_TRAP_OFFICE
dialogue<<
I will open the restricted working folder and copy the annex before anyone returns, even though I know it has not been cleared for public release.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=S14
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Narrator
dialogue<<
The next day, you meet Adrian outside the community development office.
>>DIALOGUE
next=S14_D2
[/NODE]

[NODE]
id=S14_D2
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Protagonist
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
I found a reference to a supplementary annex. Can the company provide the version intended for public review?
>>DIALOGUE
next=S14_D3
[/NODE]

[NODE]
id=S14_D3
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
I can ask our team to confirm which documents have been cleared for release. Some working drafts contain preliminary estimates that may change.
>>DIALOGUE
next=S14_D4
[/NODE]

[NODE]
id=S14_D4
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Protagonist
expression=thinking
onstage=Protagonist|Adrian Cruz
dialogue<<
Then the public should be able to distinguish preliminary figures from final commitments.
>>DIALOGUE
next=S14_D5
[/NODE]

[NODE]
id=S14_D5
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
That's fair. But please don't treat an unfinished estimate as proof of an actual impact.
>>DIALOGUE
next=S14_D6
[/NODE]

[NODE]
id=S14_D6
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Protagonist
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
I won't. I want to compare what is confirmed, what is projected, and what remains unanswered.
>>DIALOGUE
next=S15
[/NODE]

[NODE]
id=S15
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
I heard you're reviewing the technical side. What have you found?
>>DIALOGUE
next=S15_D2
[/NODE]

[NODE]
id=S15_D2
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Protagonist
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Some important details still need clarification. But I can't honestly say the project will cause a specific amount of damage without reliable figures.
>>DIALOGUE
next=S15_D3
[/NODE]

[NODE]
id=S15_D3
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
I agree that we need evidence. But uncertainty should not automatically count in the company's favor either.
>>DIALOGUE
next=S15_D4
[/NODE]

[NODE]
id=S15_D4
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Protagonist
expression=thinking
onstage=Protagonist|Elias Navarro
dialogue<<
Then we should ask who carries the risk while the information is incomplete.
>>DIALOGUE
next=S15_D5
[/NODE]

[NODE]
id=S15_D5
background=assets/backgrounds/Tropical Municipal Building Entrance.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Exactly. Residents depend on the same water, land, and power infrastructure. The company should explain how it will avoid placing those resources under unreasonable pressure.
>>DIALOGUE
next=S16
[/NODE]

[NODE]
id=S16
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
You organize the findings into three groups.
>>DIALOGUE
next=S16_LINE2
[/NODE]

[NODE]
id=S16_LINE2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
CONFIRMED:
The facility will require land, electricity, cooling, and supporting infrastructure.
>>DIALOGUE
next=S16_LINE3
[/NODE]

[NODE]
id=S16_LINE3
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
PROJECTED:
The company has estimates for resource use and proposed environmental measures.
>>DIALOGUE
next=S16_LINE4
[/NODE]

[NODE]
id=S16_LINE4
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Narrator
dialogue<<
UNRESOLVED:
The public materials do not yet provide enough detail to independently verify every estimate or guarantee that safeguards will be effective.
>>DIALOGUE
next=S16_D2
[/NODE]

[NODE]
id=S16_D2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
I need to present all three categories. If I exaggerate, people may dismiss the real concerns. If I ignore the gaps, the town may make a decision without understanding the risks.
>>DIALOGUE
next=S17
[/NODE]

[NODE]
id=S17
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Are you ready for the hearing?
>>DIALOGUE
next=S17_D2
[/NODE]

[NODE]
id=S17_D2
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mika Reyes
dialogue<<
Almost. I have to decide how to present the findings.
>>DIALOGUE
next=S17_D3
[/NODE]

[NODE]
id=S17_D3
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
People may want a simple answer: build it or don't build it.
>>DIALOGUE
next=S17_D4
[/NODE]

[NODE]
id=S17_D4
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mika Reyes
dialogue<<
But the evidence isn't always simple. We can explain what is known, identify what is missing, and recommend what should happen next.
>>DIALOGUE
next=S17_D5
[/NODE]

[NODE]
id=S17_D5
background=assets/backgrounds/Sunlit Anime Study Bedroom.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Then make sure the residents understand why those missing details matter.
>>DIALOGUE
next=S18
[/NODE]

[NODE]
id=S18
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Narrator
dialogue<<
The community hall is full again.
>>DIALOGUE
next=S18_D2
[/NODE]

[NODE]
id=S18_D2
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
Today's hearing will consider the company's proposal, the residents' concerns, and the information gathered during the review.
>>DIALOGUE
next=S18_D3
[/NODE]

[NODE]
id=S18_D3
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
We believe the project can bring employment and improve digital infrastructure. We are prepared to comply with the applicable environmental requirements.
>>DIALOGUE
next=S18_D4
[/NODE]

[NODE]
id=S18_D4
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Compliance is a starting point, not a substitute for transparency. We need clear limits, independent monitoring, and a way for residents to report problems.
>>DIALOGUE
next=S18_D5
[/NODE]

[NODE]
id=S18_D5
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
We will hear the findings before deciding how to proceed.
>>DIALOGUE
next=S19
[/NODE]

[NODE]
id=S19
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Narrator
dialogue<<
You present the findings.
>>DIALOGUE
next=S19_D2
[/NODE]

[NODE]
id=S19_D2
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
A data center can provide real economic and technological benefits. It can also place demands on water, electricity, land, and local infrastructure.
>>DIALOGUE
next=S19_D2_LINE2
[/NODE]

[NODE]
id=S19_D2_LINE2
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist|Elias Navarro
dialogue<<
The information currently available does not establish that severe environmental damage is inevitable.
>>DIALOGUE
next=S19_D2_LINE3
[/NODE]

[NODE]
id=S19_D2_LINE3
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
But it also does not give the community enough detail to independently verify every important claim.
>>DIALOGUE
next=S19_D2_LINE4
[/NODE]

[NODE]
id=S19_D2_LINE4
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist|Elias Navarro
dialogue<<
We should distinguish an estimate from a measured result, a proposed safeguard from an enforceable requirement, and a company's assurance from independent monitoring.
>>DIALOGUE
next=S19_D3
[/NODE]

[NODE]
id=S19_D3
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
We are willing to answer specific questions and discuss additional conditions.
>>DIALOGUE
next=S19_D4
[/NODE]

[NODE]
id=S19_D4
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
Then those conditions must be decided before construction, not after problems appear.
>>DIALOGUE
next=S19_D5
[/NODE]

[NODE]
id=S19_D5
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
Thank you. We need your final recommendation.
>>DIALOGUE
next=S20
[/NODE]

[NODE]
id=S20
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
The room grows quiet.
>>DIALOGUE
next=S20_LINE2
[/NODE]

[NODE]
id=S20_LINE2
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
I know that each option carries consequences.
>>DIALOGUE
next=S20_LINE3
[/NODE]

[NODE]
id=S20_LINE3
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
Rejecting the proposal may cost the town potential jobs and investment.
>>DIALOGUE
next=S20_LINE4
[/NODE]

[NODE]
id=S20_LINE4
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Allowing construction may expose residents and the environment to risks that have not been fully evaluated.
>>DIALOGUE
next=S20_LINE5
[/NODE]

[NODE]
id=S20_LINE5
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Releasing restricted material could draw attention to unanswered questions, but may also violate the rules that protect confidential records.
>>DIALOGUE
next=S20_LINE6
[/NODE]

[NODE]
id=S20_LINE6
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
What should San Isidro do?
>>DIALOGUE

[CHOICE]
label=Reject the current proposal
destination=E01
dialogue<<
I recommend rejecting the current proposal until the company provides verifiable resource data and a complete environmental review.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Allow construction with safeguards
destination=E02
dialogue<<
I recommend allowing construction to proceed under the company's proposed safeguards, with the results reviewed during operation.
>>DIALOGUE
[/CHOICE]

[CHOICE]
label=Publish the restricted annex
destination=S_TRAP_HEARING
dialogue<<
I will publish the restricted, unredacted working annex immediately to force public attention, even though it has not been cleared for release.
>>DIALOGUE
[/CHOICE]
[/NODE]

[NODE]
id=E03
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=sad
onstage=Protagonist|Mika Reyes
dialogue<<
I know you wanted people to see what was missing.
>>DIALOGUE
next=E03_D2
[/NODE]

[NODE]
id=E03_D2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
I thought exposing everything would force them to answer.
>>DIALOGUE
next=E03_D3
[/NODE]

[NODE]
id=E03_D3
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
But the file contained information that wasn't ours to release. And some of the numbers weren't even final.
>>DIALOGUE
next=E03_D4
[/NODE]

[NODE]
id=E03_D4
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Protagonist
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
I wanted to protect the town. Instead, the discussion became about what I did.
>>DIALOGUE
next=E03_D5
[/NODE]

[NODE]
id=E03_D5
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
The questions still matter. But how we pursue the answers matters too.
>>DIALOGUE
next=E03_D6
[/NODE]

[NODE]
id=E03_D6
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
Your imprisonment becomes a warning: public interest does not make every method responsible.
>>DIALOGUE
next=E03_D6_LINE2
[/NODE]

[NODE]
id=E03_D6_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The town still needs transparency, evidence, and environmental accountability. But the person who tried to demand them can no longer take part in the decision.
>>DIALOGUE
next=E03_D6_LINE3
[/NODE]

[NODE]
id=E03_D6_LINE3
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
ENDING: THE PRICE OF EXPOSURE
TRAP ENDING — IMPRISONMENT
>>DIALOGUE
next=E03_D6_LINE4
[/NODE]

[NODE]
id=E03_D6_LINE4
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
THE END
>>DIALOGUE
[/NODE]

[NODE]
id=E02
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
The local government accepts the company's proposed safeguards and allows construction to proceed.
>>DIALOGUE
next=E02_LINE2
[/NODE]

[NODE]
id=E02_LINE2
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
The company begins clearing the site and building access roads. New jobs become available, and some residents welcome the investment.
>>DIALOGUE
next=E02_LINE3
[/NODE]

[NODE]
id=E02_LINE3
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
But the monitoring conditions are broad, public reporting is limited, and the resource-use figures are not independently reviewed before operations begin.
>>DIALOGUE
next=E02_LINE4
[/NODE]

[NODE]
id=E02_LINE4
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
Months later, during a dry season, nearby residents report pressure on the local water supply.
>>DIALOGUE
next=E02_LINE5
[/NODE]

[NODE]
id=E02_LINE5
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
The company states that its operations remain within its projected limits, but the community has little access to the data needed to verify that claim.
>>DIALOGUE
next=E02_LINE6
[/NODE]

[NODE]
id=E02_LINE6
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
Backup power testing also raises concerns about noise and emissions.
>>DIALOGUE
next=E02_LINE7
[/NODE]

[NODE]
id=E02_LINE7
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
None of these reports alone proves that the data center caused every problem.
>>DIALOGUE
next=E02_LINE8
[/NODE]

[NODE]
id=E02_LINE8
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
Yet the town has no strong monitoring system to determine what is happening or require timely corrective action.
>>DIALOGUE
next=E02_FINAL
[/NODE]

[NODE]
id=E02_FINAL
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
They told us the safeguards would be enough.
>>DIALOGUE
next=E02_FINAL_D2
[/NODE]

[NODE]
id=E02_FINAL_D2
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Protagonist
expression=thinking
onstage=Protagonist|Elias Navarro
dialogue<<
Some of them may be working. But we don't have the information to know where the problems are coming from.
>>DIALOGUE
next=E02_FINAL_D3
[/NODE]

[NODE]
id=E02_FINAL_D3
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
And now that construction is finished, changing the plan will be harder.
>>DIALOGUE
next=E02_FINAL_D4
[/NODE]

[NODE]
id=E02_FINAL_D4
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
The company remains committed to meeting its requirements. We are open to reviewing documented concerns.
>>DIALOGUE
next=E02_FINAL_D5
[/NODE]

[NODE]
id=E02_FINAL_D5
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Protagonist
expression=thinking
onstage=Protagonist|Elias Navarro
dialogue<<
We should have required clearer limits and independent monitoring before the project began.
>>DIALOGUE
next=E02_FINAL_D6
[/NODE]

[NODE]
id=E02_FINAL_D6
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
San Isidro gains investment and employment, but the community struggles to hold the project accountable.
>>DIALOGUE
next=E02_FINAL_D6_LINE2
[/NODE]

[NODE]
id=E02_FINAL_D6_LINE2
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
Development continues. So do the unanswered questions.
>>DIALOGUE
next=E02_FINAL_D6_LINE3
[/NODE]

[NODE]
id=E02_FINAL_D6_LINE3
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
ENDING: THE PROMISE OF PROGRESS
BAD ENDING — UNCHECKED DEVELOPMENT
>>DIALOGUE
next=E02_FINAL_D6_LINE4
[/NODE]

[NODE]
id=E02_FINAL_D6_LINE4
background=assets/backgrounds/Tropical Industrial Construction Site.png
character=Narrator
dialogue<<
THE END
>>DIALOGUE
[/NODE]

[NODE]
id=E01
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
After reviewing the presentation and the public comments, the council has decided not to approve the current proposal.
>>DIALOGUE
next=E01_LINE2
[/NODE]

[NODE]
id=E01_LINE2
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
The company may submit a new proposal in the future, but it must first provide complete and independently verifiable information about water demand, electricity requirements, site impacts, and enforceable environmental safeguards.
>>DIALOGUE
next=E01_D2
[/NODE]

[NODE]
id=E01_D2
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
We are disappointed, but we understand that the current submission has not answered every concern. We will review the council's requirements.
>>DIALOGUE
next=E01_D3
[/NODE]

[NODE]
id=E01_D3
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
This does not mean every data center is harmful. It means this proposal has not yet demonstrated that it can operate responsibly in this location.
>>DIALOGUE
next=E01_D4
[/NODE]

[NODE]
id=E01_D4
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Mayor Roberto Salcedo
expression=neutral
onstage=Protagonist|Mayor Roberto Salcedo
dialogue<<
The town must not trade away resources it cannot replace simply because a project promises immediate benefits.
>>DIALOGUE
next=E01_FINAL
[/NODE]

[NODE]
id=E01_FINAL
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
Several weeks later, the proposed construction site remains untouched.
>>DIALOGUE
next=E01_FINAL_D2
[/NODE]

[NODE]
id=E01_FINAL_D2
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
So that's it? The project isn't happening?
>>DIALOGUE
next=E01_FINAL_D3
[/NODE]

[NODE]
id=E01_FINAL_D3
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mika Reyes
dialogue<<
Not under the proposal they submitted. They can return with a better plan, but the town doesn't have to accept one that leaves important questions unanswered.
>>DIALOGUE
next=E01_FINAL_D4
[/NODE]

[NODE]
id=E01_FINAL_D4
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Elias Navarro
expression=neutral
onstage=Protagonist|Elias Navarro
dialogue<<
We still need to protect the forest and monitor our water supply. Rejecting this proposal doesn't end that responsibility.
>>DIALOGUE
next=E01_FINAL_D5
[/NODE]

[NODE]
id=E01_FINAL_D5
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Adrian Cruz
expression=neutral
onstage=Protagonist|Adrian Cruz
dialogue<<
I hope the company gets another opportunity to present a stronger plan. The town deserves a serious proposal.
>>DIALOGUE
next=E01_FINAL_D6
[/NODE]

[NODE]
id=E01_FINAL_D6
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Mika Reyes
expression=neutral
onstage=Protagonist|Mika Reyes
dialogue<<
Some people will say we lost a chance for jobs.
>>DIALOGUE
next=E01_FINAL_D7
[/NODE]

[NODE]
id=E01_FINAL_D7
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Protagonist
expression=thinking
onstage=Protagonist|Mika Reyes
dialogue<<
Maybe. But a decision should consider what the town gains, what it risks, and whether those risks can actually be managed.
>>DIALOGUE
next=E01_FINAL_D8
[/NODE]

[NODE]
id=E01_FINAL_D8
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
San Isidro rejects the current data center proposal.
>>DIALOGUE
next=E01_FINAL_D8_LINE2
[/NODE]

[NODE]
id=E01_FINAL_D8_LINE2
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
The decision does not solve every challenge the town faces. But it protects the community from committing to a project before its most important questions have been answered.
>>DIALOGUE
next=E01_FINAL_D8_LINE3
[/NODE]

[NODE]
id=E01_FINAL_D8_LINE3
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
The forest remains standing. The town has time to consider a future that does not require sacrificing the resources on which its people depend.
>>DIALOGUE
next=E01_FINAL_D8_LINE4
[/NODE]

[NODE]
id=E01_FINAL_D8_LINE4
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
ENDING: A DECISION TO PROTECT
GOOD ENDING — COMMUNITY REJECTION
>>DIALOGUE
next=E01_FINAL_D8_LINE5
[/NODE]

[NODE]
id=E01_FINAL_D8_LINE5
background=assets/backgrounds/Sunlit Tropical Jungle Clearing.png
character=Narrator
dialogue<<
THE END
>>DIALOGUE
[/NODE]

[NODE]
id=S_TRAP_OFFICE
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
The records clerk steps away from the municipal office desk. An unattended terminal remains logged in to an internal records folder.
>>DIALOGUE
next=S_TRAP_OFFICE_LINE2
[/NODE]

[NODE]
id=S_TRAP_OFFICE_LINE2
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
A warning on the screen reads: RESTRICTED WORKING MATERIALS — NOT FOR PUBLIC DISTRIBUTION.
>>DIALOGUE
next=S_TRAP_OFFICE_LINE3
[/NODE]

[NODE]
id=S_TRAP_OFFICE_LINE3
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
The annex appears to contain the missing figures. It also includes staff names, contact details, and preliminary estimates.
>>DIALOGUE
next=S_TRAP_OFFICE_LINE4
[/NODE]

[NODE]
id=S_TRAP_OFFICE_LINE4
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
I know the folder is restricted. I could close it and request the redacted version through the proper process. Instead, I decide to copy the file before anyone returns.
>>DIALOGUE
next=S_TRAP_OFFICE_LINE5
[/NODE]

[NODE]
id=S_TRAP_OFFICE_LINE5
background=assets/backgrounds/Warm Anime Government Records Office.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
I tell myself that the public deserves to see what is being discussed, even though I do not have permission to access or release this material.
>>DIALOGUE
next=S_TRAP_02
[/NODE]

[NODE]
id=S_TRAP_HEARING
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
The hearing has ended, but the questions raised during the presentation remain unresolved.
>>DIALOGUE
next=S_TRAP_HEARING_LINE2
[/NODE]

[NODE]
id=S_TRAP_HEARING_LINE2
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
The restricted, unredacted working annex is still in my possession. It contains preliminary estimates as well as staff names and personal contact details.
>>DIALOGUE
next=S_TRAP_HEARING_LINE3
[/NODE]

[NODE]
id=S_TRAP_HEARING_LINE3
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=neutral
onstage=Protagonist
dialogue<<
I know the annex has not been cleared for public release. I could submit a formal request for the redacted version and challenge any delay through the proper process.
>>DIALOGUE
next=S_TRAP_HEARING_LINE4
[/NODE]

[NODE]
id=S_TRAP_HEARING_LINE4
background=assets/backgrounds/Sunlit Community Hall Auditorium.png
character=Protagonist
expression=thinking
onstage=Protagonist
dialogue<<
Instead, I decide to publish the entire file immediately to force public attention, even though doing so exposes information that does not belong in the public record.
>>DIALOGUE
next=S_TRAP_02
[/NODE]

[NODE]
id=S_TRAP_02
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The restricted annex is published online without redaction or independent verification.
>>DIALOGUE
next=S_TRAP_02_LINE2
[/NODE]

[NODE]
id=S_TRAP_02_LINE2
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The post spreads quickly. Some residents praise the disclosure. Others notice that private employee information has also been exposed.
>>DIALOGUE
next=S_TRAP_02_LINE3
[/NODE]

[NODE]
id=S_TRAP_02_LINE3
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The company reports the incident.
>>DIALOGUE
next=S_TRAP_02_LINE4
[/NODE]

[NODE]
id=S_TRAP_02_LINE4
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
Investigators trace the disclosure through access records and the account used to distribute the file.
>>DIALOGUE
next=S_TRAP_02_LINE5
[/NODE]

[NODE]
id=S_TRAP_02_LINE5
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The evidence connects the unauthorized access or release to you, who knew the material had not been cleared for public distribution.
>>DIALOGUE
next=S_TRAP_02_LINE6
[/NODE]

[NODE]
id=S_TRAP_02_LINE6
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
Your original questions about water, electricity, and environmental safeguards are pushed aside.
>>DIALOGUE
next=S_TRAP_02_LINE7
[/NODE]

[NODE]
id=S_TRAP_02_LINE7
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The investigation now concerns the unauthorized access and disclosure of protected records.
>>DIALOGUE
next=S_TRAP_02_LINE8
[/NODE]

[NODE]
id=S_TRAP_02_LINE8
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
Months later, after legal proceedings, you are sentenced to imprisonment.
>>DIALOGUE
next=S_TRAP_02_LINE9
[/NODE]

[NODE]
id=S_TRAP_02_LINE9
background=assets/backgrounds/Sunlit Anime Countryside Village Street.png
character=Narrator
dialogue<<
The town is left with the same unanswered environmental questions, while Mika waits outside the prison gate.
>>DIALOGUE
next=E03
[/NODE]

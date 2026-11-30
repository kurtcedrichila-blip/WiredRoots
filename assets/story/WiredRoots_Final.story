# WIRED ROOTS — FINAL STORY
# Format: compatible with the current StoryLoader.java
# Each NODE must contain id, background, character, and one dialogue block.
# A scene must use either next= OR one or more choice= properties, never both.
# Empty background values are intentional where no matching asset is currently confirmed.
#
# Four chapters | Short visual novel | Three endings
# Main route: S01 -> S02 -> ... -> S20 -> one ending
# Trap route: S13 -> S_TRAP_01 -> S_TRAP_02 -> E03
#
# Choices mostly converge. Important choices test judgment, evidence handling,
# environmental literacy, and respect for proper process.

# ============================================================
# CHAPTER 1 — RETURNING HOME
# ============================================================

[NODE]
id=S01
background=
character=Narrator
dialogue<<
A new story begins.

After a semester away, the protagonist returns to San Isidro, a small town surrounded by forests, farms, and familiar faces.

The town has changed less than expected. But a proposal on the outskirts may change its future.
>>DIALOGUE
next=S01_SELECT
[/NODE]

[NODE]
id=S01_SELECT
background=
character=Protagonist
dialogue<<
Before the journey begins, decide how the protagonist will be presented.
>>DIALOGUE
choice=Play as the male protagonist.|S01_MALE
choice=Play as the female protagonist.|S01_FEMALE
[/NODE]

[NODE]
id=S01_MALE
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
The protagonist steps off the bus, adjusts a backpack, and looks toward the familiar road leading into town.

San Isidro. Home, at last.
>>DIALOGUE
next=S02
[/NODE]

[NODE]
id=S01_FEMALE
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
The protagonist steps off the bus, adjusts a backpack, and looks toward the familiar road leading into town.

San Isidro. Home, at last.
>>DIALOGUE
next=S02
[/NODE]

[NODE]
id=S02
background=assets/backgrounds/Forest Entrance.png
character=Narrator
dialogue<<
The afternoon is warm. Small stores line the road, motorcycles pass by, and residents continue their routines.

A familiar voice calls from across the street.
>>DIALOGUE
next=S02_P1
[/NODE]

[NODE]
id=S02_P1
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
>>DIALOGUE
choice="Everything looks almost the same."|S02_P2
[/NODE]

[NODE]
id=S02_P2
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"Wait... Is that you? You're finally back!"
>>DIALOGUE
next=S02_P3
[/NODE]

[NODE]
id=S02_P3
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
>>DIALOGUE
choice="Mika! It's been a while."|S02_P4
[/NODE]

[NODE]
id=S02_P4
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"An entire semester away. I was beginning to think you had forgotten San Isidro."
>>DIALOGUE
next=S02_P5
[/NODE]

[NODE]
id=S02_P5
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
>>DIALOGUE
choice="College has been keeping me busy. What's been happening here?"|S02_P6
[/NODE]

[NODE]
id=S02_P6
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"Quite a lot, actually. A company wants to build a data center near the forest."
>>DIALOGUE
next=S02_P7
[/NODE]

[NODE]
id=S02_P7
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
>>DIALOGUE
choice="A data center? Here?"|S03
[/NODE]

[NODE]
id=S03
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"Some people see jobs and better infrastructure. Others worry about water, electricity, and the land around it."
>>DIALOGUE
choice="What's worrying the residents most?"|S04
choice="What does the company promise to bring to town?"|S04
choice="Has the project already been approved?"|S04
[/NODE]

[NODE]
id=S04
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"The town is holding a public meeting tomorrow. The company will explain its proposal, and residents can ask questions."

"That's what the mayor promised. Whether the answers will satisfy everyone is another matter."
>>DIALOGUE
next=S04_P1
[/NODE]

[NODE]
id=S04_P1
background=assets/backgrounds/Forest Entrance.png
character=Protagonist
dialogue<<
>>DIALOGUE
choice="I should hear the discussion before forming an opinion."|S04_M2
[/NODE]

[NODE]
id=S04_M2
background=assets/backgrounds/Forest Entrance.png
character=Mika Reyes
dialogue<<
"Good. Come with me. You can decide what you think after listening to both sides."
>>DIALOGUE
next=S05
[/NODE]

# ============================================================
# CHAPTER 2 — THE CONTROVERSY
# ============================================================

[NODE]
id=S05
background=
character=Narrator
dialogue<<
The following afternoon, residents gather inside the San Isidro Community Hall.

At the front stands Adrian Cruz, the company's representative. Beside the officials is Mayor Roberto Salcedo. Elias Navarro, a local environmental advocate, sits among the residents.

Mika finds two empty seats near the aisle.
>>DIALOGUE
next=S06
[/NODE]

[NODE]
id=S06
background=
character=Adrian Cruz
dialogue<<
ADRIAN:
"Thank you for giving us the opportunity to present our proposal."

"Our data center would store and process digital information used by online services, businesses, and institutions."

"The project could create construction and technical jobs, increase local investment, and improve supporting infrastructure."

"We also recognize that a facility like this requires substantial resources. Our proposal includes cooling systems, a reliable electricity supply, and environmental management measures."

PROTAGONIST (THOUGHT):
"The benefits sound significant. But the resource requirements could be significant too."
>>DIALOGUE
next=S07
[/NODE]

[NODE]
id=S07
background=
character=Elias Navarro
dialogue<<
ELIAS:
"Nobody here is saying that technology has no value. We use it every day."

"But a data center does not exist in the cloud. It occupies land, consumes electricity, produces heat, and may require water for cooling."

"Our town already experiences dry periods. Before we welcome a project of this scale, we need to know what it will demand from the resources we share."

ADRIAN:
"Those are reasonable questions. The company is prepared to discuss its plans."

ELIAS:
"Then let's discuss actual figures and enforceable safeguards, not promises alone."
>>DIALOGUE
next=S08
[/NODE]

[NODE]
id=S08
background=
character=Mayor Roberto Salcedo
dialogue<<
MAYOR SALCEDO:
"Both the potential benefits and the concerns deserve serious consideration."

"The proposal has not received final approval. The local government must evaluate the available documents and hear from the community."

PROTAGONIST:
"What information should we ask for first?"

MIKA:
"That depends on what matters most to you. But don't settle for a confident presentation. Ask how the claims can be checked."
>>DIALOGUE
choice=Ask for the projected water demand and its source.|S09
choice=Ask how the electricity demand will affect the local grid.|S09
choice=Ask how the company will protect the forest and nearby communities.|S09
[/NODE]

[NODE]
id=S09
background=
character=Mika Reyes
dialogue<<
The meeting ends with more questions than answers.

MIKA:
"I noticed something in the project summary. It refers to a supplementary technical report, but I didn't see it in the documents handed out."

PROTAGONIST:
"Could it have been a separate attachment?"

MIKA:
"Possibly. Or perhaps it hasn't been released with the public summary."

PROTAGONIST:
"Then we shouldn't assume it was deliberately hidden. But we should find out whether it exists and what it says."

MIKA:
"There's a public records desk at the municipal office. We can start there tomorrow."
>>DIALOGUE
next=S10
[/NODE]

# ============================================================
# CHAPTER 3 — THE INVESTIGATION
# ============================================================

[NODE]
id=S10
background=
character=Protagonist
dialogue<<
That evening, the protagonist reviews the public project summary.

The document describes the facility and its expected benefits. It also refers to technical appendices that are not attached.

PROTAGONIST:
"I have a summary, but not enough detail to evaluate the claims."

"Before I decide whether this project is good or bad, I need to understand what the numbers actually mean."
>>DIALOGUE
next=S11
[/NODE]

[NODE]
id=S11
background=
character=Narrator
dialogue<<
A data center houses computer servers that store, process, and transmit information.

Those servers use electricity and generate heat. Cooling systems help keep equipment within safe operating temperatures.

Different designs have different resource requirements. The impact cannot be judged from the words "data center" alone.
>>DIALOGUE
choice=Investigate water use and cooling.|S12_WATER
choice=Investigate electricity use and backup power.|S12_POWER
choice=Investigate land use and the surrounding ecosystem.|S12_ECO
[/NODE]

[NODE]
id=S12_WATER
background=
character=Protagonist
dialogue<<
The protagonist reads about cooling systems.

Some facilities use air-based cooling. Others use water-based systems, and some use a combination depending on climate and design.

PROTAGONIST:
"Water use isn't just one number. I need to know the cooling design, the source of the water, and how much is consumed rather than returned."

A useful measure is water usage effectiveness, or WUE. It relates water consumption to the facility's IT energy use.

A credible assessment should explain its assumptions, expected seasonal demand, and whether the source competes with household or agricultural needs.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S12_POWER
background=
character=Protagonist
dialogue<<
The protagonist examines the facility's projected electricity demand.

Servers need a continuous power supply. Cooling equipment also uses electricity, and backup generators may operate during outages or testing.

PROTAGONIST:
"I should ask how much power the facility needs, where that power comes from, and what happens during peak demand."

Power usage effectiveness, or PUE, compares a data center's total energy use with the energy used by its IT equipment. It can help describe efficiency, but it does not by itself reveal the facility's total impact on the local grid.

The assessment should also explain backup systems, emissions controls, and expected demand over time.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S12_ECO
background=
character=Protagonist
dialogue<<
The proposed site is near a forested area.

The protagonist reads about environmental impact assessments and baseline studies.

PROTAGONIST:
"To measure change, we need to know what the site is like before construction."

A proper review should consider habitats, drainage, noise, construction traffic, vegetation removal, and nearby residents.

Mitigation measures matter, but they should be specific and measurable. A promise to "protect nature" is difficult to evaluate without clear standards and monitoring.
>>DIALOGUE
next=S13
[/NODE]

[NODE]
id=S13
background=
character=Mika Reyes
dialogue<<
At the municipal office, Mika speaks with a records clerk. The clerk confirms that a supplementary annex exists.

CLERK:
"The public version can be requested through the records process. Some internal working materials are restricted because they contain preliminary figures and personal information."

MIKA:
"So there is more information. We just need to obtain the version we're allowed to review."

PROTAGONIST:
"That may take time. The hearing is approaching."

MIKA:
"We have to decide how to handle this."
>>DIALOGUE
choice=Submit a formal request for the public, redacted annex.|S14
choice=Continue using the available public documents and clearly state what is missing.|S14
choice=Open the restricted working folder on the unattended office terminal and copy the annex before anyone returns.|S_TRAP_01
[/NODE]

[NODE]
id=S14
background=
character=Adrian Cruz
dialogue<<
The next day, the protagonist meets Adrian outside the community development office.

PROTAGONIST:
"I found a reference to a supplementary annex. Can the company provide the version intended for public review?"

ADRIAN:
"I can ask our team to confirm which documents have been cleared for release. Some working drafts contain preliminary estimates that may change."

PROTAGONIST:
"Then the public should be able to distinguish preliminary figures from final commitments."

ADRIAN:
"That's fair. But please don't treat an unfinished estimate as proof of an actual impact."

PROTAGONIST:
"I won't. I want to compare what is confirmed, what is projected, and what remains unanswered."
>>DIALOGUE
next=S15
[/NODE]

[NODE]
id=S15
background=
character=Elias Navarro
dialogue<<
ELIAS:
"I heard you're reviewing the technical side. What have you found?"

PROTAGONIST:
"Some important details still need clarification. But I can't honestly say the project will cause a specific amount of damage without reliable figures."

ELIAS:
"I agree that we need evidence. But uncertainty should not automatically count in the company's favor either."

PROTAGONIST:
"Then we should ask who carries the risk while the information is incomplete."

ELIAS:
"Exactly. Residents depend on the same water, land, and power infrastructure. The company should explain how it will avoid placing those resources under unreasonable pressure."
>>DIALOGUE
next=S16
[/NODE]

[NODE]
id=S16
background=
character=Protagonist
dialogue<<
The protagonist organizes the findings into three groups.

CONFIRMED:
The facility will require land, electricity, cooling, and supporting infrastructure.

PROJECTED:
The company has estimates for resource use and proposed environmental measures.

UNRESOLVED:
The public materials do not yet provide enough detail to independently verify every estimate or guarantee that safeguards will be effective.

PROTAGONIST:
"I need to present all three categories. If I exaggerate, people may dismiss the real concerns. If I ignore the gaps, the town may make a decision without understanding the risks."
>>DIALOGUE
next=S17
[/NODE]

[NODE]
id=S17
background=
character=Mika Reyes
dialogue<<
MIKA:
"Are you ready for the hearing?"

PROTAGONIST:
"Almost. I have to decide how to present the findings."

MIKA:
"People may want a simple answer: build it or don't build it."

PROTAGONIST:
"But the evidence isn't always simple. We can explain what is known, identify what is missing, and recommend what should happen next."

MIKA:
"Then make sure the residents understand why those missing details matter."
>>DIALOGUE
next=S18
[/NODE]

# ============================================================
# CHAPTER 4 — THE DECISION
# ============================================================

[NODE]
id=S18
background=
character=Mayor Roberto Salcedo
dialogue<<
The community hall is full again.

MAYOR SALCEDO:
"Today's hearing will consider the company's proposal, the residents' concerns, and the information gathered during the review."

ADRIAN:
"We believe the project can bring employment and improve digital infrastructure. We are prepared to comply with the applicable environmental requirements."

ELIAS:
"Compliance is a starting point, not a substitute for transparency. We need clear limits, independent monitoring, and a way for residents to report problems."

MAYOR SALCEDO:
"We will hear the findings before deciding how to proceed."
>>DIALOGUE
next=S19
[/NODE]

[NODE]
id=S19
background=
character=Protagonist
dialogue<<
The protagonist presents the findings.

PROTAGONIST:
"A data center can provide real economic and technological benefits. It can also place demands on water, electricity, land, and local infrastructure."

"The information currently available does not establish that severe environmental damage is inevitable. But it also does not give the community enough detail to independently verify every important claim."

"We should distinguish an estimate from a measured result, a proposed safeguard from an enforceable requirement, and a company's assurance from independent monitoring."

ADRIAN:
"We are willing to answer specific questions and discuss additional conditions."

ELIAS:
"Then those conditions must be decided before construction, not after problems appear."

MAYOR SALCEDO:
"Thank you. We need your final recommendation."
>>DIALOGUE
next=S20
[/NODE]

[NODE]
id=S20
background=
character=Protagonist
dialogue<<
The room grows quiet.

The protagonist knows that each option carries consequences. Rejecting the proposal may cost the town potential jobs and investment. Allowing construction may expose residents and the environment to risks that have not been fully evaluated. Releasing restricted material could draw attention to unanswered questions, but may also violate the rules that protect confidential records.

What should San Isidro do?
>>DIALOGUE
choice=Recommend rejecting the current proposal until the company provides verifiable resource data and a complete environmental review.|E01
choice=Recommend allowing construction to proceed under the company's proposed safeguards and review the results during operation.|E02
choice=Publish the restricted, unredacted working annex immediately to force public attention, even though it was not cleared for release.|S_TRAP_01
[/NODE]

# ============================================================
# TRAP ENDING — THE PRICE OF EXPOSURE
# ============================================================

[NODE]
id=S_TRAP_01
background=
character=Protagonist
dialogue<<
The office terminal is still logged in to an internal records folder.

A warning on the screen reads: RESTRICTED WORKING MATERIALS — NOT FOR PUBLIC DISTRIBUTION.

The annex appears to contain the missing figures. It also includes staff names, contact details, and preliminary estimates.

PROTAGONIST:
"If this is the information the public needs, waiting for the formal process may mean waiting too long."

MIKA:
"That folder is restricted. We don't know why every page is protected, and we don't know whether these figures are final."

PROTAGONIST:
"I could copy it now. People deserve to see what is being discussed."

MIKA:
"Or we could request the redacted version and challenge the delay through the proper process."

The protagonist makes a decision that cannot easily be undone.
>>DIALOGUE
next=S_TRAP_02
[/NODE]

[NODE]
id=S_TRAP_02
background=
character=Narrator
dialogue<<
The annex is copied and posted online without redaction or independent verification.

The post spreads quickly. Some residents praise the disclosure. Others notice that private employee information has also been exposed.

The company reports the incident. Investigators trace the copied files to the municipal terminal and recover messages showing that the protagonist knew the folder was restricted.

The protagonist's original questions about water, electricity, and environmental safeguards are pushed aside. The investigation now concerns the unauthorized access and disclosure of protected records.

Months later, after legal proceedings, the protagonist is sentenced to imprisonment.

The town is left with the same unanswered environmental questions, while Mika waits outside the prison gate.
>>DIALOGUE
next=E03
[/NODE]

[NODE]
id=E03
background=
character=Mika Reyes
dialogue<<
MIKA:
"I know you wanted people to see what was missing."

PROTAGONIST:
"I thought exposing everything would force them to answer."

MIKA:
"But the file contained information that wasn't ours to release. And some of the numbers weren't even final."

PROTAGONIST:
"I wanted to protect the town. Instead, the discussion became about what I did."

MIKA:
"The questions still matter. But how we pursue the answers matters too."

NARRATION:
The protagonist's imprisonment becomes a warning: public interest does not make every method responsible.

The town still needs transparency, evidence, and environmental accountability. But the person who tried to demand them can no longer take part in the decision.

ENDING: THE PRICE OF EXPOSURE
TRAP ENDING — IMPRISONMENT

THE END
>>DIALOGUE
[/NODE]

# ============================================================
# BAD ENDING — THE PROMISE OF PROGRESS
# ============================================================

[NODE]
id=E02
background=
character=Narrator
dialogue<<
The local government accepts the company's proposed safeguards and allows construction to proceed.

The company begins clearing the site and building access roads. New jobs become available, and some residents welcome the investment.

But the monitoring conditions are broad, public reporting is limited, and the resource-use figures are not independently reviewed before operations begin.

Months later, during a dry season, nearby residents report pressure on the local water supply. The company states that its operations remain within its projected limits, but the community has little access to the data needed to verify that claim.

Backup power testing also raises concerns about noise and emissions.

None of these reports alone proves that the data center caused every problem. Yet the town has no strong monitoring system to determine what is happening or require timely corrective action.
>>DIALOGUE
next=E02_FINAL
[/NODE]

[NODE]
id=E02_FINAL
background=
character=Elias Navarro
dialogue<<
ELIAS:
"They told us the safeguards would be enough."

PROTAGONIST:
"Some of them may be working. But we don't have the information to know where the problems are coming from."

MIKA:
"And now that construction is finished, changing the plan will be harder."

ADRIAN:
"The company remains committed to meeting its requirements. We are open to reviewing documented concerns."

PROTAGONIST:
"We should have required clearer limits and independent monitoring before the project began."

NARRATION:
San Isidro gains investment and employment, but the community struggles to hold the project accountable.

Development continues. So do the unanswered questions.

ENDING: THE PROMISE OF PROGRESS
BAD ENDING — UNCHECKED DEVELOPMENT

THE END
>>DIALOGUE
[/NODE]

# ============================================================
# GOOD ENDING — A DECISION TO PROTECT
# ============================================================

[NODE]
id=E01
background=
character=Mayor Roberto Salcedo
dialogue<<
MAYOR SALCEDO:
"After reviewing the presentation and the public comments, the council has decided not to approve the current proposal."

"The company may submit a new proposal in the future, but it must first provide complete and independently verifiable information about water demand, electricity requirements, site impacts, and enforceable environmental safeguards."

ADRIAN:
"We are disappointed, but we understand that the current submission has not answered every concern. We will review the council's requirements."

ELIAS:
"This does not mean every data center is harmful. It means this proposal has not yet demonstrated that it can operate responsibly in this location."

MAYOR SALCEDO:
"The town must not trade away resources it cannot replace simply because a project promises immediate benefits."
>>DIALOGUE
next=E01_FINAL
[/NODE]

[NODE]
id=E01_FINAL
background=
character=Mika Reyes
dialogue<<
Several weeks later, the proposed construction site remains untouched.

MIKA:
"So that's it? The project isn't happening?"

PROTAGONIST:
"Not under the proposal they submitted. They can return with a better plan, but the town doesn't have to accept one that leaves important questions unanswered."

ELIAS:
"We still need to protect the forest and monitor our water supply. Rejecting this proposal doesn't end that responsibility."

ADRIAN:
"I hope the company gets another opportunity to present a stronger plan. The town deserves a serious proposal."

MIKA:
"Some people will say we lost a chance for jobs."

PROTAGONIST:
"Maybe. But a decision should consider what the town gains, what it risks, and whether those risks can actually be managed."

NARRATION:
San Isidro rejects the current data center proposal.

The decision does not solve every challenge the town faces. But it protects the community from committing to a project before its most important questions have been answered.

The forest remains standing. The town has time to consider a future that does not require sacrificing the resources on which its people depend.

ENDING: A DECISION TO PROTECT
GOOD ENDING — COMMUNITY REJECTION

THE END
>>DIALOGUE
[/NODE]

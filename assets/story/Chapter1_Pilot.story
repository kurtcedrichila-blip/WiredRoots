# Opening pilot for testing the external story loader.
# This is a small playable slice, not the complete Chapter 1 conversion.

[NODE]
id=S01
background=
character=Narrator
dialogue<<
A new story begins.
After spending an entire semester away from home, the protagonist is finally returning to the place where everything started.
>>DIALOGUE
next=S01_SELECT
[/NODE]

[NODE]
id=S01_SELECT
background=
character=Protagonist
dialogue<<
>>DIALOGUE
choice=Male Protagonist|S01_AFTER_SELECTION|PROTAGONIST_MALE
choice=Female Protagonist|S01_AFTER_SELECTION|PROTAGONIST_FEMALE
[/NODE]

[NODE]
id=S01_AFTER_SELECTION
background=
character=Narrator
dialogue<<
San Isidro. A small town filled with familiar faces, quiet streets, and memories from the past.
Little does the protagonist know that things may not be as ordinary as they once were.
>>DIALOGUE
next=S02_NARRATION
[/NODE]

[NODE]
id=S02_NARRATION
background=
character=Narrator
dialogue<<
The bus finally reaches its destination. The protagonist steps outside, carrying a backpack and a small travel bag.
>>DIALOGUE
next=S02_LINE1
[/NODE]

[NODE]
id=S02_LINE1
background=
character=Protagonist
dialogue<<
Finally… San Isidro.
>>DIALOGUE
next=S02_LINE2
[/NODE]

[NODE]
id=S02_LINE2
background=
character=Protagonist
dialogue<<
It’s been a while.
>>DIALOGUE
next=S02_CHOICE
[/NODE]

[NODE]
id=S02_CHOICE
background=
character=Protagonist
dialogue<<
>>DIALOGUE
choice=Nothing really changes around here, does it?|S02_A|ARRIVAL_REACTION_A
choice=I actually missed this place.|S02_B|ARRIVAL_REACTION_B
choice=I wonder what’s changed.|S02_C|ARRIVAL_REACTION_C
[/NODE]

[NODE]
id=S02_A
background=
character=Protagonist
dialogue<<
Everything looks almost exactly the same.
>>DIALOGUE
next=S02_CONTINUE
[/NODE]

[NODE]
id=S02_B
background=
character=Protagonist
dialogue<<
Didn’t think I’d say this, but I kind of missed being here.
>>DIALOGUE
next=S02_CONTINUE
[/NODE]

[NODE]
id=S02_C
background=
character=Protagonist
dialogue<<
I wonder if anything interesting happened while I was away.
>>DIALOGUE
next=S02_CONTINUE
[/NODE]

[NODE]
id=S02_CONTINUE
background=
character=Protagonist
dialogue<<
Well, I should probably head into town.
>>DIALOGUE
next=S02_STREETS
[/NODE]

[NODE]
id=S02_STREETS
background=
character=Narrator
dialogue<<
The streets are filled with familiar sights. Small stores line the roads, motorcycles pass by, and residents continue with their usual routines.
>>DIALOGUE
next=S02_HOME
[/NODE]

[NODE]
id=S02_HOME
background=
character=Narrator
dialogue<<
After a long semester away, the protagonist is finally home.
>>DIALOGUE
[/NODE]

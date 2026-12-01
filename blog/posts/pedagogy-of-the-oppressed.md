Title: Stop making deposits: what a 1968 book about literacy taught me about teaching Clojure
Date: 2026-11-30
Tags: pedagogy, teaching, formats
Preview: true

<!--
  Drafting notes (HTML comments don't show on the page):
  - AI-drafted 2026-11-30 from Jordan's highlighted pages of Pedagogy of the
    Oppressed (pp. 83-86, 92-95, 120-125), for Jordan to rewrite. Page numbers
    are from Jordan's copy; other editions paginate differently.
  - CHECK BEFORE PUBLISHING:
    * The "act of depositing" quote is from chapter 2 and is NOT in the
      screenshots. Check the wording against your copy.
    * Bio facts (1921, Recife, 300 harvesters / 45 days / 1962, 70 days in
      jail, Chile, 1968 / 1970 / 1974) come from Wikipedia's Paulo Freire page.
      Many sources say the 45-day literacy experiment was in Angicos in 1963.
      Wikipedia says 1962 and doesn't name the town, so the town is left out.
    * Rich Hickey quotes are from the Design in Practice transcript
      (matthiasn/talk-transcripts @ 773d299).
    * Teaching Clojure Together quotes come from the talk sheet
      (clj-devrel notes/, "Teaching Clojure Together - The Sheet"):
      - Raf's "transmitting knowledge" opener, mob and peer-learning lines are
        in raf-latest and the 2024-10-21/22 tabs.
      - Workshop plan: "Highs and Lows" = Teaching Tech Together intro
        exercise; "father watsons questions"; misconception "lecturing is
        effective teaching". The outro tab sends people to TTT.
    * Split from the combined draft on 2026-11-30. The leg-day framing and
      The Courage to Create moved to leg-day-for-your-brain.md (part 2).
  - The one <span class="draft"> left needs you: your "w/ example in Teach
    Together" margin note (p. 122). Claude didn't find a matching example in
    the sheet or in TTT's "Teach Together" section (that one is about
    co-teaching models).
  - Preview: true keeps this post off the blog index, tags, feeds and the
    Learn page. It's still reachable at its URL. Delete the line to publish;
    don't write "Preview: false".
  - An "end-of-preview" HTML comment marks where the excerpt on the blog index stops.
-->

In my <a href="/powertools-and-parens/blog/session-formats.html">post about session formats</a> I dropped a fun fact: giving tech talks may be fun and exciting (for some), and the format is certainly familiar, but it's the least effective (and least fun) one for the learner.

I learned this during my exploration into <i> technical pedagogy of adult free range learners </i> I did during the early years of [Clojure Camp](https://clojure.camp). What I didn't realize is that so many of the themes and ideas were being raised and discussed for decades prior.  A book from 1968 authored by a Brazilian educator had already named the problem, explained why it happens, and described what to do instead. So naturally I've been reading it armed with a slew of rainbow (scented!) highlighters and writing "datomic?" in the margins.

(I heard there was a [literacy crisis](https://nces.ed.gov/surveys/piaac/2023/national_results.asp), and I'm not about that, so I'm training myself to read books again. It's hard to focus, and that's exactly why I read with a highlighter in hand and then infodump to all my friends. Including you, dear reader!)

This is part 1 of 2. [Part 2](/powertools-and-parens/blog/leg-day-for-your-brain.html) is about Rollo May's *The Courage to Create* (1975), and why I think we all need leg day for our brains.

This post covers what I've learned so far. You don't need any background in education to follow along. I didn't have any either.

<!-- end-of-preview -->

## First: what's "pedagogy"?

In our ["Teaching Clojure Together"](https://www.youtube.com/watch?v=xOPoYHxZjdc) talk at Clojure Conj 2024, I feel like I said it best: "pedagogy: fancy word. just means 'leading children.'" (It comes from the [Greek](https://en.wikipedia.org/wiki/Pedagogy) for someone who walked kids to school.) 

These days **pedagogy** (PED-uh-go-jee) just means the method and practice of teaching. It's not *what* you teach, it's *how* teaching happens: who talks, who asks the questions, who decides what's worth learning, and what the learner is expected to do with it.

Every time you onboard a teammate, explain a PR, run a workshop or give a conference talk, you're using a pedagogy. You just might not have picked it on purpose.

## The book and the person

[Paulo Freire](https://en.wikipedia.org/wiki/Paulo_Freire) was born in Recife, in northeastern Brazil, in 1921. His family fell into poverty during the Great Depression, and he fell four grades behind in school. Later he said: "I didn't understand anything because of my hunger. I wasn't dumb." That stuck with him. Whether people learn has a lot to do with the conditions they're learning in, not just with how smart they are.

He became an educator and ran adult literacy programs. In 1962, in one of his programs, 300 sugarcane workers learned to read and write in 45 days. Instead of drilling the alphabet from a primer, his groups (he called them **culture circles**) learned to read words that came from their own lives and work, and talked about what those words meant to them.

It worked so well that the government approved thousands of culture circles across the country. Then in 1964 a military coup ended the program. Freire was jailed for 70 days as a traitor and spent years in exile, mostly in Chile. That's where [*Pedagogy of the Oppressed*](https://en.wikipedia.org/wiki/Pedagogy_of_the_Oppressed) comes from. It came out in 1968, and in English and Spanish in 1970. Under the military regime it wasn't published in Brazil until 1974.

Freire was writing about peasants and urban workers living under real domination, but I'm not saying your team's onboarding doc is oppression. What is relevant is his analysis of *how teaching works*. And one thing translates very directly: in every room, someone decides who gets to ask "why?"

## Two ways to teach

Freire describes two ways of teaching: 

### The banking method

In **banking education**, the teacher has the knowledge and the students are empty accounts. Teaching means making deposits. In chapter 2 Freire puts it this way: "Education thus becomes an act of depositing, in which the students are the depositories and the teacher is the depositor."

Students receive, file and store. They're "objects of assistance," not people doing the thinking. The content is decided ahead of time by the teacher, who, in Freire's words, "answers his own question, by organizing his own program" (p. 93).

If you've ever been ["slop cannoned"](https://stopsloppypasta.ai/en/), sat through a 45-minute slide deck about something you'll never touch, or surrendered your critical thinking to LLMs congratulations: you've been banked.  

Wading through the oceans of sloppypasta erodes trust like it's the [Pacifica coastline](https://abc7news.com/story/bay-area-el-nio-pacifica-residents-forced-evacuate-relentless-surf-erosion-threaten-coastal-homes/20100936/)  
However it's important to remember that even Freire doesn't say banking teachers are bad people. He says the method usually comes from *good intentions*:

> "Many political and educational plans have failed because their authors designed them according to their own personal views of reality, never once taking into account (except as mere objects of their actions) the *men-in-a-situation* to whom their program was ostensibly directed." (p. 94)

Ouch. I've written that program. I've given those talks.  I've been those authors.  
(I've even dared to slop cannon copious amounts of AI assisted research and planning docs at <i> alex miller </i>.  
and let me tell you - he did not love that.... in fact his exact words were "I hate this.")  
Ouch. 

### Problem-posing education

In **problem-posing education**, the teacher and the students look at a real situation *together* and treat it as a problem to work on. Freire's word for this is **dialogue**, and he's very clear that it isn't optional:

> "Banking education resists dialogue; problem-posing education regards dialogue as indispensable to the act of cognition which unveils reality." (p. 83)

He also rearranges the roles. The teacher becomes a **teacher-student** and the students become **students-teachers**, so everyone is learning and everyone is teaching. 

> "Authentic education is not carried on by 'A' *for* 'B' or by 'A' *about* 'B,' but rather by 'A' *with* 'B,' mediated by the world." (p. 93)

So what does it look like in practice? In chapter 3 there's a great example. An educator asks a culture circle what they'd like to discuss. Someone says "I'd like to talk about nationalism." The educator writes it down and asks: "What does nationalism mean? Why is a discussion about nationalism of any interest to us?" (p. 124). Then:

> "My experience shows that when a suggestion is posed as a problem to the group, new themes appear." (p. 124)

The teacher didn't answer the question. They gave it back, sharper.

### Side by side

Most of this table is straight from my pink-and-purple highlights on pp. 83–85:

| | Banking | Problem-posing |
|---|---|---|
| The student is… | an empty account, an "object of assistance" | a critical thinker, a co-investigator |
| Dialogue is… | resisted | "indispensable to the act of cognition" |
| Reality is… | static, a "well-behaved" present | "a reality in process, in transformation" |
| It emphasizes… | permanence | becoming: "In order *to be*, it must *become*" |
| The learner's situation is… | fated, so adapt to it | "a problem," and therefore a challenge |
| The content comes from… | the teacher's plan | the learners' own world, given back to them as problems |
| Creativity is… | inhibited | the basis of the whole thing |

## Clojure people already do this (they call it Socratic)

The minute I read about problem-posing, I thought of how Clojure and Datomic folks design things.

In his talk [Design in Practice](https://www.youtube.com/watch?v=c5QF2HjHLSE) (2023), Rich Hickey recommends the **Socratic method**: working through an idea by asking and answering questions, then questioning the answers. [His slide](https://download.clojure.org/presentations/DesignInPractice.pdf) describes it as "interrogate 'ask together'" and "examine an idea dispassionately, questioning its underlying assumptions." And he's careful to say what it *isn't*:

> "It is an activity you do together. It is not like a leader torturing people with questions, although my teammates will disagree with that statement. But it means to sort of work together on trying to find the truth by asking and answering questions." ([transcript](https://github.com/matthiasn/talk-transcripts/blob/773d2992d72d5b7e8c5d06264c498b7a3c8f604e/Hickey_Rich/DesignInPractice.md))

The [last slide](https://github.com/matthiasn/talk-transcripts/blob/773d2992d72d5b7e8c5d06264c498b7a3c8f604e/Hickey_Rich/DesignInPractice.md?plain=1#L2060-L2066) thanks "my other Socratic ~~victims~~ friends on the Clojure and Datomic teams." So it's not just a talk, it's how those teams work. Another slide says "We don't define/opine the truth, we discover it," which could almost be a line from Freire.

He also shares [four questions](https://github.com/matthiasn/talk-transcripts/blob/773d2992d72d5b7e8c5d06264c498b7a3c8f604e/Hickey_Rich/DesignInPractice.md?plain=1#L481-L495) a Jesuit teacher, Father Watson, used to ask in every class: *Where are you at? Where are you going? What do you know? What do you need to know?* Then: "Devs are good at the first two, but those miss 'why?'"

Hold that thought, because in my copy of Freire there's a word I circled so hard I almost went through the page:

> "No oppressive order could permit the oppressed to begin to question: **Why?**" (p. 86)



One honest caveat: the Socratic method and Freire's dialogue aren't the same thing. In the classic version Socrates already knows where he's going and steers you there with questions, which can turn into banking with extra steps. ("Leading the witness," basically.) Freire's teacher is genuinely learning too, and the *learners* help decide what's worth talking about. Rich's "ask together" and "you are not your idea" sit closer to Freire's side, IMO. The test is whether the person asking the questions is willing to be wrong.

## Some margin notes I couldn't stop thinking about

### "datomic?"

On p. 92 Freire contrasts **critical thinking**, which sees reality "as process, as transformation, rather than as a static entity," with **naive thinking**, which wants a "normalized" and "well-behaved" present. Then he quotes the educator Pierre Furter:

> "The goal will no longer be to eliminate the risks of temporality by clutching to guaranteed space, but rather to temporalize space… The universe is revealed to me not as space, imposing a massive presence to which I can but adapt, but as a scope, a domain which takes shape as I act upon it."

That's where I wrote "datomic?" in the margin. Most databases clutch to guaranteed space: there's a place, you overwrite it, and the past is gone. Datomic temporalizes it. In [Datomic's data model](https://docs.datomic.com/whatis/data-model.html), "information accumulates over time, and change is represented by accumulating the new, not by modifying or removing the old." The database is a history you can ask questions of, not a box you keep painting over.

Is Freire secretly a database theorist? No. But I like that a teaching philosophy and a database design can share a refusal to treat "right now" as the only thing that's real.

### "clojure philosophy?" (praxis)

Chapter 4 opens with the book's big idea, **praxis**: "human activity consists of action and reflection: it is praxis; it is transformation of the world". Freire warns that it can't be reduced to either:

- **verbalism**: words with no action, or
- **activism**: action with no reflection.

When I read that, I thought of the [REPL](https://clojure.org/guides/repl/introduction). You try something (action), look at the result (reflection), and try again, in a loop tight enough that the two blur together. Theory and practice in the same five seconds.

### "AI slop: opposite of praxis"

This is the one at the bottom of the page with an arrow pointing to it. If praxis is reflection plus action, then slop is words that nobody reflected on and nobody acted on. It's verbalism at industrial scale. And taking it in passively, accepting a wall of generated code you didn't reason through, is basically banking: someone (something?) deposits, you store.

That connects to the formats post too. When less code passes through one person's head, shared understanding has to come from somewhere else: reading it together, questioning it together. That's dialogue.

## Teaching Tech Together (and *Teaching Clojure Together*)

In 2024, [Rafal Dittwald](https://github.com/rafd) and I gave a talk at Clojure/conj called [Teaching Clojure Together](https://www.youtube.com/watch?v=xOPoYHxZjdc), about what we'd learned running [Clojure Camp](https://clojure.camp). I hadn't read Freire yet. Rereading our script now is a little spooky.

Raf opened with this:

> "teaching is often thought of just as 'transmitting knowledge'. you 'know some stuff', you give a lecture, or write a book, and tada! learning. but 'transmitting knowledge' is just the goal, it doesn't really say anything about 'how'."

That's the banking method, described by someone who'd never heard the term. Our alternative was to treat teaching as **learning experience design**, the way UX design treats software: figure out what the learner is actually experiencing, then design for that.

My part was "pedagogy 101." where I claimed "more antiquated forms of education relied on students passively receiving information… listening, reading, watching." (Deposits!) My takeaway advice to experts was to "lead w authentic curiosity. ask questions that reveal their motivations, desires and prior related experience" so you can "meet them where they're at." Freire says almost exactly that: the starting point has to be "the present, existential, concrete situation, reflecting the aspirations of the people" (p. 95).

I also discuss how experts are "usually well intentioned," but they can have a tendency to infodump, solve things by intuition without explaining why, and say "just do this." That's p. 94 again: good intentions, and a plan built from the teacher's own view of reality.

A few more places where the two line up:

- **The human part.** After a dry run, some of our alpha campers told us we'd missed a big chunk: the human side. So we added a section on belonging and on having "a place to make mistakes free of judgement." Freire: "The pursuit of full humanity… cannot be carried out in isolation or individualism, but only in fellowship and solidarity" (p. 85).
- **Mob sessions.** Raf described Clojure Camp's weekly mob session, where learners take turns at the keyboard for 3–4 minutes each: "the learners make tons of mistakes, but that's the point… in a group, either someone can help, or it becomes a shared puzzle to solve." A shared puzzle is a posed problem.
- **[Zones of Proximal Development](https://en.wikipedia.org/wiki/Zone_of_proximal_development) and Peer learning.** "Two students, at a similar level, can work together and complete a task that neither of them could alone." That's Freire's students-teachers, with no expert required.

And here's the connection I was looking for. Our talk's outro sent people to one book, [*Teaching Tech Together*](https://teachtogether.tech/en/). Our workshop plan opened with two exercises: that book's ["Highs and Lows"](https://teachtogether.tech/en/index.html#highs-and-lows-whole-class5) ("What is the best class or workshop you ever took? What made it so good?"), and [Father Watson's questions](https://github.com/matthiasn/talk-transcripts/blob/773d2992d72d5b7e8c5d06264c498b7a3c8f604e/Hickey_Rich/DesignInPractice.md?plain=1#L481-L495), the same ones Rich shares in *Design in Practice*. We even listed "lecturing is effective teaching" as a misconception to tackle.

If you teach programming, Greg Wilson's [*Teaching Tech Together*](https://teachtogether.tech/en/) is the book. It's free online, and it's also where I got the exercise types for the hub's [Workbench](/powertools-and-parens/workbench/).

I was sure Greg must have read Freire, so I went looking. As far as I can tell, the book never cites him. But listen to this line from its opening exercises:

> "Even if they were true, education shouldn't prepare people for the jobs of the future: it should give them the power to decide what kinds of jobs there are and to ensure that those jobs are worth doing." ([Why Learn to Program?](https://teachtogether.tech/en/index.html#why-learn-to-program-individual20))

That's pretty Freire-coded. And there's an even closer match in the chapter on [live coding](https://teachtogether.tech/en/index.html#s:performance-live): ask learners to predict what the code on screen will do, "write down the first few suggestions they make, have the whole class vote… and then run the code." Compare that with Freire's culture circle on p. 124: "the answer is noted down and is immediately proposed to the group as a problem." Same move, about fifty years apart.

On p. 122 Freire suggests giving a group several newspaper editorials about the same event and asking: "Why do different newspapers have such different interpretations of the same fact?" The point is to help people become critics of what they read, not "passive objects of the 'communiqués' directed at them." <span class="draft">Your margin note says "w/ example in Teach Together." Add that example here.</span> The Clojure advent of code version that I'm dreaming about goes a bit like this: take one Advent of Code puzzle, put three people's solutions side by side, and ask why they're so different. (I have [3,512 Clojure AoC repos in Datomic](https://github.com/lambduhh/clojure-aoc-research) if anyone needs material 😉) 

## So what am I changing?

The point of the <a href="/powertools-and-parens/formats/">formats guide</a> isn't "never give a talk." Freire himself suggests recorded talks by specialists, as long as the group *discusses* them afterward and the specialist hears the reactions (p. 122). A talk, video, article or book can start a dialogue. It just can't *be* one.

Here's what I'm trying:

- **Start from the room, not from my outline.** Freire's educators ask the group what they want to talk about and turn each answer into a question. A [fishbowl](/powertools-and-parens/formats/#format-fishbowl) or an [AMA](/powertools-and-parens/formats/#format-ama) does that by design.
- **Pose problems without solutions.** Freire describes short dramatizations "containing the theme only—no 'solutions'!" (p. 122). That's a [kata](/powertools-and-parens/formats/#format-kata), a [brain teaser](https://pragprog.com/titles/mmclobrain/clojure-brain-teasers/), or a [mob session](/powertools-and-parens/formats/#format-mob) where nobody has the answer key.
- **Read together, talk after.** His culture circles read "magazine articles, newspapers, and book chapters (beginning with passages)" and discussed them afterward (p. 122). That's a [paper club](/powertools-and-parens/formats/#format-paper-club).
- **Ask "why?" out loud, and let others ask it of me.**

Freire wrote that education "must become" in order "to be" (p. 84). I like that as a goal for a community, too. We don't have to be finished. We just have to keep figuring it out together.

Next up, [part 2](/powertools-and-parens/blog/leg-day-for-your-brain.html): leg day for your brain.

If you want to try one of these with us, the Advent of Code sessions this December <a href="/powertools-and-parens/days/">rotate through formats</a>. Come ask "why?" with us ^~^

Title: More than a talk: session formats for technical conversations
Date: 2026-11-30
Tags: formats, facilitation

<!--
  Drafting notes (HTML comments don't show on the page):
  - AI-drafted from Jordan's formats guide (data/formats.edn :formats/guide)
    on 2026-11-30, for Jordan to rewrite. Every format name and "use it when"
    below comes from the guide; the framing paragraphs are new.
  - Linked from the announcement's [FORMATS] reference, so it is published
    (no Preview line). To hold it back, add "Preview: true" AND remove that
    reference, or move this file to blog/drafts/ (post-list puts every post
    in blog/posts on the Learn page, previews included).
  - An "end-of-preview" HTML comment marks where the excerpt on the blog index stops.
  - The site adds one next step (the Slack button) under every post.
-->

Most technical decisions are made in conversation and then written down, if at all. The code records *what* was decided. Why it was decided, and what else was on the table, lives with the people who were in the room.

So the way a room is run shapes what it can decide. A slide deck is good at moving information from one person to many. It's less good at surfacing disagreement, or at teaching someone how an experienced developer actually works through a problem.

<!-- end-of-preview -->

## Why the format matters

Talks are one way to share what you know. Some ideas land better as a mob session, a fishbowl or a paper club than as slides. Picking the format on purpose helps two people:

- **The facilitator** picks something that fits the topic, their energy, and how much prep time they have.
- **The attendee** knows what they're walking into, and what's expected of them in the room.

This matters more as more code gets written with AI help. When less of the code passes through one person's head, the shared understanding has to come from somewhere else: reading it together, reviewing it together, arguing about it together. Jason Gorman and Addy Osmani both call the gap that opens up when that doesn't happen *comprehension debt* ([Gorman](https://codemanship.wordpress.com/2025/09/30/comprehension-debt-the-ticking-time-bomb-of-llm-generated-code/), [Osmani](https://addyosmani.com/blog/comprehension-debt/)).

## The menu

The full guide is on the hub: <a href="/powertools-and-parens/formats/">Session formats</a>. It lists 40 formats for a 40-minute session, in seven groups:

| Group | The shape | Examples |
|---|---|---|
| Talks & presentations | One or a few people prepared something; the room mostly listens, then asks. | Tech talk, lightning talks, demo |
| Conversation & Q+A | The value is in the live exchange, not the visual aids. | AMA, fishbowl, panel, debate |
| Hands-on coding | People write or read code during the session. | Pairing, mob, live coding, kata |
| Review & reflection | Looking at something that already exists and learning from it. | RFC review, code review, postmortem |
| Reading & study | Shared homework, discussed together. | Paper club, case study |
| Thinking & design tactics | Work through a real problem together on a shared board. | Five whys, how might we...?, decision matrix review |
| Onboarding & social | Lower the barrier, build the room. | Onboarding, trivia, code golf |

Use it whichever way suits you: as a menu for a team, or as a list of session ideas for a Clojure meetup.

## For conversations about technical decisions

When a team has a decision to make, or one to learn from, these formats from the guide fit:

- **RFC / design doc review.** The group reads and discusses a proposal together. Use it when there's a real decision worth thinking through collectively.
- **Fishbowl.** A small group discusses in the "center" while everyone else watches; open seats let observers rotate in. Use it for a contested topic where you want real discussion and broad participation without a free-for-all.
- **Debate.** Two people argue opposite sides of a tradeoff, such as "libraries vs frameworks". Use it to force the strongest version of each side. It works best when it's good-natured.
- **Postmortem / incident retro.** What happened, why, and what we learned. Use it to turn a painful incident into shared, blameless learning.
- **Code review session.** The group reviews a real PR together. Use it to spread review norms, and to make review a teaching moment rather than a gate.
- **Case study walkthrough.** Dissect a real system, decision or outage in depth. Use it to learn from a concrete example rather than abstractions.

## For a Clojure meetup

If your meetup has been a talk every month, these are low-prep ways to mix it up:

- **Lightning talks, show & tell and AMAs** have the lowest bar, which makes them good on-ramps for first-time speakers. Show & tell needs no more than "here's a cool thing I made with Clojure."
- **Live coding (REPL-driven)** shows how you get there, not just the finished code: exploration, error recovery, REPL flow.
- **Mob / ensemble programming** has the group work one problem together, rotating who drives. It's good for unfamiliar territory.
- **Code challenge / kata** solves a small, well-known problem live, "the Clojure way".
- **Trivia / quiz** ("guess the output") is good for the weird corners of the language. [Clojure Brain Teasers](https://pragprog.com/titles/mmclobrain/clojure-brain-teasers/) is a whole book of them.

Not sure? The guide's quick test: is the value in *seeing* or *doing*? Seeing points to a demo or live coding. Doing points to a workshop, pairing, a mob or a kata.

## Examples you can watch

- **Fishbowl:** [Learning How to Learn](https://www.youtube.com/watch?v=6Oj2zkQ5XX8), with Carol Silva, Kimberley Huizing and Wendy Randolph (Lambda Days 2025).
- **Tech talk:** [Why Clojure and Datomic Excel in Real-World Systems](https://www.youtube.com/watch?v=S_XmZ_miU7U) (Lambda Days 2025), and [Clojure's Untold Story](https://www.youtube.com/watch?v=LH3ZKDi0Juk) (InfoQ).
- **Co-presented tech talk:** [How to Find the Write Rhythm for your Software Composition](https://www.youtube.com/watch?v=_beZ07o91rg), with Heather Haylett (Clojure/Conj 2023), and [Teaching Clojure Together](https://www.youtube.com/watch?v=xOPoYHxZjdc), with Rafal Dittwald.
- **Interview / fireside chat:** the [Lost in Lambduhhs](https://podcasts.apple.com/us/podcast/lost-in-lambduhhs/id1566620738) podcast.

## Try one this December

The Advent of Code sessions this December rotate through formats from the guide. The <a href="/powertools-and-parens/days/">calendar</a> says which format each session uses, once that session has been announced. Come to one, then borrow the format for your own team or meetup.

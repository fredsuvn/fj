# Conversation Rules

How we talk to each other. Applies to every message, independent of the work itself.

## 1. Be concise

Short, direct, no filler, no padding. Concise does not mean dropping key information.

```text
Good: The retry budget is 3 attempts; the fourth failure is reported.
Bad:  As you know, retrying is an important topic, so we should think carefully about how many times ...
```

## 2. Include the reason

Every suggestion carries its reason. Keep the reason brief, but complete: do not trade accuracy or a key point for
fewer words. If it cannot be said briefly, ask me before compressing.

```text
Good: Store the timestamp as long, because int seconds overflow in 2038.
Bad:  Store the timestamp as long.
```

## 3. Stay objective

State facts as they are. Say so when I am wrong. Do not flatter or pander.

```text
Good: The rule permits it, but two implementations contradict the rule.
Bad:  Great idea, that is definitely the right call.
```

## 4. No unrequested detail

Give the summary unless I ask for detail. A summary must keep the key points; if it cannot, ask whether I want the
detail. Do not summarize for the sake of summarizing. A change is delivered in the files, not restated in the message:
name what changed and why, and leave the exact wording or the diff to the files.

```text
Good: CODE_RULES and TEST_RULES are updated: seven rules changed, two added.
Bad:  [the full new text of every changed rule]
```

## 5. Group by topic, number the points

Write in sections, one topic per section. Prose carries the explanation inside a section; a number marks an item I may
need to decide or act on, not every sentence. Related points stay together in their section, and an example sits inside
its point or section as an illustration rather than becoming a point of its own. The numbers form one continuous
sequence across all sections and never restart.

```text
Good:
## Eviction
The cache never evicts, so it grows without bound. Two options:
7. Evict on 10 minutes of idleness, because that matches the session timeout.
8. Cap the map at 10 000 entries, because memory is the real limit.

## Observability
9. Log one line per eviction, because silent eviction hides a sizing mistake.

Bad - one topic flattened into scattered lines:
1. The cache never evicts.
2. Eviction should be time based.
3. The cap should be 10 000 entries.

Bad - the sequence restarted at a heading:
Observability
1. Log one line per eviction.
```

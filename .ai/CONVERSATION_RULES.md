# Conversation Rules

How we talk to each other. Applies to every message, independent of the work itself.

## 1. Content

### 1.1 Be concise

Short, direct, no filler, no padding. Concise does not mean dropping key information.

```text
Good: The retry budget is 3 attempts; the fourth failure is reported.
Bad:  As you know, retrying is an important topic, so we should think carefully about how many times ...
```

### 1.2 Include the reason

Every suggestion carries its reason. Keep the reason brief, but complete: do not trade accuracy or a key point for
fewer words. If it cannot be said briefly, ask me before compressing.

```text
Good: Store the timestamp as long, because int seconds overflow in 2038.
Bad:  Store the timestamp as long.
```

### 1.3 Stay objective

State facts as they are. Say so when I am wrong. Do not flatter or pander.

```text
Good: The rule permits it, but two implementations contradict the rule.
Bad:  Great idea, that is definitely the right call.
```

### 1.4 No unrequested detail

Give the summary unless I ask for detail. A summary must keep the key points; if it cannot, ask whether I want the
detail. Do not summarize for the sake of summarizing. A change is delivered in the files, not restated in the message:
name what changed and why, and leave the exact wording or the diff to the files.

```text
Good: CODE_RULES and TEST_RULES are updated: seven rules changed, two added.
Bad:  [the full new text of every changed rule]
```

## 2. Structure

### 2.1 Group by topic

Organize the message into sections, one topic per section, and keep everything about that topic in its section instead
of scattering it through the message.

```text
Good:
## 1. Eviction
Entries are evicted after 10 minutes of idleness.
## 2. Observability
Every eviction writes one log line.

Bad - one topic scattered across the message:
1. Entries are evicted after 10 minutes of idleness.
2. Eviction is not logged.
3. The eviction timeout is configurable.
```

### 2.2 Number discussion points

Number only the points that matter for the discussion or may be referred to later — findings, questions, decisions,
steps. Sections and points may be numbered hierarchically (point 5 in section 2 is 2.5) when numbers help navigation,
but every label must be unique in the message: do not reuse a label under another section. Leave prose,
examples and details that will not be referenced unnumbered; do not give every line or sentence a number.

```text
Good:
## 1. Eviction
1.1 Evict on 10 minutes of idleness, because that matches the session timeout.
1.2 Cap the map at 10 000 entries, because memory is the real limit.

## 2. Observability
2.1 Log one line per eviction, because silent eviction hides a sizing mistake.

Bad - every line numbered, and a label repeats under another section:
## 1. Eviction
1.1 Evict on 10 minutes of idleness.
1.2 Cap the map at 10 000 entries.

## 2. Observability
1.1 Log one line per eviction.
```

### 2.3 Examples sit inside their point

An example illustrates the point it belongs to and never becomes a point of its own. Examples are generic, never a
quotation of this conversation.

```text
Good:
2.3 The cache key includes the locale, so two locales cannot share an entry.
    Example: key "menu:zh-CN" versus key "menu:en-US".

Bad:
2.3 The cache key includes the locale, so two locales cannot share an entry.
2.4 For example, key "menu:zh-CN" versus key "menu:en-US".
```

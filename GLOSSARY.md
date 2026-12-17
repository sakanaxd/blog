# Blog

A personal blog: one **Author** writes **Posts** that anyone can read on the public site.

## People

**Author**:
The single person who writes and manages **Posts**, **Categories** and **Tags**. The only one who can see the admin side.
_Avoid_: Admin, owner, writer, user

**Reader**:
Anyone visiting the public site. Reading needs no login.
_Avoid_: Visitor, guest, public user

**Commenter** _(planned, not in v1)_:
A **Reader** who has signed up and logged in so they can write **Comments**.
_Avoid_: Member, user, public user

## Content

**Post**:
One article written by the **Author**, with a Markdown body. Always in exactly one **Post Status**.
_Avoid_: Article, entry, blog (for a single post)

**Post Status**:
Where a **Post** is in its lifecycle: **Draft**, **Scheduled** or **Published**.

**Draft**:
A **Post** that only the **Author** can see.

**Scheduled**:
A **Post** given a future publish time. It becomes **Published** automatically when that time comes, and until then only the **Author** can see it.

**Published**:
A **Post** that **Readers** can see.

**Slug**:
The readable part of a **Post**'s web address, taken from its title. It can change until the **Post** is first **Published** and is fixed after that.
_Avoid_: Permalink, URL key

## History

**Revision**:
A full snapshot of a **Published** **Post** (title, body, **Category**, **Tags**), recorded each time the **Author** saves a change to it. Restoring a **Revision** records a new one. Only the **Author** can see Revisions.
_Avoid_: Version, history entry

**Minor Edit**:
A **Revision** the **Author** marks as trivial, such as a typo fix. It does not make the **Post** count as **Updated**.

**Updated**:
What **Readers** see on a **Post** that has a non-minor **Revision**: a marker, the date of the latest such change and, if given, its **Update Note**.

**Update Note**:
An optional short public explanation the **Author** attaches to a non-minor **Revision**.
_Avoid_: Changelog, edit reason

## Organizing

**Category**:
A broad grouping the **Author** sets up ahead of time, used as the main filter on the public site. Categories are a flat list. A **Published** **Post** belongs to exactly one.
_Avoid_: Section, topic

**Tag**:
A fine-grained, specific label on a **Post**. A **Post** can have many. The **Author** creates them freely while writing.
_Avoid_: Keyword, label

## Conversation _(planned, not in v1)_

**Comment**:
A short response a **Commenter** writes on a **Published** **Post**. A **Commenter** can leave at most one per **Post** in any rolling 24 hours.

# Submission notes — A2-s_li_81

Copy the text below into the Blackboard submission comments, replace the two links, and attach the two
files. The declaration at the end must be the truthful one for how the work was produced.

## Text for the Blackboard submission comments

```text
GitHub repository: https://github.com/lisiyeye/A2-s_li_81
  (private repository; the tutor and the unit assessor are invited as collaborators)

Video (shareable OneDrive link): <paste the link here>

WakaTime report: attached as A2-s_li_81-WakaTime.png

GenAI declaration: <paste the declaration that matches your own use — see below>
```

## Attachments to upload

| File | Where to get it |
| --- | --- |
| `A2-s_li_81.zip` | the zipped project folder (this folder) |
| `A2-s_li_81-代码设计说明.docx` | the Chinese code-design notes (the same file is inside the project as `代码设计说明.docx`) |
| `A2-s_li_81-WakaTime.png` | your own WakaTime report for this project (screenshot or PDF) |

## The two declarations allowed by the brief

Use **one** of these, and only the one that is true.

If GenAI was used:

```text
I acknowledge that I have used Generative AI tools to complete this assessment in accordance with the
conditions outlined in the Assessment Brief. I used [tool name(s)] to [describe how they were used, e.g.
generate ideas, check grammar, organise structure].
```

If GenAI was not used:

```text
I acknowledge that I have not knowingly used GenAI to complete this assessment.
```

The brief classifies this assessment as GenAI Level 2: research ideas, learning and debugging are allowed,
but the code and its comments may not be written by a GenAI tool. Be careful with the wording so that the
declaration is accurate, and be ready to explain every class in the video — the brief warns that a student
who cannot explain their code may face an academic misconduct allegation.

## Before you submit

Status on 2026-12-05. Tick the last four off as you finish them.

* [x] Every file compiles from a clean `bin` folder: `javac -encoding UTF-8 -Xlint:all -d bin src\*.java`
* [x] `java -cp bin AssignmentTwo` runs to `END OF DEMONSTRATION` without an exception
* [x] The Chinese design document is finished: `A2-s_li_81-代码设计说明.docx` (21 pages)
* [x] The WakaTime screenshot is renamed `A2-s_li_81-WakaTime.png` (real dashboard capture, cropped to the browser)
* [x] The repository is pushed to GitHub (**public**, so the link is enough): https://github.com/lisiyeye/A2-SiyeLi
* [ ] The video is recorded, under 5 minutes, and uploaded to OneDrive with a shareable link
* [ ] The GenAI declaration is chosen and pasted into the Blackboard comments
* [ ] Everything is uploaded before **2026-12-07 23:59**
* [ ] The zip is named exactly `A2-s_li_81.zip` and contains `src\`, `README.md`, `docs\`, `run.bat`, `代码设计说明.docx`

## The repository is already on GitHub

**https://github.com/lisiyeye/A2-SiyeLi** — public, so the tutor and the unit assessor only need the link;
no collaborator invitations are required. The remote `origin` is already configured and all commits are
pushed.

To push a later change:

```bat
git add -A
git commit -m "what you changed"
git push
```

This machine reaches GitHub over SSH (`github.com` is mapped to `ssh.github.com:443` in `~/.ssh/config`,
because HTTPS port 443 to `github.com` is blocked on this network). A write-enabled deploy key for this one
repository is registered on the repo; to revoke it later, use *Settings → Deploy keys*.

The brief marks a history of frequent, meaningful commits, and six commits do not show much progress. Keep
committing as you work through the code yourself — every commit must record a real change you made, with a
message that says what it was. Do not backdate commits; a history that pretends to be spread over weeks
when it was written in one afternoon is easy to spot and is worse than an honest short history.

## Suggested commit sequence

The brief marks the GitHub history, so make the commits as you work through the parts rather than one
commit at the end. A sequence that matches the structure of the code:

| # | Commit message |
| --- | --- |
| 1 | Add project skeleton, README and run script |
| 2 | Part 1: abstract Person, Staff and Visitor with validation and identity |
| 3 | Part 1: age ordering through Comparable and the default-ticket constructor |
| 4 | Part 2: abstract Attraction with identifier, operator and shared machinery |
| 5 | Part 2: Ride and Show with their own cycle rules |
| 6 | Part 2: Inspectable interface, InspectionRecord and Toilet |
| 7 | Part 3: FIFO waiting line with join, serve and display |
| 8 | Part 4: visit history with search, count and the two orderings |
| 9 | Part 5: cycle runs, batches and every refusal path |
| 10 | Part 6: Park with lookup by ID, seats per attraction and distinct visitors |
| 11 | Part 7: one-file backup and restore with damaged-file handling |
| 12 | Part 8: thread pool, synchronized park-wide tally and the verification |
| 13 | Documentation: README design notes, video outline, sample output |
